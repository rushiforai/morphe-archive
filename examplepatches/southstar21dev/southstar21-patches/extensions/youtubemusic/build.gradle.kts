extension {
    name = "extensions/youtubemusic.mpe"
}

// The settings menu's translations (i18n/), built into the shared kit's TrData.java: the strings this app's code has.
val generateTranslations = tasks.register<TranslationsTask>("generateTranslations") {
    source.set(rootProject.layout.projectDirectory.dir("i18n"))
    withLanguages.set(true)
    code.from("src/main/java", "../shared/src/main/java", "../shared/src/bar/java")
}
androidComponents {
    onVariants { variant ->
        variant.sources.java?.addGeneratedSourceDirectory(generateTranslations, TranslationsTask::output)
    }
}

android {
    namespace = "app.southstar21.extension.youtubemusic"

    // The settings kit and glass helpers both apps use (extensions/shared), compiled into each.
    sourceSets["main"].java.srcDir("../shared/src/main/java")
    // The navigation bar kit, for its garage (see GlassGarage), and its tests.
    sourceSets["main"].java.srcDir("../shared/src/bar/java")
    sourceSets["test"].java.srcDirs("../shared/src/barTest/java", "../shared/src/communityTest/java")

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // Shown at the top of the settings menu.
        buildConfigField("String", "PATCHES_VERSION", "\"${rootProject.version}\"")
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
