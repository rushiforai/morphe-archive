extension {
    name = "extensions/pixiv.mpe"
}

android {
    namespace = "app.morphe.extension.pixiv"
}

dependencies {
    // Only for the response interceptors: the interface is provided by the app at runtime.
    compileOnly("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("com.squareup.okhttp3:okhttp:4.12.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
