extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.hamu86.extension"
}

dependencies {
    // Stubs of the Twitch app classes the extension code calls. Compile only, never bundled.
    compileOnly(project(":extensions:extension:stub"))
}
