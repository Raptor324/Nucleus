// SPDX-License-Identifier: LGPL-3.0-only
plugins { base }

val verifyIsolation by tasks.registering {
    val tree = fileTree(rootDir) {
        include("**/*.java", "**/*.kt", "**/*.kts", "**/*.py", "**/*.json", "**/*.properties",
                "**/*.vsh", "**/*.fsh", "**/*.glsl", "**/*.comp", "**/*.toml", "**/*.cfg")
        exclude("**/build/**", "**/.gradle/**", "**/.kotlin/**", "**/.git/**")
    }
    inputs.files(tree)
    val root = rootDir
    doLast {
        val forbidden = listOf("com." + "hbm_m", "hbm" + "_m:", "iris_" + "hbm", "com/" + "hbm_m")
        val platform = Regex("""(net[./](minecraftforge|minecraft|neoforged)|cpw[./]mods|com[./]mojang|org[./](lwjgl|spongepowered)|nucleus[./](platform|backend|compat)[./])""")
        tree.forEach { file ->
            val path = file.relativeTo(root).invariantSeparatorsPath
            val text = file.readText()
            check(forbidden.none(text::contains)) { "Host dependency in $path" }
            if (path.startsWith("modules/")) check(!platform.containsMatchIn(text)) { "Platform dependency in $path" }
        }
    }
}
tasks.check { dependsOn(verifyIsolation) }
