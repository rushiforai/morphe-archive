extension {
    name = "extensions/torquelite.mpe"
}

android {
    namespace = "app.morphe.extension.torquelite"
    compileSdk = 36

    // Torque uses the Apache HTTP client, which the network patches wrap.
    useLibrary("org.apache.http.legacy")

    defaultConfig {
        minSdk = 24
    }
}
