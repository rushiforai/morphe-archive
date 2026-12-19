extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.template.extension"
    testOptions {
        // android.util.Log etc. are stubs in local unit tests.
        unitTests.isReturnDefaultValues = true
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    // Real org.json for local unit tests (android.jar only ships stubs).
    testImplementation("org.json:json:20240303")
}
