extension {
    name = "extensions/expresso.mpe"
}

android {
    namespace = "app.x70ny0.extension.expresso"
}

dependencies {
    // Signatures of the Expresso OkHttp classes the extension calls. Compile only, never packaged.
    compileOnly(project(":extensions:expresso:stub"))
}
