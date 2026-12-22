extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.template.extension"
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        // Single source of truth: the bundle version in gradle.properties.
        buildConfigField("String", "EXTRAS_VERSION", "\"${project.version}\"")
        // The settings screen prints the bundle version at the bottom of the page.
        buildConfigField("String", "MORPHE_BUNDLE_VERSION", "\"${project.version}\"")
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:4.3")
    implementation(libs.gson)
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
