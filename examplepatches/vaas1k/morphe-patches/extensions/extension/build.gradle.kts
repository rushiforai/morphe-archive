extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.vaas1k.morphe.extension"
}

dependencies {
    compileOnly(project(":extensions:extension:stub"))
}
