allprojects {
    version = providers.gradleProperty("releaseVersion")
        .orElse("1.2.0")
        .get()
}
