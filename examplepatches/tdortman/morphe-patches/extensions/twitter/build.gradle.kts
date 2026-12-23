extension {
    name = "extensions/twitter.mpe"
}

android {
    namespace = "app.tdortman.extension.twitter"

    defaultConfig {
        // Activity.registerActivityLifecycleCallbacks requires Android 10.
        minSdk = 29
    }
}
