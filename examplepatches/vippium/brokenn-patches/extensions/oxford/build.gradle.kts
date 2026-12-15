extension {
    name = "extensions/oxford.mpe"
}

android {
    namespace = "app.brokenn.extension.oxford"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "PATCHES_VERSION", "\"${project.version}\"")
    }
}
