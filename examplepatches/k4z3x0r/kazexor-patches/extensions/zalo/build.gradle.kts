extension {
    name = "extensions/zalo.mpe"
}

android {
    namespace = "app.zaxor.extension.zalo"

    sourceSets {
        getByName("main") { java.directories.add("../../shared-ui/src/main/java") }
        getByName("test") { java.directories.add("../../shared-ui/src/test/java") }
    }

    // Plain JVM tests for Android-free extension logic (bug-log, rich text, vault, settings, etc.).
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
}
