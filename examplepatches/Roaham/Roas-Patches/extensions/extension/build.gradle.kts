extension {
    name = "extensions/extension.mpe"
}

dependencies {
    compileOnly(libs.annotation)
    compileOnly(libs.morphe.extensions.library)
}

android {
    namespace = "dev.roa.extension"
}
