dependencies {
    compileOnly(project(":extensions:camera:stub"))
}

extension {
    name = "extensions/camera.mpe"
}

android {
    namespace = "app.agcclean.extension"
    compileSdk = 36

    defaultConfig {
        minSdk = 33
    }
}
