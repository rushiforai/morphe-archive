import java.util.Properties
import java.util.zip.ZipFile

group = "app.yydarlinker"

patches {
    about {
        name = "Anchored AI Captions"
        description = "Real-time translated YouTube captions through a user-provided OpenAI-compatible API"
        source = "https://github.com/YYDarlinker/morphe-ai-caption-translator"
        author = "YYDarlinker"
        contact = "https://github.com/YYDarlinker/morphe-ai-caption-translator/issues"
        website = "https://github.com/YYDarlinker/morphe-ai-caption-translator"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the patch-list generator but is
// never bundled into the patched YouTube APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks.processResources {
    from(rootProject.file("NOTICE")) {
        into("license")
        rename { "anchored-ai-captions-notice.txt" }
    }
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"
        dependsOn("buildAndroid")
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        args(layout.buildDirectory.file("libs/patches-${project.version}.mpp").get().asFile.absolutePath)
    }

    publish {
        dependsOn("generatePatchesList")
    }
}

// Explicit, opt-in separate-bundle integration; never part of publication assets.
// An official distribution JAR can supply the same Patcher for local composition checks.
val localCompositionPatcherJar = providers.gradleProperty("composition.patcherJar").orNull?.let { file(it) }
localCompositionPatcherJar?.let { jar ->
    val version = ZipFile(jar).use { zip ->
        Properties().apply {
            zip.getInputStream(zip.getEntry("app/morphe/patcher/version.properties")).use { load(it) }
        }.getProperty("version")
    }
    require(version == libs.versions.morphe.patcher.get()) { "Composition Patcher version mismatch: $version" }
}
dependencies {
    if (localCompositionPatcherJar != null) {
        testImplementation(files(localCompositionPatcherJar))
    } else {
        testImplementation("io.github.morpheapp:morphe-patcher:${libs.versions.morphe.patcher.get()}")
    }
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    testImplementation("com.android.tools.build:apkzlib:9.1.1")
    testImplementation("com.google.guava:guava:33.5.0-jre")
}
tasks.named<org.gradle.api.tasks.testing.Test>("test") { failOnNoDiscoveredTests.set(false) }
tasks.register<JavaExec>("verifyComposition") {
    dependsOn(tasks.named("testClasses"))
    dependsOn(tasks.named("buildAndroid"))
    classpath=sourceSets["test"].runtimeClasspath-sourceSets["main"].output
    mainClass.set("validation.CompositionHarnessKt")
    maxHeapSize="6G"
    listOf("input","official","addon","output","selection","compile","fault","compile-failed","dex-only").forEach { key ->
        providers.gradleProperty("composition.$key").orNull?.let { args("--$key",it) }
    }
}
tasks.register<JavaExec>("auditComposition") {
    dependsOn(tasks.named("testClasses"))
    dependsOn(tasks.named("buildAndroid"))
    classpath=sourceSets["test"].runtimeClasspath-sourceSets["main"].output
    mainClass.set("validation.CompositionDexAuditKt")
    maxHeapSize="4G"
    providers.gradleProperty("composition.apk").orNull?.let { args(it) }
    val sdk = providers.environmentVariable("ANDROID_HOME").orElse(providers.environmentVariable("ANDROID_SDK_ROOT"))
    doFirst {
        val platforms = file("${sdk.get()}/platforms")
        val androidJar = platforms.listFiles().orEmpty().map { it.resolve("android.jar") }
            .filter { it.isFile }.maxByOrNull { it.parentFile.name.removePrefix("android-").substringBefore('.').toIntOrNull() ?: 0 }
        args(requireNotNull(androidJar) { "Composition register audit requires an Android SDK platform" })
    }
}

// Opt-in resource contracts against the settings patch loaded from the specified frozen MPP.
tasks.register<JavaExec>("verifyCaptionSettingsResources") {
    dependsOn(tasks.named("testClasses"))
    workingDir = rootProject.projectDir
    classpath = sourceSets["test"].runtimeClasspath - sourceSets["main"].output
    mainClass.set("validation.CaptionSettingsResourceTest")
    maxHeapSize = "2G"
    listOf("input", "addon", "output", "expect").forEach { key ->
        providers.gradleProperty("captionResources.$key").orNull?.let { args("--$key", it) }
    }
}
