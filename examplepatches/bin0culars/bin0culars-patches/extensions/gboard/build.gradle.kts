extension {
    name = "extensions/gboard.mpe"
}

android {
    namespace = "app.bin0culars.extension.gboard"

    defaultConfig {
        minSdk = 32
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles("proguard-rules.pro")
            optimization {
                keepRules {
                    ignoreFromAllExternalDependencies(true)
                }
            }
        }
    }
}
