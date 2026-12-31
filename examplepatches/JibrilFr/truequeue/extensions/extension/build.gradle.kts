extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "io.github.jibrilfr.truequeue.extension"

    defaultConfig {
        // The oldest version that the patched app supports.
        minSdk = 26
    }
}

dependencies {
    compileOnly(libs.annotation)
    testImplementation(libs.junit)
}
