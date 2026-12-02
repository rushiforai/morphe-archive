extension {
    name = "extensions/amazon.mpe"
}

android {
    namespace = "app.windowshopper.extension.amazon"
    testOptions.unitTests.isReturnDefaultValues = true
    defaultConfig.testInstrumentationRunner = "app.windowshopper.extension.amazon.SearchChecks"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    compileOnly(libs.kotlin.stdlib)
    compileOnly(libs.webkit)
    androidTestImplementation(libs.webkit)
    testImplementation(libs.junit)
}
