extension {
    // Not "reddit.mpe": Morphe Patches ship a file of that name, and with both bundles in one run
    // the patcher looks a file up by name across all of them, so one app would get the other's code.
    name = "extensions/southstar21-reddit.mpe"
}

// The settings menu's translations (i18n/), built into the shared kit's TrData.java: the strings this app's code has.
val generateTranslations = tasks.register<TranslationsTask>("generateTranslations") {
    source.set(rootProject.layout.projectDirectory.dir("i18n"))
    withLanguages.set(true)
    code.from("src/main/java", "../shared/src/main/java", "../shared/src/bar/java", "../shared/src/menu/java")
}
androidComponents {
    onVariants { variant ->
        variant.sources.java?.addGeneratedSourceDirectory(generateTranslations, TranslationsTask::output)
    }
}

android {
    namespace = "app.southstar21.extension.reddit"

    // The settings kit and glass helpers all apps use (extensions/shared), compiled into each, and the
    // navigation bar kit and settings menu with their tests.
    sourceSets["main"].java.srcDirs("../shared/src/main/java", "../shared/src/bar/java", "../shared/src/menu/java")
    sourceSets["test"].java.srcDirs("../shared/src/barTest/java", "../shared/src/menuTest/java", "../shared/src/communityTest/java")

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
    // Only its function types: what Reddit's Compose code takes from us. Reddit has them itself.
    compileOnly(kotlin("stdlib"))
    testImplementation(kotlin("stdlib"))
    testImplementation(libs.junit)
}

// The extension is plain Java. Kotlin's default stdlib dependency would add about 2.3 MB of
// unused dex to the .mpe, so it stays out of what's packed (the tests, on the JVM, keep it).
configurations.matching {
    it.name.endsWith("RuntimeClasspath") && !it.name.contains("test", ignoreCase = true) &&
        !it.name.contains("lint", ignoreCase = true)
}.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    exclude(group = "org.jetbrains", module = "annotations")
}
