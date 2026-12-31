// Its own extension, so the hidden API library is only added to OpenLumen and not to every patched app.
extension {
    name = "extensions/openlumen.mpe"
}

android {
    namespace = "app.sircoderin.extension.openlumen"
}

dependencies {
    implementation(libs.hiddenapibypass)
}

// hiddenapibypass 6.2 (the first version tested on Android 17) declares minCompileSdk 37, but the Morphe plugin compiles
// against 36. The library is plain Java with no resources and nothing here uses an API 37 symbol, so skip that check.
tasks.matching { it.name.startsWith("check") && it.name.endsWith("AarMetadata") }.configureEach {
    enabled = false
}
