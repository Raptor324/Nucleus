// SPDX-License-Identifier: LGPL-3.0-only
plugins {
    `java-library`
    `maven-publish`
}
repositories { mavenCentral() }
java.toolchain.languageVersion.set(JavaLanguageVersion.of(25))
tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.encoding = "UTF-8"
}
tasks.jar {
    from(rootProject.files("LICENSE", "COPYING", "NOTICE.md", "THIRD_PARTY_NOTICES")) { into("META-INF") }
}
if (project.path.startsWith(":modules:")) {
    base.archivesName.set("nucleus-" + project.name)
    publishing.publications.create<MavenPublication>("library") {
        from(components["java"])
        artifactId = "nucleus-" + project.name
    }
}
