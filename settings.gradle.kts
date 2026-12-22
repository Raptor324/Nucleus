// SPDX-License-Identifier: LGPL-3.0-only
pluginManagement {
    includeBuild("build-logic")
    includeBuild("gradle-plugin")
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.kikugie.dev/releases")
    }
}
plugins { id("dev.kikugie.stonecutter") version "0.9.8" }
rootProject.name = "nucleus"
include(":modules:api", ":modules:core", ":modules:profiler", ":minecraft")
stonecutter {
    create(":minecraft") {
        for (target in listOf("1.16.5-forge", "1.20.1-forge", "1.21.1-neoforge", "26.3-neoforge")) {
            version(target, target.substringBefore('-')).buildscript = "build.gradle.kts"
        }
        vcsVersion = "1.20.1-forge"
    }
}
