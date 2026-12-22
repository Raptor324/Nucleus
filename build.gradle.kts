// SPDX-License-Identifier: LGPL-3.0-only
plugins {
    base
    id("nucleus.isolation-check")
}

val componentsToBuild = subprojects.filter { it.parent?.path in setOf(":modules", ":minecraft") }
tasks.check {
    dependsOn(componentsToBuild.map { it.path + ":check" })
    dependsOn(gradle.includedBuild("gradle-plugin").task(":check"))
}
tasks.assemble {
    dependsOn(componentsToBuild.map { it.path + ":assemble" })
    dependsOn(gradle.includedBuild("gradle-plugin").task(":assemble"))
}
