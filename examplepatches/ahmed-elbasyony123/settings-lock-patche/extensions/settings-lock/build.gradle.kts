extension {
    name = "extensions/settings-lock.mpe"
}

val providedByOtherExtensions = configurations.create("providedByOtherExtensions") {
    isCanBeConsumed = false
    isCanBeResolved = false
}
configurations.compileOnly { extendsFrom(providedByOtherExtensions) }
configurations.testImplementation { extendsFrom(providedByOtherExtensions) }

dependencies {
    providedByOtherExtensions(libs.morphe.extensions.library)
    compileOnly(project(":stub"))
    compileOnly(libs.annotation)

    testImplementation(libs.junit)
    testImplementation(libs.json)
}

android {
    namespace = "app.morphe.extension.shared.settings.lock"

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions.unitTests.isReturnDefaultValues = true
}
