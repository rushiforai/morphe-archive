extension {
    name = "extensions/instagram.mpe"
}

fun javaString(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""

android {
    namespace = "app.southstar21.extension.instagram"

    // The settings kit and glass helpers both apps use (extensions/shared), compiled into each.
    sourceSets["main"].java.srcDir("../shared/src/main/java")

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Shown at the top of the settings menu.
        buildConfigField("String", "PATCHES_VERSION", "\"${rootProject.version}\"")
        // The changelog page and the banner after an update (buildSrc/src/main/kotlin/InstagramChangelog.kt).
        val changelog = instagramChangelog(rootProject.file("CHANGELOG.md"), rootProject.file(".github/scripts/apps.json"))
        buildConfigField("String", "CHANGELOG", javaString(changelog))
        // The Instagram version these patches target, read from the one place it is set (the patches' Constants.kt).
        val constants = rootProject.file("patches/src/main/kotlin/app/southstar21/patches/instagram/shared/Constants.kt").readText()
        val target = Regex("""version = "(\d[^"]*)"""").find(constants)?.groupValues?.get(1)
            ?: throw GradleException("No Instagram target version in Constants.kt")
        buildConfigField("String", "INSTAGRAM_VERSION", javaString(target))
    }

    // Unit tests run on the JVM against android.jar's stubs. Android calls there answer 0, false
    // or null instead of throwing, so classes whose static settings touch Android still load.
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    testImplementation(libs.junit)
}

// The extension is plain Java. Kotlin's default stdlib dependency would add about 2.3 MB of
// unused dex to the .mpe, so keep it off the classpath.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}
