// SPDX-License-Identifier: LGPL-3.0-only
import xyz.wagyourtail.jvmdg.gradle.task.DowngradeJar
import xyz.wagyourtail.jvmdg.gradle.task.ShadeJar

plugins {
    id("dev.kikugie.stonecutter")
    id("nucleus.java-conventions")
    id("xyz.wagyourtail.jvmdowngrader") version "2.0.1" apply false
}

val mc = stonecutter.current.version
val loader = project.name.substringAfterLast('-')
val runtime = property("runtimeJava").toString().toInt()
val modern = stonecutter.eval(mc, ">=26.3")
val artifactName = "nucleus-$loader"
version = "${rootProject.version}+$mc"
base.archivesName.set(artifactName)

repositories { maven("https://maven.architectury.dev/") }
val bundled = configurations.create("bundled") {
    isCanBeConsumed = false
    isTransitive = false
}
// Match the libraries supplied by each game. Never inherit a newer fastutil from core.
val gameLibraries = when (mc) {
    "1.16.5" -> listOf(libs.legacyFastutil, libs.legacyLogger)
    "1.20.1" -> listOf(libs.forgeFastutil, libs.forgeLogger)
    "1.21.1" -> listOf(libs.fastutil, libs.neoLogger)
    "26.3" -> listOf(libs.fastutil, libs.slf4j)
    else -> error("Check game libraries for $mc")
}.map { it.get() }
dependencies {
    gameLibraries.forEach { implementation(it) }
    for (name in listOf("api", "core")) {
        implementation(project(":modules:$name")) { isTransitive = false }
        add(bundled.name, project(":modules:$name"))
    }
    findProperty("architecturyApi")?.toString()?.let { compileOnly(it) { isTransitive = false } }
}
sourceSets.main {
    if (modern) {
        java.exclude("**/backend/gl/**", "**/compat/iris/**")
        resources.exclude("assets/nucleus/shaders/**")
    } else {
        java.exclude("**/backend/blaze3d/**")
    }
}

tasks.jar {
    from(bundled.elements.map { files -> files.map { zipTree(it.asFile) } }) {
        exclude("META-INF/**")
    }
}
val distribution = if (runtime == 25) tasks.jar else {
    apply(plugin = "xyz.wagyourtail.jvmdowngrader")
    tasks.jar { destinationDirectory.set(layout.buildDirectory.dir("intermediate")) }
    tasks.named<DowngradeJar>("downgradeJar") {
        downgradeTo.set(JavaVersion.toVersion(runtime))
        classpath = configurations.runtimeClasspath.get()
        destinationDirectory.set(layout.buildDirectory.dir("intermediate"))
    }
    tasks.named<ShadeJar>("shadeDowngradedApi") {
        downgradeTo.set(JavaVersion.toVersion(runtime))
        shadePath.set("dev/raptor/nucleus/internal/")
        archiveClassifier.set("")
        destinationDirectory.set(layout.buildDirectory.dir("libs"))
    }
}
tasks.assemble { dependsOn(distribution) }
publishing.publications.create<MavenPublication>("library") {
    artifactId = artifactName
    artifact(distribution)
    // The JVM modules are embedded. Only their external runtime dependencies belong in the POM.
    pom.withXml {
        val dependencies = asNode().appendNode("dependencies")
        for (lib in gameLibraries) {
            val dependency = dependencies.appendNode("dependency")
            dependency.appendNode("groupId", lib.module.group)
            dependency.appendNode("artifactId", lib.module.name)
            dependency.appendNode("version", lib.versionConstraint.requiredVersion)
            dependency.appendNode("scope", "provided")
        }
    }
}

tasks.register("verifyArchitectury") {
    val compile = configurations.compileClasspath
    doLast {
        if (project.findProperty("architecturyApi") != null) {
            check(compile.get().files.any { it.name.startsWith("architectury-") })
        }
    }
}

// Run the same Java 25 assertions against the assembled artifact, with no modules on the classpath.
val externalLibraries = configurations.runtimeClasspath.get().incoming.artifactView {
    componentFilter { it is ModuleComponentIdentifier }
}.files
val testSources = rootProject.file("modules/core/src/test/java")
val harness = tasks.register<JavaCompile>("compileRuntimeChecks") {
    dependsOn(distribution)
    source(testSources, rootProject.file("tools/runtime"))
    classpath = files(distribution.flatMap { it.archiveFile }) + externalLibraries
    destinationDirectory.set(layout.buildDirectory.dir("runtime-checks/classes"))
}
val checksJar = tasks.register<Jar>("runtimeChecksJar") {
    from(harness)
    from(rootProject.files("LICENSE", "COPYING", "NOTICE.md", "THIRD_PARTY_NOTICES")) { into("META-INF") }
    archiveClassifier.set("checks")
    destinationDirectory.set(layout.buildDirectory.dir("runtime-checks"))
}
val loweredChecks = if (runtime == 25) checksJar else tasks.register<DowngradeJar>("downgradeChecks") {
    inputFile.set(checksJar.flatMap { it.archiveFile })
    downgradeTo.set(JavaVersion.toVersion(runtime))
    archiveClassifier.set("checks-downgraded")
    destinationDirectory.set(layout.buildDirectory.dir("runtime-checks"))
    classpath = files(distribution.flatMap { it.archiveFile }) + externalLibraries
}
val checks = if (runtime == 25) checksJar else tasks.register<ShadeJar>("shadeChecks") {
    inputFile.set(loweredChecks.flatMap { it.archiveFile })
    downgradeTo.set(JavaVersion.toVersion(runtime))
    shadePath.set("testsupport/")
    archiveClassifier.set("checks-runtime")
    destinationDirectory.set(layout.buildDirectory.dir("runtime-checks"))
}
val verifyRuntime by tasks.registering(JavaExec::class) {
    dependsOn(":modules:core:compileFixture", distribution, checks)
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(runtime)) })
    classpath = files(checks.flatMap { it.archiveFile }, distribution.flatMap { it.archiveFile }) +
        externalLibraries
    // No Minecraft logging implementation is present in the isolated check.
    if (runtime == 8) {
        systemProperty("log4j2.loggerContextFactory", "org.apache.logging.log4j.simple.SimpleLoggerContextFactory")
    }
    doFirst {
        val expected = gameLibraries.map { "${it.name}-${it.version}.jar" }.toSet()
        val actual = externalLibraries.files.map { it.name }.toSet()
        check(actual == expected) { "Unexpected runtime libraries for $mc: $actual (expected $expected)" }
    }
    enableAssertions = true
    jvmArgs("-Xverify:all")
    mainClass.set("RuntimeChecks")
    args(rootProject.file("modules/core/build/test-nmesh/assets/demo/models/test.nmesh"), runtime, mc)
}
tasks.check { dependsOn(verifyRuntime) }
