extension {
    name = "extensions/shopee.mpe"
}

android {
    namespace = "app.roveridev.extension.shopee"
}

dependencies {
    // Shopee bundles OkHttp 3.12.4 under its original package names; the extension uses the app's copy.
    compileOnly("com.squareup.okhttp3:okhttp:3.12.13")
}
