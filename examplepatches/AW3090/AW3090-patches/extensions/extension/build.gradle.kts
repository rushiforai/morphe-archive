extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.voidhack.extension"
    buildFeatures { aidl = true }
}

dependencies {
    compileOnly(libs.androidx.recyclerview)
    compileOnly(libs.androidx.constraintlayout)
    implementation(libs.kuromoji.ipadic)
}
