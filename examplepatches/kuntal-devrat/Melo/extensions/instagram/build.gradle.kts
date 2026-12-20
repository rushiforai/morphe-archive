android {
    namespace = "app.morphe.extension.instagram"

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    compileOnly(project(":extensions:shared:library"))
    compileOnly(project(":extensions:instagram:stub"))
    compileOnly(libs.morphe.extensions.library)
    compileOnly(libs.annotation)
    compileOnly(libs.appcompat)

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.17")
    testImplementation(libs.appcompat)
    testImplementation(project(":extensions:shared:library"))
    testImplementation(libs.morphe.extensions.library)
    testRuntimeOnly(project(":extensions:instagram:stub"))
}

tasks.withType<Test>().configureEach {
    // Use Google's Maven Central mirror so GitHub Actions runners don't hit Maven Central rate limits.
    systemProperty(
        "robolectric.dependency.repo.url",
        providers.gradleProperty("robolectricRepoUrl")
            .orElse("https://maven-central.storage-download.googleapis.com/maven2")
            .get(),
    )
    systemProperty("robolectric.dependency.repo.id", "google-maven-central")
    inputs.file(rootProject.file("patches/src/main/kotlin/app/crimera/patches/instagram/utils/Constants.kt"))
        .withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.files(rootProject.fileTree("docs/mappings") { include("*.json") })
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
