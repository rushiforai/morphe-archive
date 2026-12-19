extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.template.extension"

    buildFeatures {
        // WeatherMaster <-> Niagara bridge interface (src/main/aidl).
        aidl = true
    }
}
