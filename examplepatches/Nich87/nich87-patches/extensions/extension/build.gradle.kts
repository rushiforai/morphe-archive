extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.voidhack.extension"
    buildFeatures { aidl = true }
}

dependencies {
    compileOnly(libs.androidx.recyclerview)
    implementation(libs.kuromoji.ipadic)
}
