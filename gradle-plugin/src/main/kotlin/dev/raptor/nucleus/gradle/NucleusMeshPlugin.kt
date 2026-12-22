// SPDX-License-Identifier: LGPL-3.0-only
package dev.raptor.nucleus.gradle

import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.*
import org.gradle.language.jvm.tasks.ProcessResources

abstract class CompileNucleusMeshes : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val assets: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun compile() {
        val roots = assets.files.filter { it.isDirectory }
        val destination = output.get().asFile.resolve("assets")
        val generated = mutableSetOf<String>()
        for (root in roots) {
            for (file in root.walkTopDown().filter { it.isFile && it.extension == "obj" }) {
                val path = file.relativeTo(root).invariantSeparatorsPath.removeSuffix(".obj") + ".nmesh"
                check(generated.add(path)) { "Duplicate mesh: $path" }
                compileObjToNmesh(file, destination.resolve(path), roots)
            }
        }
        destination.walkTopDown().filter { it.isFile && it.extension == "nmesh" }.forEach {
            if (it.relativeTo(destination).invariantSeparatorsPath !in generated) it.delete()
        }
    }
}

class NucleusMeshPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val meshes = project.tasks.register("compileNucleusMeshes", CompileNucleusMeshes::class.java) {
            assets.from(project.layout.projectDirectory.dir("src/main/resources/assets"))
            output.convention(project.layout.buildDirectory.dir("generated/nucleus"))
        }
        project.pluginManager.withPlugin("java") {
            project.tasks.named("processResources", ProcessResources::class.java) {
                from(meshes.flatMap { it.output })
            }
        }
    }
}
