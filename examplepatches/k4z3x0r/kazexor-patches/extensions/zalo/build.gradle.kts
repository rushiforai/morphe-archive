extension {
    name = "extensions/zalo.mpe"
}

android {
    namespace = "app.zaxor.extension.zalo"

    // Plain JVM tests for Android-free extension logic (bug-log, rich text, vault, settings, etc.).
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
