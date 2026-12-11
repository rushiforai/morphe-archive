extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.xfilter.extension"
}

dependencies {
    // ResponseFilter implements the app's own OkHttp (5.5.1 in X 12.48.1); not bundled.
    compileOnly("com.squareup.okhttp3:okhttp:5.2.0")
    testImplementation("junit:junit:4.13.2")
    // Real org.json for JVM tests; android.jar only ships stubs.
    testImplementation("org.json:json:20250517")
}
