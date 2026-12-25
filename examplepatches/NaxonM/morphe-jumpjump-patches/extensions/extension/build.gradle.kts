extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.jumpjump.extension"
    compileSdk = 34
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        minSdk = 24
        val patchVersion = (rootProject.findProperty("version") ?: "1.0.0").toString()
        buildConfigField("String", "PATCH_VERSION", "\"$patchVersion\"")
    }
}
