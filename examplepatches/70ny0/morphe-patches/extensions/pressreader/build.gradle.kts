extension {
    name = "extensions/pressreader.mpe"
}

android {
    namespace = "app.x70ny0.extension.pressreader"
}

dependencies {
    // Signatures of the PressReader 7.3 classes the extension calls. Compile only, never packaged.
    compileOnly(project(":extensions:pressreader:stub"))
}
