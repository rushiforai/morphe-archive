// The code that the patches add to the app. Built to extensions/extension.mpe.

extension {
    name = "extensions/extension.mpe"
}

dependencies {
    compileOnly(libs.annotation)

    // Already added to the app by the shared extension.
    compileOnly(libs.morphe.extensions.library)

    // Classes of the app. They exist in the app, and must not be added to it again.
    compileOnly(project(":extensions:extension:stub"))

    testImplementation(libs.junit)
    // The one of Android does nothing in unit tests.
    testImplementation(libs.json)
    testImplementation(libs.annotation)
    testImplementation(libs.morphe.extensions.library)
    testImplementation(project(":extensions:extension:stub"))
}

android {
    namespace = "app.lowmist.extension"

    testOptions {
        // Logging and other Android calls do nothing in unit tests, instead of throwing.
        unitTests.isReturnDefaultValues = true
    }
}
