plugins {
    id("dev.kikugie.stonecutter")
    `java-library`
    `maven-publish`
}
val mc = stonecutter.current.version
val loader = project.name.substringAfterLast('-')
val adapter = property("adapter").toString()
group = "dev.raptor.nucleus"
version = "0.1.0-SNAPSHOT+$mc"
base.archivesName = "nucleus-$loader"
repositories {
    mavenCentral()
    maven("https://maven.architectury.dev/")
}
dependencies {
    api(project(":$adapter"))
    findProperty("architecturyApi")?.toString()?.let { compileOnly(it) { isTransitive = false } }
}
tasks.jar {
    from(project(":$adapter").file("src/main/resources"))
    from(rootProject.files("LICENSE", "COPYING", "NOTICE.md", "THIRD_PARTY_NOTICES")) { into("META-INF") }
}
publishing {
    publications.create<MavenPublication>("library") {
        from(components["java"])
        artifactId = "nucleus-$loader"
    }
}

tasks.register("verifyArchitectury") {
    val compile = configurations.compileClasspath
    doLast {
        if (findProperty("architecturyApi") != null) {
            check(compile.get().files.any { it.name.startsWith("architectury-") })
        }
    }
}
