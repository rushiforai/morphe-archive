extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.morphe.extension.common"
    // LiteRT 2.x (used by the PixelCamera extension) requires Android 7 (API 24) minimum.
    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:6.1")
    // Ported from euthopiar-patches: LiteRT 2.x for the Pixel Camera "AI enhance" patch
    // (Java/API classes only; the native .so files are copied into the target APK by the patch).
    implementation("com.google.ai.edge.litert:litert:2.4.2") { isTransitive = false }
    implementation("com.google.ai.edge.litert:litert-api:2.4.2") { isTransitive = false }
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.1.0")
}