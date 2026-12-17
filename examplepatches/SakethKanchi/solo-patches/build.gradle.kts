allprojects {
    version = providers.gradleProperty("releaseVersion")
        .orElse("1.3.1")
        .get()
}
