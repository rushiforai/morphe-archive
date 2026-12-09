extension {
    name = "extensions/solidexplorer.mpe"
}

android {
    namespace = "io.github.shreeyansb.extension.solidexplorer"
    compileSdk = 36

    defaultConfig {
        // Solid Explorer 3.6.6 supports Android 6.0 and newer.
        minSdk = 23
    }
}

dependencies {
    compileOnly(project(":extensions:solidexplorer:stub"))
}

// The app already contains the Kotlin standard library, and the extension only calls it through the stub.
// Without this, R8 adds the used stdlib classes to the extension, duplicating classes of the app.
configurations.matching { it.name.endsWith("RuntimeClasspath") }.configureEach {
    exclude(group = "org.jetbrains.kotlin")
    exclude(group = "org.jetbrains", module = "annotations")
}
