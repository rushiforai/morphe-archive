extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.bin0culars.extension"

    defaultConfig {
        minSdk = 26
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

dependencies {
    implementation(libs.mlkit.genai.prompt) {
        exclude(group = "androidx.appcompat")
    }
    implementation(libs.concurrent.futures)
    // The native library is downloaded with the search model, see AssistantLocalModel.
    implementation(libs.litertlm.android) {
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-reflect")
    }
}
