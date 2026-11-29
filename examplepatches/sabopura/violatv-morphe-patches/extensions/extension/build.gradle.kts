extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "io.github.sabopura.violatv.extension"

    // Twitch 32.2.0 runs on Android 8.1 (API 27) and later; lint checks every call against that.
    defaultConfig.minSdk = 27

    // JVM tests run against android.jar stubs; android.util.Log and friends return defaults there.
    testOptions.unitTests.isReturnDefaultValues = true

    // Gate G3 merges this coverage with what runs inside Twitch on a device (gates/coverage.py).
    buildTypes.getByName("debug").enableUnitTestCoverage = true
    testCoverage.jacocoVersion = "0.8.13"
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    // Stand-ins for Context and Resources in JVM tests of code that only runs signed in on a phone.
    testImplementation("org.mockito:mockito-core:5.14.2")
    // The real org.json for JVM tests: android.jar's copy is a stub (Android has its own at run time).
    testImplementation("org.json:json:20250517")
}

// Features.java is generated from the registry, so the extension and the patches cannot disagree
// about a feature's key, default or title.
val registrySources = project(":registry").layout.buildDirectory.dir("generated/extension")

androidComponents {
    onVariants { variant ->
        variant.sources.java?.addStaticSourceDirectory(registrySources.get().asFile.path)
    }
}

tasks.named("preBuild") {
    dependsOn(":registry:generateExtensionSources")
}

// The extension is plain Java and must carry no library of its own. Twitch ships an R8-shrunk copy
// of the Kotlin standard library, and the app's class loader resolves kotlin.* to that copy, so a
// second copy in the extension fails ART verification (measured on 1.19.0: 21 classes worse).
// AGP's built-in Kotlin support adds kotlin-stdlib to every module; keep it out of the dex.
configurations.configureEach {
    if (name.endsWith("RuntimeClasspath")) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains.kotlinx")
        exclude(group = "org.jetbrains", module = "annotations")
    }
}
