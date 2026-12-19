extension {
    name = "extensions/udisc.mpe"
}

android {
    namespace = "app.pebblepatches.extension.udisc"

    buildFeatures {
        // PebbleKit 2 IPC interfaces.
        aidl = true
    }
}

dependencies {
    // UDisc bundles Gson; the extension uses that copy at runtime.
    compileOnly(libs.gson)
}
