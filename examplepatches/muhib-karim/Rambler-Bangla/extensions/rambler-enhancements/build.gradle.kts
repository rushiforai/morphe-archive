import java.nio.charset.StandardCharsets

extension {
    name = "extensions/rambler-enhancements.rve"
}

android {
    namespace = "dev.abotmaker.ramblerenhancements"

    defaultConfig {
        minSdk = 26
    }

    sourceSets.named("main") {
        // Hosts rambler_ml/*.bin.gz for JVM/Robolectric tests and patches module resource bundling.
        resources.setSrcDirs(listOf("src/main/resources"))
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        checkOnly += "NewApi"
    }
}

configurations.configureEach {
    if (!name.contains("Test", ignoreCase = true) && !name.contains("Lint", ignoreCase = true)) {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains", module = "annotations")
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

tasks.named("syncExtension") {
    dependsOn("lintDebug")
    doLast {
        val extensionDex = layout.buildDirectory.file(
            "morphe/extensions/rambler-enhancements.rve"
        ).get().asFile
        check(extensionDex.isFile) {
            "Morphe extension dex was not generated: $extensionDex"
        }
        val dexText = String(extensionDex.readBytes(), StandardCharsets.ISO_8859_1)
        listOf(
            "Ldev/abotmaker/ramblerenhancements/RamblerDynamicConfig;",
            "Ldev/abotmaker/ramblerenhancements/RamblerFlagRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerMuseStatsBridge;",
            "Ldev/abotmaker/ramblerenhancements/RamblerContactsRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerWaveformRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerWaveformEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerEnhancementsActivity;",
            "Ldev/abotmaker/ramblerenhancements/RamblerPlaygroundSection;",
            "Ldev/abotmaker/ramblerenhancements/RamblerStripMacroResolver;",
            "Ldev/abotmaker/ramblerenhancements/RamblerStripManagerDialog;",
            "Ldev/abotmaker/ramblerenhancements/RamblerAtMentionStripRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerClipboardReorderRuntime;",
            "Ldev/abotmaker/ramblerenhancements/RamblerAutoUpdater;",
            "Ldev/abotmaker/ramblerenhancements/RamblerByokCleanupEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerDirectAsrModelManager;",
            "Ldev/abotmaker/ramblerenhancements/RamblerDirectAsrEngine;",
            "Ldev/abotmaker/ramblerenhancements/RamblerDirectAsrController;",
            "Ldev/abotmaker/ramblerenhancements/RamblerDictationSounds;",
            "Ldev/abotmaker/ramblerenhancements/GboardTranslateRuntime;",
            "Ldev/abotmaker/ramblerenhancements/GboardFeaturesMenuAccessibilityRuntime;",
            "Lcom/akshaykadam/pixelboard/extension/ramblerlite/GboardRamblerLiteScriptRuntime;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerScriptFix;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerSegmentLock;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerSentenceLang;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerLoanSpell;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerLoanRepair;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerLoanRepairData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLexicon;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLexiconData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLM;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLMData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerCodeSwitchModel;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerCodeSwitchData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerPunctuation;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerPunctuationData;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaITN;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerSpokenCommands;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerPhoneticDecoder;",
            "Lcom/akshaykadam/pixelboard/extension/rambler/GboardRamblerEnglishG2P;",
        ).forEach { descriptor ->
            check(dexText.contains(descriptor)) {
                "Morphe extension dex is missing required type: $descriptor"
            }
        }
    }
}

// Robolectric's runtime SDK jars are downloaded by MavenArtifactFetcher outside
// Gradle's repositories. Use Google's Maven Central mirror to avoid repo1 429s.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    systemProperty(
        "robolectric.dependency.repo.url",
        providers.gradleProperty("robolectricDependencyRepoUrl")
            .orElse("https://maven-central.storage-download.googleapis.com/maven2")
            .get(),
    )
}
