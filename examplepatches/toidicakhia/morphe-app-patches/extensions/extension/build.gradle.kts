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
    // Locket Extra string tables live in the patches project; unit tests load
    // them from the classpath at the same /locket/i18n/ path used on device.
    sourceSets.getByName("test") {
        resources.srcDir(file("../../patches/src/main/resources"))
    }
}

dependencies {
    val kotlinStdlib = "org.jetbrains.kotlin:kotlin-stdlib:2.0.21"
    testImplementation(libs.junit.jupiter.api)
    testImplementation("org.json:json:20240303")
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
    testRuntimeOnly(kotlinStdlib)

    implementation("org.lsposed.hiddenapibypass:hiddenapibypass:4.3")
    // WebSettingsCompat#setUserAgentMetadata lets the Claude web sign-in
    // WebView drop the "Android WebView" client-hint brand. 1.14.0 keeps the
    // extension's minSdk 23 and its user-agent metadata path does not touch
    // androidx.core. Only the WebKit classes are bundled; its annotation
    // dependencies are compile-time only and WebViewAssetLoader (which uses
    // androidx.core) is never loaded.
    implementation("androidx.webkit:webkit:1.14.0") {
        isTransitive = false
    }
    compileOnly("androidx.annotation:annotation:1.9.1")
    compileOnly("org.jspecify:jspecify:1.0.0")
    compileOnly("com.google.android.gms:play-services-tasks:18.2.0")
    compileOnly(kotlinStdlib)
}
