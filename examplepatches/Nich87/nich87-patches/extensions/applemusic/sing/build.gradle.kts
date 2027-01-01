extension {
    name = "extensions/applemusic/sing.mpe"
}

android {
    namespace = "app.voidhack.extension.applemusic.sing"
    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    compileOnly(project(":extensions:applemusic:shared:library"))
    testImplementation(libs.junit)
    implementation(libs.onnxruntime.android)
    testImplementation(project(":extensions:applemusic:shared:library"))
}
