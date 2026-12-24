extension {
    name = "extensions/rtpmobile.mpe"
}

android {
    namespace = "app.x70ny0.extension.rtpmobile"
}

dependencies {
    // Signatures of the OkHttp classes the extension calls. Compile only, never packaged.
    compileOnly(project(":extensions:extension:stub"))
}
