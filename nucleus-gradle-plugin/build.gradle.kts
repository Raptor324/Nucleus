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
