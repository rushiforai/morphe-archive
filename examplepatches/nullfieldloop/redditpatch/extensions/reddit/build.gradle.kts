dependencies {
    compileOnly(libs.morphe.extensions.library)
    compileOnly(libs.annotation)
    testImplementation("junit:junit:4.13.2")
    // Real org.json for unit tests (android.jar only has stubs).
    testImplementation("org.json:json:20240303")
}
