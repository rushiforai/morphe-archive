extension {
    name = "extensions/reddit.mpe"
}

android {
    namespace = "app.tweakbox.extension.reddit"
    defaultConfig {
        minSdk = 26
    }
}

// Compile against the stable API. Reddit supplies OkHttp at runtime.
dependencies {
    compileOnly("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("org.xerial:sqlite-jdbc:3.46.1.0")
}
