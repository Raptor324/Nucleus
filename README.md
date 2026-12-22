# Nucleus

Standalone rendering library under extraction. LGPL-3.0-only.
See [migration checklist](docs/migration.md), [source review](docs/blame.md) and [third-party notices](THIRD_PARTY_NOTICES).

## Build

Use JDK 21 to run Gradle 9.3.1. The portable library uses Java 8 bytecode.
On Windows use gradlew.bat instead of ./gradlew.

```sh
./gradlew clean build verifyArchitectury
python nucleus-dev/tools/test_nucleus_bench.py
python nucleus-dev/tools/check_shaders.py
```

The optional driver test needs Python, glfw, PyOpenGL and an OpenGL 4.3 context.
The main build tests a generated OBJ and MTL through the Kotlin compiler and Java reader,
NMESH round trips, reload, half-float encoding, allocator invariants and pass cleanup.
The generated fixture stays in build directories.

## Layout

| Directory | Responsibility |
| --- | --- |
| nucleus-gradle-plugin | Included Gradle build for OBJ + MTL to NMESH |
| nucleus-api | Java contracts, config, logging, asset access, bounds, light, clipping, phases and backend |
| nucleus-core | NMESH data and cache, slot and window allocators, math, deferred pass registry |
| nucleus-backend-gl | Block lighting, instancing, culling, Hi-Z and scatter shader sources |
| nucleus-compat-iris | Optional Iris/Oculus pack lookup, companion shaders and bake kernels |
| nucleus-backend-blaze3d | Explicit unavailable result for 26.3 until a device backend exists |
| nucleus-mc-* | Platform adapter projects and target descriptors |
| nucleus-dev | Profiler aggregation and optional offline checks |
| versions | Stonecutter variant configuration and Architectury API coordinates |

## Consume the mesh plugin

Include the nucleus-gradle-plugin directory in pluginManagement via includeBuild.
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
The 26.3 module deliberately returns an empty backend so callers can keep their renderer.
No publication is required for this checkout.
