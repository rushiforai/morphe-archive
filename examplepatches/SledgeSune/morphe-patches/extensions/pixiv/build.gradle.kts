extension {
    name = "extensions/pixiv.mpe"
}

android {
    testOptions { unitTests.isReturnDefaultValues = true }
    namespace = "app.sledgesune.extension.pixiv"
}

dependencies {
    // Provided by the app at runtime: the interceptor interface and the Fragment base class.
    compileOnly("com.squareup.okhttp3:okhttp:4.12.0")
    compileOnly("androidx.fragment:fragment:1.8.5")
    testImplementation("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
