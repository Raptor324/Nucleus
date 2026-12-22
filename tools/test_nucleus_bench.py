import json
from pathlib import Path
import tempfile
import unittest

import nucleus_bench as bench


class BenchmarkTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.path = Path(temp.name) / "profile_x.jsonl"
        self.summary = dict(sessionId="x", totalFrames=102, gpuRingOverruns=0, droppedJsonlLines=0)
        self.rows = [dict(type="SESSION_START", sessionId="x", environment={}, renderConfig={})]
        self.rows.extend(dict(type="FRAME", frame=i, timings=dict(dtUs=999 if i < 2 else 100, inRenderUs=80),
                              gpu=[dict(forFrame=i-2, GPU_FRAME_TOTAL=999 if i < 4 else 55)])
                         for i in range(102))

    def run_profile(self):
        self.path.write_text("".join(json.dumps(r) + "\n" for r in self.rows), encoding="utf8")
        self.path.with_name("profile_x_summary.json").write_text(json.dumps(self.summary), encoding="utf8")
        return bench.profile(self.path, 2)

    def test_warmup_and_delayed_gpu(self):
        self.rows[6]["gpu"].extend(self.rows[5].pop("gpu"))
        result, _ = self.run_profile()
        self.assertEqual(result["gpuSamples"], 98)
        self.assertEqual(result["metrics"]["dtUs"]["p99"], 100)
        self.assertEqual(result["metrics"]["gpuUs"]["p99"], 55)

    def test_regression(self):
        base = self.run_profile()
        for row in self.rows[3:]:
            row["timings"]["dtUs"] = 106
        self.assertEqual(bench.compare(self.run_profile(), base, 5), ["dtUs"])
        self.rows[0]["renderConfig"]["iris"] = True
        with self.assertRaises(ValueError):
            bench.compare(self.run_profile(), base, 5)

    def test_workload_change(self):
        for row in self.rows[1:]:
            row["presence"] = {"trackedBEs": 216}
        base = self.run_profile()
        self.rows[-1]["presence"]["trackedBEs"] = 0
        with self.assertRaises(ValueError):
            bench.compare(self.run_profile(), base, 5)

    def test_incomplete(self):
        self.rows.pop(42)
        with self.assertRaises(ValueError):
            self.run_profile()

    def test_incomplete_scene(self):
        for row in self.rows[1:]:
            row["presence"] = {"trackedBEs": 1024}
        self.run_profile()
        with self.assertRaisesRegex(ValueError, "expected 32768"):
            bench.profile(self.path, 2, 32768)

    def test_lost_data(self):
        self.summary["droppedJsonlLines"] = 1
        with self.assertRaises(ValueError):
            self.run_profile()

    def test_nested_pass_and_leak(self):
        state = dict.fromkeys(bench.FIELDS, 0)
        events = [dict(name="PASS_" + kind, details=name, gl=state.copy())
                  for kind, name in [("BEGIN", "outer"), ("BEGIN", "inner"),
                                     ("END", "inner"), ("END", "outer")]]
        report = dict(events=events)
        self.assertFalse(bench.check_frame(report, ["inner"])["failures"])
        events[2]["gl"]["glDepthMask"] = 1
        self.assertEqual(bench.check_frame(report, ["other"])["failures"],
                         {"inner.glDepthMask": 1, "other.missing": 1})
        events.pop()
        with self.assertRaises(ValueError):
            bench.check_frame(report, [])


if __name__ == "__main__":
    unittest.main()
