// SPDX-License-Identifier: LGPL-3.0-only
plugins { `kotlin-dsl` }
repositories { gradlePluginPortal(); mavenCentral() }
tasks.jar {
    from(files("../LICENSE", "../COPYING", "../NOTICE.md", "../THIRD_PARTY_NOTICES")) { into("META-INF") }
}

// Gradle plugins run inside Gradle, outside the Java 25 game sources.
kotlin.jvmToolchain(21)
