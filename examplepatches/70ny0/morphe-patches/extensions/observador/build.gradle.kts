extension {
    name = "extensions/observador.mpe"
}

android {
    namespace = "app.x70ny0.extension.observador"
}

dependencies {
    // Signatures of the OkHttp classes the extension calls. Compile only, never packaged.
    compileOnly(project(":extensions:extension:stub"))
}
