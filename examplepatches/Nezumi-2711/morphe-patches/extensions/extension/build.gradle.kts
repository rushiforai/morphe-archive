extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.template.extension"

    // The extension only runs inside Zalo (com.zing.zalo), whose minSdk is 24.
    defaultConfig {
        minSdk = 24
    }

    lint {
        // Zalo's manifest declares every permission the extension uses; this module's empty
        // manifest makes lint report them as missing.
        disable += setOf("MissingPermission", "NotificationPermission")
    }

    // Plain JVM tests for the Android-free bug-log logic (line format, ring buffer, export summary,
    // crash attribution). Android framework calls return defaults instead of throwing.
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
