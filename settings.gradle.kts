pluginManagement {
    includeBuild("nucleus-gradle-plugin")
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.kikugie.dev/releases")
        maven("https://maven.kikugie.dev/snapshots")
    }
}
plugins {
    id("dev.kikugie.stonecutter") version "0.9.8"
}
rootProject.name = "nucleus"
include("nucleus-api", "nucleus-core", "nucleus-backend-gl", "nucleus-backend-blaze3d",
        "nucleus-compat-iris", "nucleus-dev")
stonecutter {
    create(rootProject) {
        fun target(mc: String, loader: String, code: String) {
            include("nucleus-mc-$code-$loader")
            version("$mc-$loader", mc).buildscript = "target.gradle.kts"
        }
        target("1.16.5", "forge", "1165")
        target("1.20.1", "forge", "1201")
        target("1.21.1", "neoforge", "1211")
        target("26.3", "neoforge", "263")
        vcsVersion = "1.20.1-forge"
    }
}
