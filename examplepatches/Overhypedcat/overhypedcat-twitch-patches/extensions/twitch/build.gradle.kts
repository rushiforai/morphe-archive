extension {
    name = "extensions/twitch.mpe"
}

android {
    namespace = "app.morphed.extension"

    defaultConfig {
        // Twitch itself requires Android 8.0, which also makes java.time available.
        minSdk = 26
    }

    // Lets unit tests load the Android-facing classes (Log, Handler, ... do nothing instead of throwing).
    testOptions.unitTests.isReturnDefaultValues = true
}

dependencies {
    compileOnly(project(":extensions:twitch:stub"))
    // Opus decoded in the app (a Java port of libopus, BSD): Android's decoder takes a song 20 ms at a time.
    implementation("io.github.jaredmdobson:concentus:1.0.2")
    // Tests load the IVS classes the wrapper implements; the real ones come from Twitch.
    testImplementation(project(":extensions:twitch:stub"))
    testImplementation("junit:junit:4.13.2")
    // (the Interface script, run as React Native would: an ES5 engine is enough)
    testImplementation("org.mozilla:rhino:1.7.15")
}
