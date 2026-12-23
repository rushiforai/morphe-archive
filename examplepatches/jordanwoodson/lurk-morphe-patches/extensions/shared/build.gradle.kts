extension {
    name = "extensions/shared.mpe"
}

android {
    namespace = "io.github.jordanwoodson.extension.shared"
    // Morphe's plugin asks for platform 37. The probes in bin/ and tests/ compile against 36 too.
    compileSdk = 36
}

// AGP's built-in Kotlin adds kotlin-stdlib to every module. The extension is plain Java, and the patcher
// would merge the whole library into the patched app, which has its own Kotlin. Keep it out of the dex.
configurations.configureEach {
    if (name.endsWith("RuntimeClasspath")) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains", module = "annotations")
    }
}

dependencies {
    // Kick's 7TV interceptor implements okhttp3.Interceptor. Kick ships OkHttp unrenamed; the patch checks the
    // classes and methods it uses at patch time, and the library stays out of the dex.
    compileOnly(libs.okhttp)
}
