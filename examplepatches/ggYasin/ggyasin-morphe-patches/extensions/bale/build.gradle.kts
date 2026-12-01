extension {
    name = "extensions/bale.mpe"
}

android {
    namespace = "app.patchlab.extension.bale"
    enableKotlin = false
}

dependencies {
    // Bale's R8-renamed classes are supplied by the target APK.
    compileOnly(project(":bale-stubs"))
}
