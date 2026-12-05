extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.smtgpm.extension"
}

dependencies {
    // Doctolib ships OkHttp 4 (not obfuscated); the extension calls it, it does not bundle it.
    compileOnly("com.squareup.okhttp3:okhttp:4.12.0")
}
