extension {
    name = "extensions/publico.mpe"
}

android {
    namespace = "app.x70ny0.extension.publico"
}

dependencies {
    // Signatures of the Publico OkHttp classes the extension calls. Compile only, never packaged.
    compileOnly(project(":extensions:publico:stub"))
}
