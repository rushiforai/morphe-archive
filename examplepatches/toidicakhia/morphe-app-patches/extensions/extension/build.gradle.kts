extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "me.toidicakhia.extension"
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        val bundleVersion = rootProject.version.toString()
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        buildConfigField("String", "BUNDLE_VERSION", "\"$bundleVersion\"")
    }
    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
    testOptions {
        unitTests.all {
            it.useJUnitPlatform()
        }
    }
}

dependencies {
    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)

    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:4.3")
    compileOnly("com.facebook.react:react-android:0.81.0")
    compileOnly("com.google.android.gms:play-services-tasks:18.2.0")
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.0.21")
}
