extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.packpatches.extension"
}

dependencies {
    testImplementation(libs.junit)
    // Android only provides stubs of org.json to unit tests.
    testImplementation(libs.json)
}
