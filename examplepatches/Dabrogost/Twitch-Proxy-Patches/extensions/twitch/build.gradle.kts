extension {
    name = "extensions/twitch.mpe"
}

android {
    namespace = "app.dabrogost.extension.twitch"

    defaultConfig {
        minSdk = 29
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
