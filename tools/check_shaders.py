# SPDX-License-Identifier: LGPL-3.0-only
"""Compile standalone shader sources on the local OpenGL driver."""
from pathlib import Path

import glfw
from OpenGL import GL
from OpenGL.GL.shaders import compileProgram, compileShader

ROOT = Path(__file__).resolve().parents[1]
ASSETS = "src/main/resources/assets/nucleus/shaders"
BASE = ROOT / "minecraft" / ASSETS


def link(*stages):
    handle = compileProgram(*(compileShader(source, kind) for source, kind in stages), validate=False)
    GL.glDeleteProgram(handle)


def define(source, directives):
    start = source.index("\n", source.index("#version")) + 1
    return source[:start] + directives + "\n" + source[start:]


def run():
    count = 0
    extensions = {GL.glGetStringi(GL.GL_EXTENSIONS, i) for i in range(GL.glGetIntegerv(GL.GL_NUM_EXTENSIONS))}
    ballot = b"GL_KHR_shader_subgroup" in extensions
    if not ballot:
        print("Skipping subgroup variants (GL_KHR_shader_subgroup unavailable)")
    include = (BASE / "cull/downsample.glsl").read_text(encoding="utf8")
    for path in BASE.rglob("*.comp"):
        source = path.read_text(encoding="utf8").replace('#include "downsample.glsl"', include)
        link((source, GL.GL_COMPUTE_SHADER))
        count += 1
        if ballot and path.name in ("nucleus_cull.comp", "bake_cull.comp"):
            for size in (32, 64):
                variant = define(source, f"""#extension GL_KHR_shader_subgroup_basic : require
#extension GL_KHR_shader_subgroup_ballot : require
#define NUCLEUS_BALLOT 1
#define SUBGROUP_SIZE {size}""")
                link((variant, GL.GL_COMPUTE_SHADER))
                count += 1
    for vertex, fragment in [
        ("block_lit", "block_lit"),
        ("block_lit_instanced", "block_lit"),
        ("iris/block_lit_instanced_iris", "iris/block_lit_iris"),
    ]:
        vs = (BASE / "core" / (vertex + ".vsh")).read_text(encoding="utf8")
        fs = (BASE / "core" / (fragment + ".fsh")).read_text(encoding="utf8")
        link((vs, GL.GL_VERTEX_SHADER), (fs, GL.GL_FRAGMENT_SHADER))
        count += 1
        if "instanced" in vertex:
            flag = "#define NUCLEUS_CLIP_PLANES"
            link((define(vs, flag), GL.GL_VERTEX_SHADER), (define(fs, flag), GL.GL_FRAGMENT_SHADER))
            count += 1
    if count != (15 if ballot else 11):
        raise RuntimeError(f"Unexpected shader inventory: {count}")
    print(f"{count} programs linked")


if __name__ == "__main__":
    if not glfw.init():
        raise RuntimeError("GLFW unavailable")
    try:
        glfw.window_hint(glfw.VISIBLE, 0)
        glfw.window_hint(glfw.CONTEXT_VERSION_MAJOR, 4)
        glfw.window_hint(glfw.CONTEXT_VERSION_MINOR, 3)
        glfw.window_hint(glfw.OPENGL_PROFILE, glfw.OPENGL_CORE_PROFILE)
        window = glfw.create_window(32, 32, "Nucleus", None, None)
        if not window:
            raise RuntimeError("OpenGL 4.3 unavailable")
        glfw.make_context_current(window)
        run()
    finally:
        glfw.terminate()
