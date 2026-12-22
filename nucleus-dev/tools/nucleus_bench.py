"""Stream a Nucleus profile and check paired mini RenderDoc pass snapshots."""
import argparse
from collections import Counter
import json
from math import ceil
from pathlib import Path
import sys

FIELDS = """glProgram glVao glArrayBuffer glElementArrayBuffer glDrawIndirectBuffer
glDrawFbo glReadFbo glViewport glColorMask glBlendEnabled glBlendFunc glEquationRgb
glEquationAlpha glDepthTest glDepthMask glDepthFunc glDepthRange glCullEnabled
glActiveTextureUnit glTextureUnits samplers""".split()


def check_frame(report, required):
    stack, failures, passes = [], Counter(), Counter()
    for event in report["events"]:
        kind = event["name"]
        if kind not in ("PASS_BEGIN", "PASS_END", "PASS_ABORT"):
            continue
        name, state = event["details"], event["gl"]
        if kind == "PASS_BEGIN":
            stack.append((name, state))
            continue
        if not stack or stack[-1][0] != name:
            raise ValueError(f"unmatched {kind} {name}")
        _, before = stack.pop()
        if kind == "PASS_ABORT":
            failures[name + ".aborted"] += 1
        else:
            passes[name] += 1
        for key in FIELDS:
            if before[key] != state[key]:
                failures[name + "." + key] += 1
    if stack or not passes:
        raise ValueError("incomplete or absent pass coverage")
    for name in set(required) - passes.keys():
        failures[name + ".missing"] += 1
    return dict(passes=passes, failures=failures, anomalies=len(report.get("anomalies", [])))


def stats(values):
    ordered = sorted(values)
    return {f"p{p}": ordered[ceil(len(values)*p/100)-1] for p in (50, 95, 99)}


def profile(path, warmup, expected=None):
    summary = json.loads(path.with_name(path.stem + "_summary.json").read_text(encoding="utf8"))
    if summary["droppedJsonlLines"] or summary["gpuRingOverruns"]:
        raise ValueError("lost profiler data")
    dt, render, gpu = [], [], []
    count = 0
    tracked = []
    with path.open(encoding="utf8") as stream:
        header = json.loads(next(stream, "{}"))
        if header["type"] != "SESSION_START" or header["sessionId"] != summary["sessionId"]:
            raise ValueError("profile and summary mismatch")
        for line in stream:
            row = json.loads(line)
            if row["type"] == "CONFIG_CHANGE":
                raise ValueError("configuration changed during run")
            if row["type"] != "FRAME":
                continue
            if row["frame"] != count:
                raise ValueError("frame sequence gap")
            count += 1
            if row["frame"] < warmup:
                continue
            if "trackedBEs" in row.get("presence", {}):
                tracked.append(row["presence"]["trackedBEs"])
            t = row["timings"]
            dt.append(t["dtUs"])
            render.append(t["inRenderUs"])
            # A single poll can resolve multiple older frames.
            for resolved in row.get("gpu", []):
                if resolved["forFrame"] >= warmup and "GPU_FRAME_TOTAL" in resolved:
                    gpu.append(resolved["GPU_FRAME_TOTAL"])
    if count != summary["totalFrames"] or len(dt) < 100:
        raise ValueError("incomplete run or fewer than 100 measured frames")
    metrics = dict(dtUs=stats(dt), inRenderUs=stats(render))
    if gpu:
        metrics["gpuUs"] = stats(gpu)
    result = dict(session=header["sessionId"], frames=len(dt), gpuSamples=len(gpu),
                  over16667us=sum(x > 16667 for x in dt), metrics=metrics)
    if tracked:
        result["trackedRange"] = [min(tracked), max(tracked)]
    if expected is not None and (len(tracked) != len(dt) or result.get("trackedRange") != [expected, expected]):
        raise ValueError(f"expected {expected} tracked block entities throughout, got {result.get('trackedRange')}")
    return result, (header["environment"], header["renderConfig"])


def compare(current, baseline, tolerance):
    if current[1] != baseline[1]:
        raise ValueError("different environment or render config")
    if current[0].get("trackedRange") != baseline[0].get("trackedRange"):
        raise ValueError("different tracked block entity counts")
    a, b = current[0]["metrics"], baseline[0]["metrics"]
    if a.keys() != b.keys():
        raise ValueError("GPU timing availability changed")
    return [k for k in a if a[k]["p95"] > b[k]["p95"] * (1 + tolerance / 100)]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("profile", type=Path)
    parser.add_argument("--baseline", type=Path)
    parser.add_argument("--frame", type=Path)
    parser.add_argument("--require", action="append", default=[])
    parser.add_argument("--warmup", type=int, default=120)
    parser.add_argument("--expect-tracked", type=int, help="require this exact workload after warmup")
    parser.add_argument("--tolerance", type=float, default=5)
    args = parser.parse_args()
    if args.warmup < 1 or not 0 <= args.tolerance < float("inf") or (args.require and not args.frame):
        parser.error("warmup >= 1, finite tolerance >= 0, --require needs --frame")
    current = profile(args.profile, args.warmup, args.expect_tracked)
    out = current[0]
    if args.baseline:
        out["regressions"] = compare(current, profile(args.baseline, args.warmup, args.expect_tracked), args.tolerance)
    if args.frame:
        report = json.loads(args.frame.read_text(encoding="utf8"))
        if report["triggerReason"] != "Benchmark " + out["session"]:
            raise ValueError("frame belongs to another session")
        out.update(check_frame(report, args.require))
    print(json.dumps(out, indent=2))
    return int(bool(out.get("regressions") or out.get("failures")))


if __name__ == "__main__":
    try:
        sys.exit(main())
    except (OSError, ValueError, KeyError, TypeError) as error:
        sys.exit(f"Invalid benchmark: {error}")
