extension {
    name = "extensions/pdga-live.mpe"
}

android {
    namespace = "app.pebblepatches.extension.pdgalive"

    // Pebble client code shared by all apps' extensions. Compiled into each one, because every patched
    // app only gets its own extension.
    sourceSets["main"].java.srcDir("../pebble/src/main/java")
    sourceSets["main"].aidl.srcDir("../pebble/src/main/aidl")

    buildFeatures {
        // PebbleKit 2 IPC interfaces.
        aidl = true
    }
}

dependencies {
    // PDGA Live bundles Capacitor; the extension uses that copy at runtime.
    compileOnly(libs.capacitor)
}
