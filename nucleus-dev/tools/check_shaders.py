"""Compile standalone shader sources on the local OpenGL driver."""
from pathlib import Path

import glfw
from OpenGL import GL
from OpenGL.GL.shaders import compileProgram, compileShader

ROOT = Path(__file__).resolve().parents[2]
ASSETS = "src/main/resources/assets/nucleus/shaders"
BASE = ROOT / "nucleus-backend-gl" / ASSETS
IRIS = ROOT / "nucleus-compat-iris" / ASSETS


def link(*stages):
    handle = compileProgram(*(compileShader(source, kind) for source, kind in stages), validate=False)
    GL.glDeleteProgram(handle)


def run():
    count = 0
    include = (BASE / "cull/downsample.glsl").read_text(encoding="utf8")
    for root in (BASE, IRIS):
        for path in root.rglob("*.comp"):
            source = path.read_text(encoding="utf8").replace('#include "downsample.glsl"', include)
            link((source, GL.GL_COMPUTE_SHADER))
            count += 1
    for root, vertex, fragment in [
        (BASE, "block_lit", "block_lit"),
        (BASE, "block_lit_instanced", "block_lit"),
        (IRIS, "iris/block_lit_instanced_iris", "iris/block_lit_iris"),
    ]:
        vs = (root / "core" / (vertex + ".vsh")).read_text(encoding="utf8")
        fs = (root / "core" / (fragment + ".fsh")).read_text(encoding="utf8")
        link((vs, GL.GL_VERTEX_SHADER), (fs, GL.GL_FRAGMENT_SHADER))
        count += 1
        if vertex == "block_lit_instanced":
            clipped = vs.replace("\n", "\n#define NUCLEUS_CLIP_PLANES\n", 1)
            link((clipped, GL.GL_VERTEX_SHADER), (fs, GL.GL_FRAGMENT_SHADER))
            count += 1
    if count != 10:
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
