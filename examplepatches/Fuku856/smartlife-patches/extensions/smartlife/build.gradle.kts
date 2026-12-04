extension {
    name = "extensions/smartlife.mpe"
}

android {
    namespace = "app.smartlife.extension"

    compileSdk = 36

    defaultConfig {
        minSdk = 24
        // Shown on the in-app settings screen; set in the root build.gradle.kts. Semantic
        // release bumps gradle.properties before it builds, so a release carries its own
        // version.
        buildConfigField("String", "PATCHES_VERSION", "\"${rootProject.extra["patchesDisplayVersion"]}\"")
        buildConfigField("String", "PATCHES_AUTHOR", "\"${rootProject.extra["patchesAuthor"]}\"")
        buildConfigField("String", "PATCHES_LICENSE", "\"${rootProject.extra["patchesLicense"]}\"")
        buildConfigField("String", "PATCHES_REPOSITORY", "\"${rootProject.extra["patchesRepository"]}\"")
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    // Used by SignatureSpoof to allow reflection on hidden framework fields.
    implementation(libs.hiddenapi)
}
