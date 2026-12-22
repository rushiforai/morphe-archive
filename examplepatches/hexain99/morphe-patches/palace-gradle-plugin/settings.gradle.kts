// The Gradle plugin that builds Palace plugins into a patches file. Another build takes it with
// pluginManagement { includeBuild("<path to this directory>") } in its settings.gradle.kts.
rootProject.name = "palace-gradle-plugin"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("palaceLibs") {
            from(files("gradle/palace.versions.toml"))
        }
    }
}
