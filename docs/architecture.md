# Build and runtime boundaries

All Nucleus Java code compiles with JDK 25 without preview features. The two included
Kotlin Gradle builds use a JDK 21 toolchain and stay out of the game classpath.
The JVM modules have no Minecraft or LWJGL imports. API and core ship inside the
platform JAR. The separate profiler is a development library for Java 25.

Stonecutter processes `minecraft/src/main` once per target. The checked-in active
version is 1.20.1. Each directory in `minecraft/versions` contributes only
`gradle.properties`. Keep small differences in Stonecutter conditions. Exclude
entire incompatible packages and resources in the shared build script.

| Target | JVM | Class major | Included path |
| --- | ---: | ---: | --- |
| 1.16.5-forge | 8 | 52 | GL shaders and Iris pack lookup |
| 1.20.1-forge | 17 | 61 | GL shaders and Iris pack lookup |
| 1.21.1-neoforge | 21 | 65 | GL shaders and Iris pack lookup |
| 26.3-neoforge | 25 | 69 | Blaze3D stub, no GL shaders |

For older JVMs, JvmDowngrader 2.0.1 transforms the combined JAR and relocates
required helper classes under `dev.raptor.nucleus.internal`. The Java 25 variant
skips both steps. Use the single JAR under each target's `build/libs`. The raw
Java 25 input for older targets stays under `build/intermediate`. The platform
POM lists fastutil and SLF4J API as external runtime libraries. Check their
versions against each loader before integrating into a modpack.

## Verification

Run `./gradlew verifyRuntime` for all targets or
`./gradlew :minecraft:1.20.1-forge:verifyRuntime` for one.
The build compiles a synthetic OBJ and MTL with the mesh plugin. Each JVM
runs the same assertions with verification enabled against its packaged JAR.
The harness checks class versions, class loading, record semantics, resources,
notices, NMESH parsing and serialization, reload, half-float conversion,
allocator behavior and deferred passes. Test helpers ship separately from
the distribution. Keep new uses of modern JDK APIs covered by execution tests.
A compatible class major alone cannot establish that a method exists.

`verifyIsolation` scans sources and resources for host references and checks
the JVM boundary. `verifyArchitectury` resolves declared Architectury APIs.
Neither runs a Minecraft client. Loader integration, shader pack compatibility
and frame times still require in-game checks.
