// Build logic the root build's scripts use, kept here so it can be tested:
// ./gradlew :buildSrc:test
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}
