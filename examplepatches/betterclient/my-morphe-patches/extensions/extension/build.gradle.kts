extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "dev.betterclient.patches.extension"
}

dependencies {
    compileOnly(project(":extensions:extension:stub"))
}
