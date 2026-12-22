// SPDX-License-Identifier: LGPL-3.0-only
plugins { `kotlin-dsl` }

group = "dev.raptor.nucleus"
version = "0.1.0-SNAPSHOT"
repositories { mavenCentral() }
gradlePlugin {
    plugins {
        create("nucleusMesh") {
            id = "dev.raptor.nucleus.mesh"
            implementationClass = "dev.raptor.nucleus.gradle.NucleusMeshPlugin"
        }
    }
}
tasks.jar {
    from(files("../LICENSE", "../COPYING", "../NOTICE.md", "../THIRD_PARTY_NOTICES")) { into("META-INF") }
}

// Gradle plugins run inside Gradle, outside the Java 25 game sources.
kotlin.jvmToolchain(21)
