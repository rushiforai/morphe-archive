extension {
    name = "extensions/instagram.mpe"
}

fun javaString(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""

// The settings menu's translations (i18n/), built into the shared kit's TrData.java: the strings this app's code has.
val generateTranslations = tasks.register<TranslationsTask>("generateTranslations") {
    source.set(rootProject.layout.projectDirectory.dir("i18n"))
    withLanguages.set(true)
    code.from("src/main/java", "../shared/src/main/java")
}
androidComponents {
    onVariants { variant ->
        variant.sources.java?.addGeneratedSourceDirectory(generateTranslations, TranslationsTask::output)
    }
}

android {
    namespace = "app.southstar21.extension.instagram"

    // The settings kit and glass helpers both apps use (extensions/shared), compiled into each.
    sourceSets["main"].java.srcDir("../shared/src/main/java")
    sourceSets["test"].java.srcDir("../shared/src/communityTest/java")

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

    // A report (see java-lint.yml), never a reason to stop a build.
    lint {
        abortOnError = false
    }
}

dependencies {
    testImplementation(libs.junit)
}

// The extension is plain Java. Kotlin's default stdlib dependency would add about 2.3 MB of
// unused dex to the .mpe, so keep it off the classpath.
// Not off Android lint's own classpath: lint is written in Kotlin.
configurations.matching { !it.name.contains("lint", ignoreCase = true) }.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}
