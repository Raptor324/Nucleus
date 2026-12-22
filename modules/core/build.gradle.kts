// SPDX-License-Identifier: LGPL-3.0-only
import dev.raptor.nucleus.gradle.CompileNucleusMeshes

plugins {
    id("nucleus.java-conventions")
    id("dev.raptor.nucleus.mesh")
}

dependencies {
    api(project(":modules:api"))
    implementation(libs.fastutil)
    implementation(libs.slf4j)
}

val triangle = layout.buildDirectory.dir("test-assets")
val generateTriangle by tasks.registering {
    outputs.dir(triangle)
    doLast {
        val dir = triangle.get().dir("demo/models").asFile
        dir.mkdirs()
        dir.resolve("test.mtl").writeText("newmtl example\nKd 0.25 0.5 0.75\nmap_Kd demo:plain\n")
        dir.resolve("test.obj").writeText("""
            mtllib test.mtl
            o sample
            usemtl example
            v 0 0 0
            v 1 0 0
            v 0 1 0
            vt 0 0
            vt 1 0
            vt 0 1
            vn 0 0 1
            f 1/1/1 2/2/1 3/3/1
        """.trimIndent())
    }
}
val compileFixture by tasks.registering(CompileNucleusMeshes::class) {
    assets.from(generateTriangle)
    output.set(layout.buildDirectory.dir("test-nmesh"))
}

for (suite in listOf("CoreTest", "scene.InstanceWindowsTest")) {
    val runSuite = tasks.register<JavaExec>("run" + suite.substringAfterLast('.')) {
        dependsOn(tasks.testClasses, compileFixture)
        classpath = sourceSets.test.get().runtimeClasspath
        mainClass.set("dev.raptor.nucleus.core.$suite")
        enableAssertions = true
        args(layout.buildDirectory.file("test-nmesh/assets/demo/models/test.nmesh").get().asFile)
    }
    tasks.check { dependsOn(runSuite) }
}
// Plain Java assertion suites above, no test framework on the runtime classpath.
tasks.test { enabled = false }
