extension {
    name = "extensions/extension.mpe"
}

android {
    // The texts in every language, shared by the extension and the Compose cards.
    sourceSets["main"].java.srcDir("src/words/java")
    namespace = "app.mapsvoice.extension"
    // For MapsCar: only to compile against, cars bring it themselves.
    useLibrary("android.car")
}
