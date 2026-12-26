extension {
    name = "extensions/extension.mpe"
}

android {
    testOptions { unitTests.isReturnDefaultValues = true }
    namespace = "app.sledgesune.extension"
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
