android {
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        // So a report filed from inside the app can say which bundle patched it.
        buildConfigField("String", "BUNDLE_VERSION", "\"${rootProject.version}\"")
    }
}

dependencies {
    compileOnly(libs.morphe.extensions.library)
    compileOnly(project(":extensions:shared:library"))
    compileOnly(project(":extensions:syncforreddit:stub"))
    compileOnly(libs.annotation)
    compileOnly(libs.okhttp)
}
