extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.mcpengu.extension"
}

dependencies {
    compileOnly(project(":extensions:extension:stub"))
}
