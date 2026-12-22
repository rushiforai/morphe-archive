// Compile-only stubs of Piko classes that exist in the patched app when Piko's patches are applied.
// Nothing here is packed into this bundle's extension.
plugins {
    id("com.android.library")
}

android {
    namespace = "app.hexain99.extension.newx.stub"
    compileSdk = 36

    defaultConfig {
        minSdk = 29
    }
}
