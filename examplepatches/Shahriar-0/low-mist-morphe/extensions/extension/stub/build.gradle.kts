// Empty copies of app classes, so extension code can be compiled against them.
//
// Only classes, methods and fields with names that are NOT obfuscated belong here. Everything in this module is
// checked against the real app by ':patches:validatePatches'.
//
// TdApi.java is generated. To use more of TDLib, see scripts/generate_tdlib_stub.py.

plugins {
    id("com.android.library")
}

android {
    namespace = "app.lowmist.extension.stub"
    compileSdk = 37

    defaultConfig {
        minSdk = 23
    }
}
