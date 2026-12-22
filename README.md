# Nucleus

Standalone rendering library under extraction. LGPL-3.0-only.
See [migration checklist](docs/migration.md), [source review](docs/blame.md) and [third-party notices](THIRD_PARTY_NOTICES).

## Build

Use JDK 25 for Gradle 9.3.1. Install JDKs 8, 17, 21 and 25 for the full verification matrix.
Gradle must be able to discover them as toolchains. On Windows use gradlew.bat.

```sh
./gradlew clean build verifyArchitectury
python -B tools/test_nucleus_bench.py
python -B tools/check_shaders.py
```

The optional driver test needs Python, glfw, PyOpenGL and an OpenGL 4.3 context.
See [architecture and runtime checks](docs/architecture.md) for what each test covers.

## Layout

| Directory | Responsibility |
| --- | --- |
| build-logic | Kotlin DSL conventions, packaging and isolation checks |
| gradle-plugin | Independent OBJ + MTL to NMESH Gradle plugin |
| modules/api | Host contracts and NMESH data |
| modules/core | Mesh loading, allocators, math and deferred passes |
| modules/profiler | Optional profiler aggregation |
| minecraft | Shared Stonecutter sources, shaders, compatibility and version settings |
| tools | Offline frame analyzer, shader tests and JVM validation |

## Consume the mesh plugin

Include the gradle-plugin directory in pluginManagement via includeBuild.
The plugin processes src/main/resources/assets by default, adds its output to processResources
and supports replacement asset roots. Each root contains namespace directories.

```groovy
plugins {
    id 'java'
    id 'dev.raptor.nucleus.mesh'
}
tasks.named('compileNucleusMeshes') {
    assets.setFrom(file('src/main/resources/assets'), file('src/generated/resources/assets'))
}
```

A host supplies AssetSource.open with a resource stream and calls NMeshLoader.clearCache on reload.
The loader resolves .obj requests to precompiled .nmesh. Runtime OBJ fallback is pending.

## Platform status

The Stonecutter targets are 1.16.5-forge, 1.20.1-forge, 1.21.1-neoforge and 26.3-neoforge.
The intended publication coordinates are dev.raptor.nucleus:nucleus-<loader>:<version>+<minecraft>.
These are development library variants. They do not yet install a renderer or contain loader entrypoints.
The 26.3 variant deliberately returns an empty backend so callers can keep their renderer.
No publication is required for this checkout.
