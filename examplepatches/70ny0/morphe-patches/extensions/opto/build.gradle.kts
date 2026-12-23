extension {
    name = "extensions/opto.mpe"
}

android {
    namespace = "app.x70ny0.extension.opto"
}

dependencies {
    // Signatures of the Opto app classes the extension calls. Compile only, never packaged.
    compileOnly(project(":extensions:opto:stub"))
}
