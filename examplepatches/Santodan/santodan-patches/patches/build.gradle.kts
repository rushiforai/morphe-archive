import java.util.Properties
import java.util.zip.ZipFile

group = "software.santodan.patches"

patches {
    about {
        name = "Santodan Patches"
        description = "Independent Morphe patches for Car Scanner, MEO, Monet, NuvioTV, Reddit, Pillo, and Peafowl"
        source = "https://github.com/Santodan/santodan-patches"
        author = "Santodan"
        contact = "https://github.com/Santodan"
        website = "https://morphe.software/add-source?github=Santodan/santodan-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

tasks.named<org.gradle.api.tasks.compile.JavaCompile>("compileTestJava") {
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioLocalWriteContinuation.java"))
    source(file("../extensions/nuvio-apk-updates/src/main/java/software/santodan/extension/nuvioupdate/UpdateProgress.java"))
}
tasks.register<JavaExec>("verifyNuvioUpdateProgressRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioUpdateProgressRuntime")
}
tasks.register<JavaExec>("verifyNuvioUpdateUiRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioUpdateUiRuntime")
    args(file("../extensions/nuvio-apk-updates/src/main/java/software/santodan/extension/nuvioupdate/UpdateInstall.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification/update-ui-runtime").absolutePath)
}

// Monet 1.1.10 premium: the unversioned task runs the newest reviewed input.
tasks.register<JavaExec>("verifyMonet") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonet")
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/evaluator.dex").get().asFile.absolutePath,
        "La/a87;->a()Z", "La/te0;", "b")
}

// Retained 1.1.2 premium coverage for the shared matcher; the regular patch still accepts 1.1.2.
tasks.register<JavaExec>("verifyMonet112") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonet")
    args(file("../../OriginalApps/monet-1.1.2.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/evaluator-112.dex").get().asFile.absolutePath,
        "La/dz5;->a()Z", "La/n70;", "b")
}

// Retained 1.1.1 premium coverage for the shared matcher; the regular patch still accepts 1.1.1.
tasks.register<JavaExec>("verifyMonet111") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonet")
    args(file("../../OriginalApps/monet-1.1.1.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/evaluator-111.dex").get().asFile.absolutePath,
        "La/ov5;->a()Z", "La/u60;", "b")
}

// Peafowl GMS_28.0.4: VerifyPatch reads the base APK's classes.dex from the original XAPK.
tasks.register<JavaExec>("verifyPeafowl") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyPatch")
    val xapk = file("../../OriginalApps/Peafowl+Theme+Maker+for+EMUI_GMS_28.0.4.xapk")
    val outDir = layout.buildDirectory.dir("verification/peafowl-28.0.4").get().asFile
    val inputDex = File(outDir, "classes.dex")
    doFirst {
        outDir.mkdirs()
        val baseApk = File(outDir, "base.apk")
        ZipFile(xapk).use { zip ->
            zip.getInputStream(zip.getEntry("h7.hamzio.emuithemeotg.apk")).use { input ->
                baseApk.outputStream().use { input.copyTo(it) }
            }
        }
        ZipFile(baseApk).use { zip ->
            zip.getInputStream(zip.getEntry("classes.dex")).use { input ->
                inputDex.outputStream().use { input.copyTo(it) }
            }
        }
    }
    args(inputDex.absolutePath, File(outDir, "patched-classes.dex").absolutePath)
}

// Peafowl GMS_28.0.4: neutralize the app's own launch signing-certificate check.
tasks.register<JavaExec>("verifyPeafowlSignature") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifySignaturePatch")
    val xapk = file("../../OriginalApps/Peafowl+Theme+Maker+for+EMUI_GMS_28.0.4.xapk")
    val outDir = layout.buildDirectory.dir("verification/peafowl-signature-28.0.4").get().asFile
    val inputDex = File(outDir, "classes.dex")
    doFirst {
        outDir.mkdirs()
        val baseApk = File(outDir, "base.apk")
        ZipFile(xapk).use { zip ->
            zip.getInputStream(zip.getEntry("h7.hamzio.emuithemeotg.apk")).use { input ->
                baseApk.outputStream().use { input.copyTo(it) }
            }
        }
        ZipFile(baseApk).use { zip ->
            zip.getInputStream(zip.getEntry("classes.dex")).use { input ->
                inputDex.outputStream().use { input.copyTo(it) }
            }
        }
    }
    args(inputDex.absolutePath, File(outDir, "patched-classes.dex").absolutePath)
}

// Retained GMS_27.5.2 regression coverage for the shared ownership matcher.
tasks.register<JavaExec>("verifyPeafowl2752") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyPatch")
    val xapk = file("../../OriginalApps/Peafowl+Theme+Maker+for+EMUI_GMS_27.5.2.xapk")
    val outDir = layout.buildDirectory.dir("verification/peafowl-27.5.2").get().asFile
    val inputDex = File(outDir, "classes.dex")
    doFirst {
        outDir.mkdirs()
        val baseApk = File(outDir, "base.apk")
        ZipFile(xapk).use { zip ->
            zip.getInputStream(zip.getEntry("h7.hamzio.emuithemeotg.apk")).use { input ->
                baseApk.outputStream().use { input.copyTo(it) }
            }
        }
        ZipFile(baseApk).use { zip ->
            zip.getInputStream(zip.getEntry("classes.dex")).use { input ->
                inputDex.outputStream().use { input.copyTo(it) }
            }
        }
    }
    args(inputDex.absolutePath, File(outDir, "patched-classes.dex").absolutePath)
}

// Retained GMS_27.5.2 regression coverage for the signature bypass.
tasks.register<JavaExec>("verifyPeafowlSignature2752") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifySignaturePatch")
    val xapk = file("../../OriginalApps/Peafowl+Theme+Maker+for+EMUI_GMS_27.5.2.xapk")
    val outDir = layout.buildDirectory.dir("verification/peafowl-signature-27.5.2").get().asFile
    val inputDex = File(outDir, "classes.dex")
    doFirst {
        outDir.mkdirs()
        val baseApk = File(outDir, "base.apk")
        ZipFile(xapk).use { zip ->
            zip.getInputStream(zip.getEntry("h7.hamzio.emuithemeotg.apk")).use { input ->
                baseApk.outputStream().use { input.copyTo(it) }
            }
        }
        ZipFile(baseApk).use { zip ->
            zip.getInputStream(zip.getEntry("classes.dex")).use { input ->
                inputDex.outputStream().use { input.copyTo(it) }
            }
        }
    }
    args(inputDex.absolutePath, File(outDir, "patched-classes.dex").absolutePath)
}

// Peafowl GMS_28.0.4: the RevenueCat premium force; same XAPK extraction as verifyPeafowl.
tasks.register<JavaExec>("verifyPeafowlPremium") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyPeafowlPremium")
    val xapk = file("../../OriginalApps/Peafowl+Theme+Maker+for+EMUI_GMS_28.0.4.xapk")
    val outDir = layout.buildDirectory.dir("verification/peafowl-premium-28.0.4").get().asFile
    val inputDex = File(outDir, "classes.dex")
    doFirst {
        outDir.mkdirs()
        val baseApk = File(outDir, "base.apk")
        ZipFile(xapk).use { zip ->
            zip.getInputStream(zip.getEntry("h7.hamzio.emuithemeotg.apk")).use { input ->
                baseApk.outputStream().use { input.copyTo(it) }
            }
        }
        ZipFile(baseApk).use { zip ->
            zip.getInputStream(zip.getEntry("classes.dex")).use { input ->
                inputDex.outputStream().use { input.copyTo(it) }
            }
        }
    }
    args(inputDex.absolutePath, File(outDir, "patched-classes.dex").absolutePath)
}

tasks.register<JavaExec>("verifyMonetBundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetBundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetApk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetApk")
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath,
        file(providers.gradleProperty("monetApk").getOrElse("../../Apps/Monet/Monet-1.1.10-patches-0.24.0-unsigned.apk")).absolutePath)
}

val patchVersionSource = layout.buildDirectory.dir("generated/sources/patchVersion")
val generatePatchVersion by tasks.registering {
    inputs.property("bundleVersion", project.version.toString())
    outputs.dir(patchVersionSource)
    doLast {
        val version = project.version.toString()
        check(version.matches(Regex("[0-9A-Za-z.-]+")))
        patchVersionSource.get().file("santodan/patches/PatchBundleVersion.java").asFile.apply {
            parentFile.mkdirs()
            writeText("package santodan.patches; public final class PatchBundleVersion { public static final String VERSION = \"$version\"; private PatchBundleVersion() {} }\n")
        }
    }
}
sourceSets["main"].java.srcDir(patchVersionSource)
tasks.named("compileJava") { dependsOn(generatePatchVersion) }
tasks.named("compileKotlin") { dependsOn(generatePatchVersion) }
tasks.named("sourcesJar") { dependsOn(generatePatchVersion) }
tasks.named("javadoc") { dependsOn(generatePatchVersion) }

// Match Android's SDK lookup on developer machines and GitHub-hosted runners.
// JVM verification sources reference Android types but must not bundle SDK stubs.
val androidSdkDirectory = providers.provider {
    val sdkProperties = Properties()
    rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use {
        sdkProperties.load(it)
    }
    sdkProperties.getProperty("sdk.dir")
        ?: providers.environmentVariable("ANDROID_HOME")
            .orElse(providers.environmentVariable("ANDROID_SDK_ROOT")).orNull
        ?: throw GradleException("Android SDK not found: set sdk.dir in local.properties or ANDROID_HOME / ANDROID_SDK_ROOT")
}
val androidTestJar = androidSdkDirectory.map { file("$it/platforms/android-36/android.jar") }

val nuvioNativeProperties = Properties().apply {
    rootProject.file("contracts/nuvio/native.properties").inputStream().use { load(it) }
}
val nuvioOriginal = file("../../OriginalApps/${nuvioNativeProperties.getProperty("ORIGINAL_APK")}")
val nuvioTargetVersion = nuvioNativeProperties.getProperty("VERSION")

tasks.register<JavaExec>("reportNuvioUpdate") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.ReportNuvioUpdate")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file(providers.gradleProperty("nuvioCandidateApk").getOrElse(nuvioOriginal.absolutePath)).absolutePath,
        layout.buildDirectory.file("reports/nuvio-update.md").get().asFile.absolutePath)
}

tasks.register("verifyNuvioLatest") {
    group = "verification"
    description = "Verify the currently reviewed Nuvio contract, runtime features and packaged patch combinations."
    dependsOn("verifyNuvioLabelCustomization", "verifyNuvioLabelsRuntime", "verifyNuvio111LocalHomeRuntime", "verifyNuvio111HomeTransition", "verifyNuvio111HomeTransitionRuntime", "verifyNuvioMetadataAddon", "verifyNuvioMetadataRuntime", "verifyNuvioMetadataSettingsRuntime", "verifyNuvioSettingsRestart", "verifyNuvioSettingsBackup", "verifyNuvioSettingsTransferRuntime", "verifyNuvioMaintenance", "verifyNuvio111", "verifyNuvio111Launcher", "verifyNuvio111Player",
        "verifyNuvio111CurrentStream", "verifyNuvioPreferredAddon", "verifyNuvioPlaybackButtons", "verifyNuvioIntroDb", "verifyNuvioApkUpdates", "verifyNuvioUpdateInstaller",
        "verifyNuvioUpdateFlow", "verifyNuvioUpdateProgressRuntime", "verifyNuvioUpdateUiRuntime",
        "verifyNuvio111DateStyleRuntime", "verifyNuvio111SettingsMenuRuntime", "verifyNuvio111TrackingDialogs",
        "verifyNuvioCurrentStreamRuntime", "verifyNuvioPreferredAddonRuntime", "verifyNuvio111PlaybackButtonsRuntime",
        "verifyNuvio111IntroDbRuntime", "verifyNuvio111StreamPreloadRuntime", "verifyNuvioProviderRefreshRuntime", "verifyNuvioPlaybackOverlayRuntime", "verifyNuvioSyncBannerRuntime",
        "verifyNuvioSettingsStoreRuntime", "verifyNuvioWatchedSnapshotRuntime", "verifyNuvioPlayerStability",
        "verifyNuvioNextEpisodeCooldown", "verifyNuvio111Bundle",
        "verifyNuvio111MovieReleaseRuntime", "verifyNuvio111RemainingSyncRuntime")
}

tasks.named<JavaCompile>("compileTestJava") {
    source(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/PatchSettingsBackup.java"))
    source(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/LabelCustomization.java"))
}
tasks.register<JavaExec>("verifyNuvioSettingsBackup") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioSettingsBackup")
}
tasks.register<JavaExec>("verifyNuvioSettingsTransferRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioSettingsTransferRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/SettingsTransferActivity.java").absolutePath,
        layout.buildDirectory.dir("verification/settings-transfer-runtime").get().asFile.absolutePath)
}
tasks.register<JavaExec>("verifyNuvioSettingsRestart") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioSettingsRestart")
    args(nuvioOriginal.absolutePath,
        layout.buildDirectory.file("verification/nuvio-settings-restart.dex").get().asFile.absolutePath)
}
tasks.register<JavaExec>("verifyNuvioSettingsTransferApk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioPlaybackApkKt")
    maxHeapSize = "3g"
    val targetApk = file(providers.gradleProperty("nuvioSettingsApk").getOrElse(
        "../../Apps/NuvioTV/NuvioTV-$nuvioTargetVersion-patches-${project.version}-settings-native-ui-v2-all-unsigned.apk"))
    args(nuvioOriginal.absolutePath, targetApk.absolutePath, file(androidSdkDirectory.get()).absolutePath,
        layout.buildDirectory.dir("verification/nuvio-settings-apk/${targetApk.nameWithoutExtension}").get().asFile.absolutePath,
        "Lsoftware/santodan/extension/nuviomenu/SettingsRestartActivity;", "1")
}

dependencies {
    compileOnly(project(":nuvio-contracts"))
    testImplementation(project(":nuvio-contracts"))
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    testImplementation("org.json:json:20240303")
    testImplementation(libs.gson)
    testCompileOnly(files(androidTestJar))
}

tasks.register<JavaExec>("verifyNuvioMaintenance") {
    dependsOn("testClasses", "processResources")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioMaintenance")
    maxHeapSize = "2g"
    args(nuvioOriginal.absolutePath,
        layout.buildDirectory.file("resources/main/extensions/nuvio-settings-menu.mpe").get().asFile.absolutePath,
        layout.buildDirectory.file("verification/nuvio-native-bridges.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyNuvioCurrentStream") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111CurrentStream")
    maxHeapSize = "2g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-current-stream.dex").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioPreferredAddon") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioPreferredAddon")
    maxHeapSize = "2g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-preferred-addon.dex").absolutePath)
    if (providers.gradleProperty("discoverPreferredAddon").isPresent) args("discover")
}

tasks.register<JavaExec>("verifyNuvioPreferredAddonRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioPreferredAddonRuntime")
    args(file("../extensions/nuvio-preferred-addon/src/main/java/software/santodan/extension/nuviopreferred/NuvioPreferredAddon.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioPreferredAddonApk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioPlaybackApkKt")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file(providers.gradleProperty("nuvioPreferredApk").getOrElse("../../Apps/NuvioTV/NuvioTV-1.1.0-beta.8-binge-group-priority-signed.apk")).absolutePath,
        file(androidSdkDirectory.get()).absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-preferred-addon-apk").absolutePath,
        "Lsoftware/santodan/extension/nuviopreferred/NuvioPreferredAddon;", "15")
}

tasks.register<JavaExec>("verifyNuvioCurrentStreamRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioCurrentStreamRuntime")
    args(file("../extensions/nuvio-current-stream/src/main/java/software/santodan/extension/nuviocurrentstream/NuvioCurrentStream.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

kotlin.sourceSets.named("test") {
    kotlin.srcDir("../extensions/nuvio-stream-preload/src/main/java")
}

sourceSets["test"].java.srcDir("../extensions/pillo-weight-import/src/main/java")
sourceSets["test"].java.srcDir("../extensions/pillo-local-backup/src/main/java")
sourceSets["test"].java.srcDir("../extensions/pillo-weight-summary/src/main/java")
tasks.named<org.gradle.api.tasks.compile.JavaCompile>("compileTestJava") {
    source(file("../extensions/nuvio-introdb/src/main/java/software/santodan/extension/nuviointro/Submission.java"))
    source(file("../extensions/monet-displayed-cards/src/main/java/software/santodan/extension/monetcards/CardLimit.java"))
    source(file("../extensions/nuvio-introdb/src/main/java/software/santodan/extension/nuviointro/IntroDbClient.java"))
    source(file("../extensions/nuvio-introdb/src/main/java/software/santodan/extension/nuviointro/SegmentCapture.java"))
    source(file("../extensions/nuvio-playback-buttons/src/main/java/software/santodan/extension/nuviobuttons/ButtonLayout.java"))
}

tasks.register<JavaExec>("verifyNuvioIntroDb") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111IntroDb")
    maxHeapSize = "2g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-introdb.dex").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioIntroDbRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111IntroDbRuntimeKt")
    args(file("../extensions/nuvio-introdb/src/main/java/software/santodan/extension/nuviointro").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioIntroDbApk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioPlaybackApkKt")
    maxHeapSize = "3g"
    val targetApk = file(providers.gradleProperty("nuvioIntroDbApk").getOrElse(
        "../../Apps/NuvioTV/NuvioTV-$nuvioTargetVersion-patches-${project.version}-settings-native-ui-v2-all-unsigned.apk"))
    args(nuvioOriginal.absolutePath,
        targetApk.absolutePath,
        file(androidSdkDirectory.get()).absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-introdb-apk/${targetApk.nameWithoutExtension}").absolutePath,
        "Lsoftware/santodan/extension/nuviointro/NuvioIntroDb;", "5")
}

tasks.register<JavaExec>("verifyNuvioPlaybackButtons") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioPlaybackButtons")
    maxHeapSize = "2g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-playback-buttons.dex").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioPlaybackButtonsRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111PlaybackButtonsRuntimeKt")
    args(file("../extensions/nuvio-playback-buttons/src/main/java/software/santodan/extension/nuviobuttons").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioPlaybackApk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioPlaybackApkKt")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file(providers.gradleProperty("nuvioPlaybackApk").getOrElse("../../Apps/NuvioTV/NuvioTV-1.1.0-beta.10-patches-unsigned.apk")).absolutePath,
        file(androidSdkDirectory.get()).absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-playback-apk").absolutePath)
    if (providers.gradleProperty("nuvioRequireStability").getOrElse("false").toBoolean())
        args("Lsoftware/santodan/extension/nuviobuttons/NuvioPlaybackButtons;", "17", "true")
}

tasks.named<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>("compileTestKotlin") {
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioMergePolicy.java"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioStartupGate.java"))
    source(file("../extensions/nuvio-playback-buttons/src/main/java/software/santodan/extension/nuviobuttons/ButtonLayout.java"))
    source(file("../extensions/nuvio-launcher-channels/src/main/java/software/santodan/extension/nuviolauncher/LauncherModels.kt"))
    source(file("../extensions/nuvio-launcher-channels/src/main/java/software/santodan/extension/nuviolauncher/LauncherDates.kt"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioProviderRefresh.kt"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioMergeWork.kt"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioLocalOverlay.kt"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioHomeTransition.kt"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioLocalHomeUpdates.kt"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioLocalHomeProjection.kt"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioPlaybackJournal.kt"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioLocalWriteContinuation.java"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java"))
}

// The Morphe patch runtime targets Java 11. Pin Java sources explicitly so
// local builds remain reproducible even when Gradle runs on a newer JDK.
tasks.withType<org.gradle.api.tasks.compile.JavaCompile>().configureEach {
    options.release.set(11)
}

// The Java files under src/test are command-line DEX verification programs,
// not JUnit tests. Compile them, but do not fail because no test engine finds
// annotated test methods.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    failOnNoDiscoveredTests.set(false)
}

// Exercise the exact Android runtime accessor table against original app DEX files.
tasks.named<org.gradle.api.tasks.compile.JavaCompile>("compileTestJava") {
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioMergePolicy.java"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java"))
    source(file("../extensions/nuvio-remaining-episodes/src/main/java/software/santodan/extension/nuvioremaining/NuvioBadgeComposition.java"))
    source(file("../extensions/nuvio-airing-series/src/main/java/software/santodan/extension/nuvioairing/NuvioBadgeComposition.java"))
    source(file("../extensions/nuvio-movie-release-dates/src/main/java/software/santodan/extension/nuviomovierelease/MovieReleaseDate.java"))
    source(file("../extensions/nuvio-movie-release-dates/src/main/java/software/santodan/extension/nuviomovierelease/NuvioBadgeComposition.java"))
    source(file("../extensions/nuvio-finale-dates/src/main/java/software/santodan/extension/nuviofinale/NuvioBadgeComposition.java"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioProviderLayout.java"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioWatchedHistory.java"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioBadgeDelta.java"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioProviderBadge.java"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSettingsStoreResolver.java"))
    source(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioStartupGate.java"))
    source(file("../extensions/nuvio-remaining-episodes/src/main/java/software/santodan/extension/nuvioremaining/NuvioEpisodeCounts.java"))
}

tasks {
    register<JavaExec>("verifyFirstDescendantVisibility") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyFirstDescendantVisibilityKt")
        maxHeapSize = "2g"
        args(file("../../OriginalApps/The-First-Descendant-Companion_1.1.5.apks").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/first-descendant-visibility").absolutePath,
            rootProject.file("..").absolutePath)
    }
    register<JavaExec>("verifyFirstDescendant115Experimental") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyFirstDescendantVisibilityKt")
        maxHeapSize = "2g"
        args(file("../../OriginalApps/The-First-Descendant-Companion_1.1.5.apks").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/first-descendant-115-experimental").absolutePath,
            rootProject.file("..").absolutePath, "experimental")
    }
    for (experimental in listOf(false, true)) {
        register<JavaExec>(if (experimental) "verifyFirstDescendant116Experimental" else "verifyFirstDescendant116Visibility") {
            dependsOn("testClasses", "buildAndroid")
            classpath = sourceSets["test"].runtimeClasspath
            mainClass.set("santodan.patches.VerifyFirstDescendantVisibilityKt")
            maxHeapSize = "2g"
            args(file("../../OriginalApps/TFD_Companion-1.1.6.apks.zip").absolutePath,
                file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
                file("${layout.buildDirectory.get()}/verification/first-descendant-116-$experimental").absolutePath,
                rootProject.file("..").absolutePath,
                if (experimental) "experimental" else "regular")
        }
    }
    register<JavaExec>("verifyFirstDescendantDiagnostics") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyFirstDescendantDiagnosticsKt")
        maxHeapSize = "2g"
        args(file("../../OriginalApps/The-First-Descendant-Companion_1.1.5.apks").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/first-descendant-diagnostics").absolutePath)
    }
    register<JavaExec>("verifyFirstDescendantBundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyFirstDescendantBundleKt")
        maxHeapSize = "2g"
        args(file("../../OriginalApps/The-First-Descendant-Companion_1.1.5.apks").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/first-descendant-bundle").absolutePath)
    }
    register<JavaExec>("verifyCarScannerManaged") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScannerManaged")
        maxHeapSize = "1g"
        args(file("../../OriginalApps/Car-Scanner-ELM-OBD2_2.1.50.apk").absolutePath)
    }
    register<JavaExec>("verifyCarScannerManagedBundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScannerManagedBundleKt")
        maxHeapSize = "2g"
        args(file("../../OriginalApps/Car-Scanner-ELM-OBD2_2.1.50.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/carscanner-managed-bundle").absolutePath)
    }
    register<JavaExec>("verifyCarScanner221") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScanner221")
        maxHeapSize = "1g"
        args(file("../../OriginalApps/Car_Scanner-2.2.21.apk").absolutePath)
    }
    register<JavaExec>("verifyCarScanner221Bundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScanner221BundleKt")
        maxHeapSize = "2g"
        args(file("../../OriginalApps/Car_Scanner-2.2.21.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/carscanner-221-bundle").absolutePath)
    }
    register<JavaExec>("verifyCarScanner242") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScanner242")
        maxHeapSize = "1g"
        args(file("../../OriginalApps/Car_Scanner-2.2.42.apk").absolutePath)
    }
    register<JavaExec>("verifyCarScanner242Bundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScanner242BundleKt")
        maxHeapSize = "2g"
        args(file("../../OriginalApps/Car_Scanner-2.2.42.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/carscanner-242-bundle").absolutePath)
    }
    register<JavaExec>("verifyCarScanner252") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScanner252")
        maxHeapSize = "1g"
        args(file("../../OriginalApps/Car_Scanner-2.2.52.apk").absolutePath)
    }
    register<JavaExec>("verifyCarScanner252Bundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScanner252BundleKt")
        maxHeapSize = "2g"
        args(file("../../OriginalApps/Car_Scanner-2.2.52.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/carscanner-252-bundle").absolutePath)
    }
    register<JavaExec>("verifyCarScanner264") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScanner264")
        maxHeapSize = "1g"
        args(file("../../OriginalApps/Car_Scanner-2.2.64.apk").absolutePath)
    }
    register<JavaExec>("verifyCarScanner264Bundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScanner264BundleKt")
        maxHeapSize = "2g"
        args(file("../../OriginalApps/Car_Scanner-2.2.64.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/carscanner-264-bundle").absolutePath)
    }
    register<JavaExec>("verifyCarScannerGeneric") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyCarScannerGeneric")
        maxHeapSize = "1g"
        args(file("../../OriginalApps/Car_Scanner-2.2.52.apk").absolutePath,
            file("../../OriginalApps/Car_Scanner-2.2.64.apk").absolutePath)
    }
    register<JavaExec>("verifyNuvioLauncherUi") {
        dependsOn("testClasses", ":extensions:nuvio-launcher-channels:compileReleaseKotlin", ":extensions:nuvio-launcher-channels:compileReleaseJavaWithJavac")
        classpath = sourceSets["test"].runtimeClasspath + files(
            project(":extensions:nuvio-launcher-channels").layout.buildDirectory.dir("intermediates/built_in_kotlinc/release/compileReleaseKotlin/classes"),
            project(":extensions:nuvio-launcher-channels").layout.buildDirectory.dir("intermediates/javac/release/compileReleaseJavaWithJavac/classes"))
        mainClass.set("santodan.patches.VerifyNuvioLauncherUi")
        args(file("${layout.buildDirectory.get()}/verification/launcher-ui").absolutePath)
    }
    register<JavaExec>("verifyNuvioLauncherDates") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioLauncherDatesKt")
    }
    register<JavaExec>("verifyNuvioLauncherPublisher") {
        dependsOn("testClasses", ":extensions:nuvio-launcher-channels:compileReleaseKotlin", ":extensions:nuvio-launcher-channels:compileReleaseJavaWithJavac")
        classpath = sourceSets["test"].runtimeClasspath + files(
            project(":extensions:nuvio-launcher-channels").layout.buildDirectory.dir("intermediates/built_in_kotlinc/release/compileReleaseKotlin/classes"),
            project(":extensions:nuvio-launcher-channels").layout.buildDirectory.dir("intermediates/javac/release/compileReleaseJavaWithJavac/classes"))
        mainClass.set("santodan.patches.VerifyNuvioLauncherPublisher")
        args(file("${layout.buildDirectory.get()}/verification/launcher-publisher").absolutePath)
    }
    register<JavaExec>("verifyNuvioLauncherBundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioLauncherBundleKt")
        maxHeapSize = "4g"
        args(file("../../OriginalApps/NuvioTV-1.1.0-beta6.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/nuvio-launcher-bundle").absolutePath)
    }
    register<JavaExec>("verifyNuvioLauncherChannels") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioBeta6LauncherKt")
        args(file("../../Skills/inspection-evidence/.inspect-nuvio-beta6").absolutePath)
    }
    register<JavaExec>("verifyNuvioDateLabelStyleRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioBeta6DateStyleRuntime")
        doFirst { file("${layout.buildDirectory.get()}/verification").mkdirs() }
        args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
            file("${layout.buildDirectory.get()}/verification").absolutePath)
    }
    register<JavaExec>("verifyNuvioRemainingSyncRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioRemainingSyncRuntime")
        doFirst { file("${layout.buildDirectory.get()}/verification").mkdirs() }
        args(file("../extensions/nuvio-remaining-episodes/src/main/java/software/santodan/extension/nuvioremaining").absolutePath,
            file("${layout.buildDirectory.get()}/verification").absolutePath)
    }
    register<JavaExec>("verifyNuvioSyncBannerRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioSyncBannerRuntimeKt")
        args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSyncBanner.java").absolutePath,
            file("${layout.buildDirectory.get()}/verification/native-sync-banner").absolutePath)
    }
    register<JavaExec>("verifyNuvioProviderRefreshRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioProviderRefreshRuntimeKt")
    }
    register<JavaExec>("verifyNuvioPlaybackOverlayRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioPlaybackOverlayRuntimeKt")
    }
    register<JavaExec>("verifyNuvioWatchedSnapshotRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioWatchedSnapshotRuntimeKt")
        args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioWatchedSnapshot.java").absolutePath,
            file("${layout.buildDirectory.get()}/verification").absolutePath)
    }
    register<JavaExec>("verifyNuvioTrackingDialogs") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioTrackingDialogs")
        doFirst { file("${layout.buildDirectory.get()}/verification").mkdirs() }
        args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioTrackingDialogs.java").absolutePath,
            file("${layout.buildDirectory.get()}/verification").absolutePath)
    }
    register<JavaExec>("verifyPillo627Runtime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath.filter { it.name != "android.jar" } + files(androidTestJar)
        mainClass.set("santodan.patches.VerifyPillo627Runtime")
        doFirst { file("${layout.buildDirectory.get()}/verification").mkdirs() }
        args(file("${layout.buildDirectory.get()}/verification").absolutePath)
    }
    register<JavaExec>("verifyPillo627Bundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath + files(androidTestJar)
        mainClass.set("santodan.patches.VerifyPillo627BundleKt")
        maxHeapSize = "4g"
        args(file("../../Skills/inspection-evidence/.inspect-pillo-627-play/base.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/pillo-627").absolutePath)
    }
    register<JavaExec>("verifyPilloAnyVersion") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath + files(androidTestJar)
        mainClass.set("santodan.patches.VerifyPilloAnyVersion")
        maxHeapSize = "6g"
        val evidence = "../../Skills/inspection-evidence"
        args(file("../extensions").absolutePath,
            "0.6.20", file("$evidence/.inspect-pillo-620/xyz.rtrvr.pillo.apk").absolutePath,
            "0.6.27", file("$evidence/.inspect-pillo-627-play/base.apk").absolutePath,
            "0.6.30", file("$evidence/.inspect-pillo-630/base.apk").absolutePath,
            "0.6.31", file("$evidence/.inspect-pillo-631/xyz.rtrvr.pillo.apk").absolutePath)
    }
    register<JavaExec>("verifyPillo631Bundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath + files(androidTestJar)
        mainClass.set("santodan.patches.VerifyPillo627BundleKt")
        maxHeapSize = "4g"
        args(file("../../Skills/inspection-evidence/.inspect-pillo-631/xyz.rtrvr.pillo.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/pillo-631").absolutePath, "0.6.31")
    }
    register<JavaExec>("verifyPillo630Bundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath + files(androidTestJar)
        mainClass.set("santodan.patches.VerifyPillo627BundleKt")
        maxHeapSize = "4g"
        args(file("../../Skills/inspection-evidence/.inspect-pillo-630/base.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/pillo-630").absolutePath, "0.6.30")
    }
    register<JavaExec>("verifyPilloProgressWeightBundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath + files(androidTestJar)
        mainClass.set("santodan.patches.VerifyPilloProgressWeightBundleKt")
        maxHeapSize = "4g"
        args(file("../../Skills/inspection-evidence/.inspect-pillo-620/xyz.rtrvr.pillo.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/pillo-progress-weight").absolutePath)
    }
    register<JavaExec>("verifyPilloWeightSummaryBundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyPilloWeightSummaryBundleKt")
        maxHeapSize = "4g"
        args(file("../../Skills/inspection-evidence/.inspect-pillo-620/xyz.rtrvr.pillo.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/pillo-summary-bundle").absolutePath)
        // Optional local merged APK supplying resources for the emulator rebuild; without it the
        // verifier reuses the original APK's resources.
        val merged = file("../../Apps/Pillo/Pillo-0.6.20-patches-1.46.0.apk")
        if (merged.isFile) args(merged.absolutePath)
    }
    register<JavaExec>("verifyPilloLocalArchive") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyPilloLocalArchive")
        args(file("${layout.buildDirectory.get()}/verification").absolutePath)
    }
    register<JavaExec>("verifyPilloLocalBackup") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyPilloLocalBackup")
        args(file("../../Skills/inspection-evidence/.inspect-pillo-620").absolutePath,
            file("${layout.buildDirectory.get()}/verification/pillo-local-backup.dex").absolutePath)
    }
    register<JavaExec>("verifyPilloLocalBackupBundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyPilloLocalBackupBundleKt")
        maxHeapSize = "4g"
        args(file("../../Skills/inspection-evidence/.inspect-pillo-620/xyz.rtrvr.pillo.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/pillo-local-bundle").absolutePath)
    }

    register<JavaExec>("verifyPilloWeightImportBundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyPilloWeightImportBundleKt")
        maxHeapSize = "4g"
        args(file("../../Skills/inspection-evidence/.inspect-pillo-620/xyz.rtrvr.pillo.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/pillo-import-bundle").absolutePath)
    }

    register<JavaExec>("verifyPilloWeightImport") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyPilloWeightImport")
        args(file("../../Skills/inspection-evidence/.inspect-pillo-620").absolutePath,
            file("${layout.buildDirectory.get()}/verification/pillo-weight-import.dex").absolutePath)
    }

    register<JavaExec>("verifyPilloWeightImportRuntime") {
        dependsOn("testClasses")
        // Android's org.json classes are JVM stubs; use the real JSON library first.
        classpath = sourceSets["test"].runtimeClasspath.filter { it.name != "android.jar" } +
            files(androidTestJar)
        mainClass.set("santodan.patches.VerifyPilloWeightImportRuntimeKt")
        providers.gradleProperty("weightBackup").orNull?.let { args(it) }
    }
    register<JavaExec>("verifyNuvioProviderBadge") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioProviderBadge")
    }
    register<JavaExec>("verifyNuvioMovieReleaseRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioMovieReleaseRuntime")
        args(file("../extensions/nuvio-movie-release-dates/src/main/java/software/santodan/extension/nuviomovierelease").absolutePath, file("${layout.buildDirectory.get()}/verification/movie-release-runtime").absolutePath)
    }
    register<JavaExec>("verifyNuvioMovieReleaseDates") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioMovieReleaseDates")
    }
    register<JavaExec>("verifyNuvioStreamPreload") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioStreamPreloadKt")
    }
    register<JavaExec>("verifyNuvioStreamPreloadRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvio111StreamPreloadRuntimeKt")
    }
    register<JavaExec>("verifyNuvioNextEpisodePreload") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioNextEpisodePreloadKt")
    }
    register<JavaExec>("verifyNuvioNextEpisodeCooldown") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioNextEpisodeCooldownKt")
    }
    register<JavaExec>("verifyNuvioPlayerStability") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioPlayerStability")
        args(nuvioOriginal.absolutePath, file("${layout.buildDirectory.get()}/verification/nuvio-player-stability.dex").absolutePath)
    }
    register<JavaExec>("verifyNuvioNextEpisodeBundle") {
        dependsOn("testClasses", "buildAndroid")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioBeta6BundleKt")
        maxHeapSize = "4g"
        args(file("../../OriginalApps/NuvioTV-1.1.0-beta6.apk").absolutePath,
            file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
            file("${layout.buildDirectory.get()}/verification/nuvio-next-episode-bundle").absolutePath)
    }
    register<JavaExec>("verifyNuvioBadgeComposition") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioBadgeComposition")
    }

    register<JavaExec>("verifyNuvioBadgeDelta") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioBadgeDelta")
    }

    register<JavaExec>("verifyNuvioWatchedHistory") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioWatchedHistory")
    }

    register<JavaExec>("verifyNuvioRemainingCounts") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioRemainingCounts")
    }

    register<JavaExec>("verifyNuvioSettingsStoreRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioSettingsStoreRuntime")
    }

    register<JavaExec>("verifyNuvioSettingsMenuRuntime") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyNuvioSettingsMenuRuntime")
        args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/NuvioSettingsMenu.java").absolutePath,
            file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java").absolutePath,
            file("${layout.buildDirectory.get()}/verification/settings-menu-runtime").absolutePath)
    }




    register<JavaExec>("verifyRedditContentFilter") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyRedditContentFilter")
        // Content filters and home flairs target 2026.52.0; guest mode also keeps 2026.37.0.
        args(fileTree("../../Skills/inspection-evidence/reddit-2026.52.0") { include("classes*.dex") }.files.sorted().map { it.absolutePath })
    }

    register<JavaExec>("verifyRedditHiddenActivity") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyRedditHiddenActivity")
        args(fileTree("../../Skills/inspection-evidence/reddit-2026.52.0") { include("classes*.dex") }.files.sorted().map { it.absolutePath })
    }

    register<JavaExec>("verifyRedditBlockedComments") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyRedditBlockedComments")
        args(fileTree("../../Skills/inspection-evidence/reddit-2026.52.0") { include("classes*.dex") }.files.sorted().map { it.absolutePath })
    }

    register<JavaExec>("verifyRedditGuestMode") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyRedditGuestMode")
        args("2026.52.0")
        args(fileTree("../../Skills/inspection-evidence/reddit-2026.52.0") { include("classes*.dex") }.files.sorted().map { it.absolutePath })
    }

    register<JavaExec>("verifyRedditGuestMode37") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyRedditGuestMode")
        args("2026.37.0")
        args(fileTree("../../Skills/inspection-evidence/.inspect-reddit") { include("classes*.dex") }.files.sorted().map { it.absolutePath })
    }

    register<JavaExec>("verifyRedditGuestAnyVersion") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyAnyVersionNames")
        maxHeapSize = "6g"
        args("guest")
        args(listOf("2026.52.0" to "reddit-2026.52.0", "2026.47.0" to "reddit-2026.47.0", "2026.46.0" to "reddit-2026.46.0",
            "2026.45.0" to "reddit-2026.45.0", "2026.37.0" to ".inspect-reddit")
            .map { (version, folder) -> "$version=" + file("../../Skills/inspection-evidence/$folder").absolutePath })
    }

    register<JavaExec>("verifySwtAnyVersion") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyAnyVersionNames")
        maxHeapSize = "2g"
        args("swt")
        args("4.3.1=" + file("../../OriginalApps/Simple_Weight_Tracker-4.3.1-arm64.xapk").absolutePath)
    }

    register<JavaExec>("verifyRedditAnyVersion") {
        dependsOn("testClasses", ":extensions:reddit-filter:compileReleaseJavaWithJavac")
        classpath = sourceSets["test"].runtimeClasspath + files(androidTestJar,
            project(":extensions:reddit-filter").layout.buildDirectory.dir(
                "intermediates/javac/release/compileReleaseJavaWithJavac/classes"))
        mainClass.set("santodan.patches.VerifyRedditAnyVersion")
        maxHeapSize = "8g"
        val evidence = "../../Skills/inspection-evidence"
        args(rootDir.absolutePath)
        args(listOf("2026.52.0", "2026.47.0", "2026.46.0", "2026.45.0").map { "$it=" + file("$evidence/reddit-$it").absolutePath })
        args("2026.37.0=" + file("$evidence/.inspect-reddit").absolutePath)
    }

    register<JavaExec>("verifyRedditFilterScope") {
        dependsOn("testClasses", ":extensions:reddit-filter:compileReleaseJavaWithJavac")
        // android.jar precedes the Kotlin test stubs, whose SharedPreferences is not an interface.
        classpath = sourceSets["test"].java.classesDirectory.let { files(it) } + files(androidTestJar,
            project(":extensions:reddit-filter").layout.buildDirectory.dir(
                "intermediates/javac/release/compileReleaseJavaWithJavac/classes")) + sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyRedditFilterScope")
    }

    register<JavaExec>("verifyRedditPostBatch") {
        dependsOn("testClasses", ":extensions:reddit-filter:compileReleaseJavaWithJavac")
        classpath = sourceSets["test"].runtimeClasspath + files(androidTestJar,
            project(":extensions:reddit-filter").layout.buildDirectory.dir(
                "intermediates/javac/release/compileReleaseJavaWithJavac/classes"))
        mainClass.set("santodan.patches.VerifyRedditPostBatch")
    }

    register<JavaExec>("verifyPilloPatch") {
        dependsOn("testClasses")
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("santodan.patches.VerifyPilloPatch")
        val input = file("../../Skills/inspection-evidence/.inspect-pillo-620/classes15.dex")
        args(input.absolutePath, file("${layout.buildDirectory.get()}/verification/pillo-classes15.dex").absolutePath)
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build, "buildAndroid")

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList", "verifyAndroidBundle")
    }
}

// buildAndroid adds DEX to the JVM archive in place. A later jar/build task can
// replace that archive, so validate after both metadata generation and dexing.
tasks.register("verifyAndroidBundle") {
    group = "verification"
    description = "Reject release bundles without root-level Android DEX entries."
    dependsOn("generatePatchesList")
    doLast {
        val bundle = tasks.named<org.gradle.jvm.tasks.Jar>("jar").get().archiveFile.get().asFile
        ZipFile(bundle).use { zip ->
            val dexEntries = zip.entries().asSequence()
                .filter { !it.isDirectory && it.name.matches(Regex("classes([2-9][0-9]*|1[0-9]+)?\\.dex")) }
                .toList()
            check(dexEntries.any { it.name == "classes.dex" }) {
                "Patch bundle is missing root classes.dex: $bundle"
            }
            dexEntries.forEach { entry ->
                val header = zip.getInputStream(entry).use { it.readNBytes(8) }
                check(entry.size >= 112 && header.size == 8 &&
                    header.copyOfRange(0, 4).contentEquals(byteArrayOf(100, 101, 120, 10)) &&
                    header[7] == 0.toByte()) {
                    "Invalid DEX entry ${entry.name} in $bundle"
                }
            }
            logger.lifecycle("Verified {} Android DEX entries in {}", dexEntries.size, bundle)
        }
    }
}

tasks.register<JavaExec>("verifyNuvioBeta6") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta6")
    maxHeapSize = "2g"
    args("1.1.0-beta.6", file("../../Skills/inspection-evidence/.inspect-nuvio-beta6").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta6.dex").absolutePath)
}

sourceSets["test"].java.srcDir("../extensions/nuvio-stream-preload/src/main/java")
tasks.register<JavaExec>("verifyNuvioBeta6Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta6BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/NuvioTV-1.1.0-beta6.apk").absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta6-bundle").absolutePath,
        file(androidSdkDirectory.get()).absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta6DateStyleRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta6DateStyleRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}
tasks.register<JavaExec>("verifyNuvioBeta6Launcher") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta6LauncherKt")
    args(file("../../Skills/inspection-evidence/.inspect-nuvio-beta6").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta6Player") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta6PlayerKt")
    args(file("${layout.buildDirectory.get()}/verification").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta7") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta7")
    maxHeapSize = "2g"
    args("1.1.0-beta.7", file("../../Skills/inspection-evidence/.inspect-nuvio-beta7").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta7.dex").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta7Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta7BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/NuvioTV-1.1.0-beta7.apk").absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta7-bundle").absolutePath,
        file(androidSdkDirectory.get()).absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta7Launcher") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta7LauncherKt")
    args(file("../../Skills/inspection-evidence/.inspect-nuvio-beta7").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta7Player") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta7PlayerKt")
    args(file("${layout.buildDirectory.get()}/verification").absolutePath)
}

// Historical bundle verifiers remain disabled; use the beta.7 bundle verifier.
kotlin.sourceSets.named("test") {
    kotlin.exclude("**/VerifyNuvioBeta6Bundle.kt")
}
for (taskName in listOf("verifyNuvioBeta6Bundle", "verifyNuvioNextEpisodeBundle")) {
    tasks.named(taskName) { enabled = false }
}

tasks.register<JavaExec>("verifyNuvioBeta7DateStyleRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta7DateStyleRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta7TrackingDialogs") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta7TrackingDialogs")
    args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioTrackingDialogs.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

// Historical fixtures remain on disk; the active verification targets beta7 only.
sourceSets["test"].java.exclude("**/VerifyNuvioBeta6*.java")
kotlin.sourceSets.named("test") { kotlin.exclude("**/VerifyNuvioBeta6*.kt") }
for (taskName in listOf("verifyNuvioBeta6", "verifyNuvioBeta6Launcher", "verifyNuvioBeta6Player", "verifyNuvioBeta6DateStyleRuntime")) {
    tasks.named(taskName) { enabled = false }
}


tasks.register<JavaExec>("verifyNuvioBeta7SettingsMenuRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta7SettingsMenuRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/NuvioSettingsMenu.java").absolutePath,
        file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification/beta7-menu-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioApkUpdates") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioApkUpdates")
    args(nuvioOriginal.absolutePath, file("${layout.buildDirectory.get()}/verification/nuvio-apk-updates.dex").absolutePath)
    providers.gradleProperty("nuvioUpdatesApk").orNull?.let { args(file(it).absolutePath) }
}

tasks.register<JavaExec>("verifyNuvioUpdateInstaller") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioUpdateInstaller")
    args(nuvioOriginal.absolutePath, file("${layout.buildDirectory.get()}/verification/update-installer").absolutePath)
    providers.gradleProperty("nuvioUpdatesApk").orNull?.let { args(file(it).absolutePath) }
}

tasks.register<JavaExec>("verifyMorpheDesktopImport") {
    dependsOn("testClasses", "buildAndroid")
    description = "Load the MPP using only the exact Desktop fat JAR as the patcher runtime."
    // Default: the newest morphe-desktop-<version>-all.jar in the workspace root (E:\Morphe); -PmorpheDesktopJar overrides.
    val desktopJar = providers.gradleProperty("morpheDesktopJar").map { file(it) }.orElse(provider {
        val pattern = Regex("""morphe-desktop-(\d+(?:\.\d+)*)-all\.jar""")
        val version = { f: File -> pattern.matchEntire(f.name)!!.groupValues[1].split('.').map { it.toInt() } }
        rootDir.parentFile.listFiles { f -> pattern.matches(f.name) }.orEmpty()
            .maxWithOrNull { a, b -> version(a).zip(version(b)).map { (x, y) -> x.compareTo(y) }.firstOrNull { it != 0 } ?: version(a).size.compareTo(version(b).size) }
            ?: throw GradleException("No morphe-desktop-*-all.jar in ${rootDir.parentFile}; pass -PmorpheDesktopJar=<path>")
    })
    classpath = files(sourceSets["test"].output.classesDirs, desktopJar)
    doFirst { logger.lifecycle("Morphe Desktop JAR: ${desktopJar.get()}") }
    mainClass.set("santodan.patches.VerifyMorpheDesktopImport")
    args(file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioUpdateFlow") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioUpdateFlow")
    args(nuvioOriginal.absolutePath, file("${layout.buildDirectory.get()}/verification/update-flow.dex").absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta8") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta8")
    maxHeapSize = "2g"
    args(nuvioTargetVersion, file("../../Skills/inspection-evidence/.inspect-nuvio-beta8").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta8.dex").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta8Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta8BundleKt")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta8-bundle").absolutePath,
        file(androidSdkDirectory.get()).absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta8Launcher") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta8LauncherKt")
    args(file("../../Skills/inspection-evidence/.inspect-nuvio-beta8").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta8Player") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta8PlayerKt")
    args(file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta8DateStyleRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta8DateStyleRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta8TrackingDialogs") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta8TrackingDialogs")
    args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioTrackingDialogs.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta8SettingsMenuRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta8SettingsMenuRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/NuvioSettingsMenu.java").absolutePath,
        file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification/beta8-menu-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta9") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta9")
    maxHeapSize = "2g"
    args(nuvioTargetVersion, file("../../Skills/inspection-evidence/.inspect-nuvio-beta9").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta9.dex").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta9Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta9BundleKt")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta9-bundle").absolutePath,
        file(androidSdkDirectory.get()).absolutePath)
    providers.gradleProperty("nuvioBeta9Selections").orNull?.let { args(it) }
}

tasks.register<JavaExec>("verifyNuvioBeta9Launcher") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta9LauncherKt")
    args(file("../../Skills/inspection-evidence/.inspect-nuvio-beta9").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta9Player") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta9PlayerKt")
    args(file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta9DateStyleRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta9DateStyleRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta9TrackingDialogs") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta9TrackingDialogs")
    args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioTrackingDialogs.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta9SettingsMenuRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta9SettingsMenuRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/NuvioSettingsMenu.java").absolutePath,
        file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification/beta9-menu-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta10") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta10")
    maxHeapSize = "2g"
    args(nuvioTargetVersion, file("../../Skills/inspection-evidence/.inspect-nuvio-beta10").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta10.dex").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta10Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta10BundleKt")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta10-bundle").absolutePath,
        file(androidSdkDirectory.get()).absolutePath)
    providers.gradleProperty("nuvioBeta10Selections").orNull?.let { args(it) }
}

tasks.register<JavaExec>("verifyNuvioBeta10Launcher") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta10LauncherKt")
    args(file("../../Skills/inspection-evidence/.inspect-nuvio-beta10").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta10Player") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta10PlayerKt")
    args(file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta10DateStyleRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta10DateStyleRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta10TrackingDialogs") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta10TrackingDialogs")
    args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioTrackingDialogs.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta10SettingsMenuRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta10SettingsMenuRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/NuvioSettingsMenu.java").absolutePath,
        file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification/beta10-menu-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta10MovieReleaseRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta10MovieReleaseRuntime")
    args(file("../extensions/nuvio-movie-release-dates/src/main/java/software/santodan/extension/nuviomovierelease").absolutePath,
        file("${layout.buildDirectory.get()}/verification/beta10-movie-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta10RemainingSyncRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta10RemainingSyncRuntime")
    doFirst { file("${layout.buildDirectory.get()}/verification").mkdirs() }
    args(file("../extensions/nuvio-remaining-episodes/src/main/java/software/santodan/extension/nuvioremaining").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta12") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta12")
    maxHeapSize = "2g"
    args(nuvioTargetVersion, file("../../Skills/inspection-evidence/.inspect-nuvio-beta12").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta12.dex").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta12Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta12BundleKt")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta12-bundle").absolutePath,
        file(androidSdkDirectory.get()).absolutePath)
    providers.gradleProperty("nuvioBeta12Selections").orNull?.let { args(it) }
}

tasks.register<JavaExec>("verifyNuvioBeta12Launcher") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta12LauncherKt")
    args(file("../../Skills/inspection-evidence/.inspect-nuvio-beta12").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta12Player") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta12PlayerKt")
    args(file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta12DateStyleRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta12DateStyleRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta12TrackingDialogs") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta12TrackingDialogs")
    args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioTrackingDialogs.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta12SettingsMenuRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta12SettingsMenuRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/NuvioSettingsMenu.java").absolutePath,
        file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification/beta12-menu-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta12MovieReleaseRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta12MovieReleaseRuntime")
    args(file("../extensions/nuvio-movie-release-dates/src/main/java/software/santodan/extension/nuviomovierelease").absolutePath,
        file("${layout.buildDirectory.get()}/verification/beta12-movie-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta12RemainingSyncRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta12RemainingSyncRuntime")
    doFirst { file("${layout.buildDirectory.get()}/verification").mkdirs() }
    args(file("../extensions/nuvio-remaining-episodes/src/main/java/software/santodan/extension/nuvioremaining").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta13") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta13")
    maxHeapSize = "2g"
    args(nuvioTargetVersion, file("../../Skills/inspection-evidence/.inspect-nuvio-beta13").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta13.dex").absolutePath)
}


tasks.register<JavaExec>("verifyNuvioBeta13Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta13BundleKt")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-beta13-bundle").absolutePath,
        file(androidSdkDirectory.get()).absolutePath)
    providers.gradleProperty("nuvioBeta13Selections").orNull?.let { args(it) }
}

tasks.register<JavaExec>("verifyNuvioBeta13Launcher") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta13LauncherKt")
    args(file("../../Skills/inspection-evidence/.inspect-nuvio-beta13").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta13Player") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta13PlayerKt")
    args(file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta13DateStyleRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta13DateStyleRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioDateColorApk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioDateColorApk")
    args(providers.gradleProperty("nuvioDateColorApk").getOrElse(
        "../../Apps/NuvioTV/NuvioTV-1.1.0-beta.13-patches-0.16.5-date-opacity-all-unsigned.apk"))
}


tasks.register<JavaExec>("verifyNuvioBeta13TrackingDialogs") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta13TrackingDialogs")
    args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioTrackingDialogs.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta13SettingsMenuRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta13SettingsMenuRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/NuvioSettingsMenu.java").absolutePath,
        file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification/beta13-menu-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta13MovieReleaseRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta13MovieReleaseRuntime")
    args(file("../extensions/nuvio-movie-release-dates/src/main/java/software/santodan/extension/nuviomovierelease").absolutePath,
        file("${layout.buildDirectory.get()}/verification/beta13-movie-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvioBeta13RemainingSyncRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioBeta13RemainingSyncRuntime")
    doFirst { file("${layout.buildDirectory.get()}/verification").mkdirs() }
    args(file("../extensions/nuvio-remaining-episodes/src/main/java/software/santodan/extension/nuvioremaining").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio110") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio110")
    maxHeapSize = "2g"
    args(nuvioTargetVersion, file("../../Skills/inspection-evidence/.inspect-nuvio-110").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-110.dex").absolutePath)
}


tasks.register<JavaExec>("verifyNuvio110Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio110BundleKt")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-110-bundle").absolutePath,
        file(androidSdkDirectory.get()).absolutePath)
    providers.gradleProperty("nuvio110Selections").orNull?.let { args(it) }
}

tasks.register<JavaExec>("verifyNuvio110Launcher") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio110LauncherKt")
    args(file("../../Skills/inspection-evidence/.inspect-nuvio-110").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio110Player") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio110PlayerKt")
    args(file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio110DateStyleRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio110DateStyleRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio110TrackingDialogs") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio110TrackingDialogs")
    args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioTrackingDialogs.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio110SettingsMenuRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio110SettingsMenuRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/NuvioSettingsMenu.java").absolutePath,
        file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification/110-menu-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio110MovieReleaseRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio110MovieReleaseRuntime")
    args(file("../extensions/nuvio-movie-release-dates/src/main/java/software/santodan/extension/nuviomovierelease").absolutePath,
        file("${layout.buildDirectory.get()}/verification/110-movie-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio110RemainingSyncRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio110RemainingSyncRuntime")
    doFirst { file("${layout.buildDirectory.get()}/verification").mkdirs() }
    args(file("../extensions/nuvio-remaining-episodes/src/main/java/software/santodan/extension/nuvioremaining").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}


tasks.register<JavaExec>("verifyNuvio111") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111")
    maxHeapSize = "2g"
    args(nuvioTargetVersion, file("../../Skills/inspection-evidence/.inspect-nuvio-111").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-111.dex").absolutePath)
}


tasks.register<JavaExec>("verifyNuvio111Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111BundleKt")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp").absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-111-bundle").absolutePath,
        file(androidSdkDirectory.get()).absolutePath)
    providers.gradleProperty("nuvio111Selections").orNull?.let { args(it) }
}

tasks.register<JavaExec>("verifyNuvio111Launcher") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111LauncherKt")
    args(file("../../Skills/inspection-evidence/.inspect-nuvio-111").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111Player") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111PlayerKt")
    args(file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111DateStyleRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111DateStyleRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111TrackingDialogs") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111TrackingDialogs")
    args(file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioTrackingDialogs.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111SettingsMenuRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111SettingsMenuRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu/NuvioSettingsMenu.java").absolutePath,
        file("../extensions/nuvio-merged-progress/src/main/java/software/santodan/extension/nuviomerged/NuvioSourceContinuation.java").absolutePath,
        file("${layout.buildDirectory.get()}/verification/111-menu-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111MovieReleaseRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111MovieReleaseRuntime")
    args(file("../extensions/nuvio-movie-release-dates/src/main/java/software/santodan/extension/nuviomovierelease").absolutePath,
        file("${layout.buildDirectory.get()}/verification/111-movie-runtime").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111RemainingSyncRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111RemainingSyncRuntime")
    doFirst { file("${layout.buildDirectory.get()}/verification").mkdirs() }
    args(file("../extensions/nuvio-remaining-episodes/src/main/java/software/santodan/extension/nuvioremaining").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}


tasks.register("verifyMonetCatalogRuntime") {
    dependsOn("verifyMonetCatalog1110Runtime")
}

tasks.register("verifyMonetCatalog") {
    dependsOn("verifyMonetCatalog1110")
}

tasks.register("verifyMonetCatalogBundle") {
    dependsOn("verifyMonetCatalog1110Bundle")
}

tasks.register("verifyMonetCatalogApk") {
    dependsOn("verifyMonetCatalog1110Apk")
}

tasks.register<JavaExec>("verifyMonetCatalog110") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog110")
    args(file("../../OriginalApps/monet-1.1.0.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/catalog-110-hooks.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog110Runtime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog110Runtime")
    args(file("../extensions/monet-catalog-channels/src/main/java/software/santodan/extension/monetchannels/MonetCatalogChannels.java").absolutePath,
        layout.buildDirectory.dir("verification/monet/catalog-110-runtime").get().asFile.absolutePath,
        file("src/test/fixtures/monet-catalog-110/Fixture.java").absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog110Bundle") {
    dependsOn("testClasses","buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog110BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/monet-1.1.0.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/catalog-110-bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog110Apk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog110Apk")
    args(file("../../OriginalApps/monet-1.1.0.apk").absolutePath,
        file(providers.gradleProperty("monetCatalog110Apk").getOrElse("../../Apps/Monet/monet-1.1.0-catalog-rows-unsigned.apk")).absolutePath,
        providers.gradleProperty("monetCatalog110Cards").getOrElse("false"),
        providers.gradleProperty("monetCatalog110Premium").getOrElse("false"))
}

// Unversioned entry points follow the latest workspace target; historical verifier
// sources/fixtures are retained without extending their old-version contracts.
tasks.register("verifyMonetDisplayedCardsRuntime") {
    dependsOn("verifyMonetDisplayedCards112Runtime")
}

tasks.register<JavaExec>("verifyMonetDisplayedCards110Runtime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCardsRuntime")
    args(file("src/test/fixtures/monet-cards-110").absolutePath,
        file("../extensions/monet-displayed-cards/src/main/java").absolutePath,
        layout.buildDirectory.dir("verification/monet/displayed-cards-110-runtime").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards110") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards110")
    args(file("../../OriginalApps/monet-1.1.0.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/displayed-cards-110-hooks.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards110Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards110BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/monet-1.1.0.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/displayed-cards-110-bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards110Apk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards110Apk")
    args(file("../../OriginalApps/monet-1.1.0.apk").absolutePath,
        file(providers.gradleProperty("monetCards110Apk").getOrElse("../../Apps/Monet/monet-1.1.0-displayed-cards-unsigned.apk")).absolutePath,
        providers.gradleProperty("monetCards110Premium").getOrElse("false"))
}

tasks.register("verifyMonetDisplayedCards") {
    dependsOn("verifyMonetDisplayedCards1110")
}

tasks.register("verifyMonetDisplayedCardsBundle") {
    dependsOn("verifyMonetDisplayedCards1110Bundle")
}

tasks.register("verifyMonetDisplayedCardsApk") {
    dependsOn("verifyMonetDisplayedCards1110Apk")
}

// Reviewed Monet 1.1.1 contracts; historical fixture tasks remain unchanged.
tasks.register<JavaExec>("verifyMonetCatalog111") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog111")
    args(file("../../OriginalApps/monet-1.1.1.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/catalog-111-hooks.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog111Runtime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog111Runtime")
    args(file("../extensions/monet-catalog-channels/src/main/java/software/santodan/extension/monetchannels/MonetCatalogChannels.java").absolutePath,
        layout.buildDirectory.dir("verification/monet/catalog-111-runtime").get().asFile.absolutePath,
        file("src/test/fixtures/monet-catalog-111/Fixture.java").absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog111Bundle") {
    dependsOn("testClasses","buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog111BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/monet-1.1.1.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/catalog-111-bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog111Apk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog111Apk")
    args(file("../../OriginalApps/monet-1.1.1.apk").absolutePath,
        file(providers.gradleProperty("monetCatalog111Apk").getOrElse("../../Apps/Monet/monet-1.1.1-catalog-rows-unsigned.apk")).absolutePath,
        providers.gradleProperty("monetCatalog111Cards").getOrElse("false"),
        providers.gradleProperty("monetCatalog111Premium").getOrElse("false"))
}

tasks.register<JavaExec>("verifyMonetDisplayedCards111") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards111")
    args(file("../../OriginalApps/monet-1.1.1.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/displayed-cards-111-hooks.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards111Runtime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCardsRuntime")
    args(file("src/test/fixtures/monet-cards-111").absolutePath,
        file("../extensions/monet-displayed-cards/src/main/java").absolutePath,
        layout.buildDirectory.dir("verification/monet/displayed-cards-111-runtime").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards111Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards111BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/monet-1.1.1.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/displayed-cards-111-bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards111Apk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards111Apk")
    args(file("../../OriginalApps/monet-1.1.1.apk").absolutePath,
        file(providers.gradleProperty("monetCards111Apk").getOrElse("../../Apps/Monet/monet-1.1.1-displayed-cards-unsigned.apk")).absolutePath,
        providers.gradleProperty("monetCards111Premium").getOrElse("false"))
}

// Reviewed latest Monet 1.1.2 cards/catalog contracts; the 1.1.1 tasks above are retained.
tasks.register<JavaExec>("verifyMonetCatalog112") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog112")
    args(file("../../OriginalApps/monet-1.1.2.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/catalog-112-hooks.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog112Runtime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog112Runtime")
    args(file("../extensions/monet-catalog-channels/src/main/java/software/santodan/extension/monetchannels/MonetCatalogChannels.java").absolutePath,
        layout.buildDirectory.dir("verification/monet/catalog-112-runtime").get().asFile.absolutePath,
        file("src/test/fixtures/monet-catalog-112/Fixture.java").absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog112Bundle") {
    dependsOn("testClasses","buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog112BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/monet-1.1.2.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/catalog-112-bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog112Apk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog112Apk")
    args(file("../../OriginalApps/monet-1.1.2.apk").absolutePath,
        file(providers.gradleProperty("monetCatalog112Apk").getOrElse("../../Apps/Monet/monet-1.1.2-catalog-rows-unsigned.apk")).absolutePath,
        providers.gradleProperty("monetCatalog112Cards").getOrElse("false"),
        providers.gradleProperty("monetCatalog112Premium").getOrElse("false"))
}

tasks.register<JavaExec>("verifyMonetDisplayedCards112") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards112")
    args(file("../../OriginalApps/monet-1.1.2.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/displayed-cards-112-hooks.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards112Runtime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCardsRuntime")
    args(file("src/test/fixtures/monet-cards-112").absolutePath,
        file("../extensions/monet-displayed-cards/src/main/java").absolutePath,
        layout.buildDirectory.dir("verification/monet/displayed-cards-112-runtime").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards112Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards112BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/monet-1.1.2.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/displayed-cards-112-bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards112Apk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards112Apk")
    args(file("../../OriginalApps/monet-1.1.2.apk").absolutePath,
        file(providers.gradleProperty("monetCards112Apk").getOrElse("../../Apps/Monet/monet-1.1.2-displayed-cards-unsigned.apk")).absolutePath,
        providers.gradleProperty("monetCards112Premium").getOrElse("false"))
}

tasks.register<JavaExec>("verifyMonetCatalog1110") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog1110")
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/catalog-1110-hooks.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog1110Runtime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog1110Runtime")
    args(file("../extensions/monet-catalog-channels/src/main/java/software/santodan/extension/monetchannels/MonetCatalogChannels.java").absolutePath,
        layout.buildDirectory.dir("verification/monet/catalog-1110-runtime").get().asFile.absolutePath,
        file("src/test/fixtures/monet-catalog-1110/Fixture.java").absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog1110Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog1110BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/catalog-1110-bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetCatalog1110Apk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetCatalog1110Apk")
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath,
        file(providers.gradleProperty("monetCatalog1110Apk").getOrElse("../../Apps/Monet/monet-1.1.10-catalog-rows-unsigned.apk")).absolutePath,
        providers.gradleProperty("monetCatalog1110Cards").getOrElse("false"))
}

// Monet 1.1.10 replaced the number picker by a value selector; no Compose fixtures are needed.
tasks.register<JavaExec>("verifyMonetDisplayedCards1110") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards1110")
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath,
        layout.buildDirectory.file("verification/monet/displayed-cards-1110-hooks.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards1110Bundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards1110BundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/displayed-cards-1110-bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyMonetDisplayedCards1110Apk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetDisplayedCards1110Apk")
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath,
        file(providers.gradleProperty("monetCards1110Apk").getOrElse("../../Apps/Monet/monet-1.1.10-displayed-cards-unsigned.apk")).absolutePath)
}

// Fylo's latest Google Play original, preserving the configuration splits separately.
val monetRetained = providers.gradleProperty("monetRetained")
    .getOrElse(layout.buildDirectory.dir("verification/monet").get().asFile.absolutePath)

tasks.register<JavaExec>("verifyMonetAnyVersion") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetAny")
    maxHeapSize = "5g"
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath, file("../../OriginalApps/monet-1.1.2.apk").absolutePath,
        file("$monetRetained/catalog-111-bundle/selection-0").absolutePath,
        file("$monetRetained/displayed-cards-111-bundle/selection-0").absolutePath,
        file("../../Skills/inspection-evidence/.inspect-monet-1.0.97/installed-before-content-v2.apk").absolutePath,
        layout.buildDirectory.dir("verification/monet/any-version").get().asFile.absolutePath,
        file("../extensions/monet-catalog-channels/src/main/java/software/santodan/extension/monetchannels/MonetCatalogChannels.java").absolutePath,
        file("src/test/fixtures/monet-catalog-1110/Fixture.java").absolutePath)
}

tasks.register<JavaExec>("verifyMonetAnyVersionBundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyMonetAnyBundleKt")
    maxHeapSize = "5g"
    args(file("../../OriginalApps/monet-1.1.10.apk").absolutePath, file("../../OriginalApps/monet-1.1.2.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/monet/any-version-bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyFylo") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyFylo")
    args(file("../../OriginalApps/Fylo/3.3/base.apk").absolutePath,
        layout.buildDirectory.file("verification/fylo/billing.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyFyloBundle") {
    dependsOn("testClasses", "buildAndroid")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyFyloBundleKt")
    maxHeapSize = "3g"
    args(file("../../OriginalApps/Fylo/3.3/base.apk").absolutePath,
        layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath,
        layout.buildDirectory.dir("verification/fylo/bundle").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyFyloApk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyFylo")
    maxHeapSize = "3g"
    args("--apk", file("../../OriginalApps/Fylo/3.3/base.apk").absolutePath,
        file(providers.gradleProperty("fyloApk").getOrElse("../../Apps/Fylo/Fylo-3.3-pro-unsigned.apk")).absolutePath)
}


tasks.register<JavaExec>("verifyNuvioMetadataAddon") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioMetadataAddon")
    args(nuvioOriginal.absolutePath,
        layout.buildDirectory.file("verification/nuvio-metadata/hooks.dex").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyNuvioMetadataRuntime") {
    dependsOn("testClasses", ":extensions:nuvio-metadata-addon:compileReleaseKotlin")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioMetadataRuntimeKt")
    args(layout.buildDirectory.dir("verification").get().asFile.absolutePath,
        project(":extensions:nuvio-metadata-addon").layout.buildDirectory.dir("intermediates/built_in_kotlinc/release/compileReleaseKotlin/classes").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyNuvioMetadataSettingsRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioMetadataSettingsRuntime")
    args(file("../extensions/nuvio-metadata-addon/src/main/java/software/santodan/extension/nuviometadata/NuvioMetadataSettings.java").absolutePath,
        layout.buildDirectory.dir("verification").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyNuvioMetadataApk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioMetadataApk")
    args(file(providers.gradleProperty("nuvioMetadataApk").getOrElse("../../Apps/NuvioTV/NuvioTV-1.1.0-metadata-library-all-unsigned.apk")).absolutePath)
}


tasks.register<JavaExec>("verifyNuvio111CurrentStream") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111CurrentStream")
    maxHeapSize = "2g"
    args(nuvioOriginal.absolutePath,
        file("${layout.buildDirectory.get()}/verification/nuvio-current-stream.dex").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111IntroDbRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111IntroDbRuntimeKt")
    args(file("../extensions/nuvio-introdb/src/main/java/software/santodan/extension/nuviointro").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111PlaybackButtonsRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111PlaybackButtonsRuntimeKt")
    args(file("../extensions/nuvio-playback-buttons/src/main/java/software/santodan/extension/nuviobuttons").absolutePath,
        file("${layout.buildDirectory.get()}/verification").absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111StreamPreloadRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111StreamPreloadRuntimeKt")
}

tasks.register<JavaExec>("verifyNuvio111Apk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111Apk")
    args(file(providers.gradleProperty("nuvio111Apk").getOrElse(
        "../../Apps/NuvioTV/NuvioTV-1.1.1-patches-${project.version}-all-unsigned.apk")).absolutePath)
}

tasks.register<JavaExec>("verifyNuvio111HomeTransition") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111HomeTransition")
    args(nuvioOriginal.absolutePath, layout.buildDirectory.file("verification/nuvio-111-home-transition.dex").get().asFile.absolutePath)
    providers.gradleProperty("nuvio111TransitionApk").orNull?.let { args(file(it).absolutePath) }
}

tasks.register<JavaExec>("verifyNuvio111HomeTransitionRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111HomeTransitionRuntimeKt")
}


tasks.register<JavaExec>("verifyNuvio111LocalHomeRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvio111LocalHomeRuntimeKt")
    args(layout.buildDirectory.dir("verification").get().asFile.absolutePath)
}


tasks.register<JavaExec>("verifyNuvioLabelCustomization") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioLabelCustomization")
    maxHeapSize = "3g"
    args(nuvioOriginal.absolutePath, layout.buildDirectory.dir("verification/nuvio-labels").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyNuvioLabelsRuntime") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioLabelsRuntime")
    args(file("../extensions/nuvio-settings-menu/src/main/java/software/santodan/extension/nuviomenu").absolutePath,
        layout.buildDirectory.dir("verification").get().asFile.absolutePath)
}

tasks.register<JavaExec>("verifyNuvioLabelsApk") {
    dependsOn("testClasses")
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("santodan.patches.VerifyNuvioLabelsApk")
    args(file(providers.gradleProperty("nuvioLabelsApk").getOrElse("../../Apps/NuvioTV/NuvioTV-1.1.1-patches-${project.version}-all-labels-added-badges-unsigned.apk")).absolutePath)
}
