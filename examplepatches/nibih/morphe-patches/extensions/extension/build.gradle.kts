extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.template.extension"
}

dependencies {
    // ReadEra exposes RecyclerView; compile-only keeps the helper out of the extension payload.
    compileOnly("androidx.recyclerview:recyclerview:1.3.2")
}
