allprojects {
    version = providers.gradleProperty("releaseVersion")
        .orElse("1.3.0")
        .get()
}
