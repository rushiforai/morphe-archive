import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.HexFormat

plugins {
    kotlin("jvm") version "2.4.21"
}

repositories {
    mavenCentral()
    google()
}

version = providers.gradleProperty("version").get()
kotlin {
    jvmToolchain(21)
    compilerOptions.jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
}
tasks.withType<JavaCompile>().configureEach { options.release = 17 }

val desktopVersion = "2.4.0"
val desktopJar = layout.buildDirectory.file("tools/morphe-desktop-$desktopVersion.jar")
val downloadDesktop = tasks.register("downloadMorpheDesktop") {
    outputs.file(desktopJar)
    doLast {
        val output = desktopJar.get().asFile
        val download = output.resolveSibling("${output.name}.download")
        val sha256 = "d5f75c05e6c84731dc18faa658810a3ed49ab32d60b756da8503432e78cf1477"
        output.parentFile.mkdirs()

        try {
            val connection = URI(
                "https://github.com/MorpheApp/morphe-desktop/releases/download/v$desktopVersion/morphe-desktop-$desktopVersion-all.jar"
            ).toURL().openConnection()
            connection.connectTimeout = 30_000
            connection.readTimeout = 30_000
            val digest = MessageDigest.getInstance("SHA-256")
            DigestInputStream(connection.getInputStream(), digest).use { input ->
                download.outputStream().use { input.copyTo(it) }
            }

            check(HexFormat.of().formatHex(digest.digest()) == sha256) {
                "Downloaded Morphe Desktop checksum does not match."
            }
            Files.move(download.toPath(), output.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            download.delete()
        }
    }
}

val morpheClasspath = files(desktopJar).builtBy(downloadDesktop)
val d8 = configurations.create("d8")
val androidStub = configurations.create("androidStub")
val extension = sourceSets.create("extension")
val extensionDex = layout.buildDirectory.dir("extension-dex")
val bundleDex = layout.buildDirectory.dir("bundle-dex")

dependencies {
    compileOnly(morpheClasspath)
    add(d8.name, "com.android.tools:r8:8.13.17")
    add(androidStub.name, "com.google.android:android:4.1.1.4") { isTransitive = false }
}

extension.compileClasspath += androidStub

val extensionJar = tasks.register<Jar>("extensionJar") {
    archiveClassifier = "extension"
    from(extension.output)
}

val dexExtension = tasks.register<JavaExec>("dexExtension") {
    val extensionOutput = extensionDex.get().asFile
    inputs.file(extensionJar.flatMap { it.archiveFile })
    outputs.dir(extensionOutput)
    classpath = d8
    mainClass = "com.android.tools.r8.D8"
    doFirst {
        extensionOutput.mkdirs()
        args(
            "--min-api", "26", "--lib", androidStub.singleFile.absolutePath,
            "--output", extensionOutput.absolutePath,
            extensionJar.get().archiveFile.get().asFile.absolutePath,
        )
    }
}

tasks.jar {
    manifest.attributes(
        "Name" to "Messages Patches",
        "Description" to "Quick reaction and snooze banner customization for Google Messages",
        "Version" to project.version.toString(),
        "Source" to "https://github.com/BryceKrispy9/messages-patches",
        "Author" to "BryceKrispy9",
        "License" to "GPL-3.0-only",
    )
    from(dexExtension.map { extensionDex.get().file("classes.dex") }) {
        into("extensions")
        rename { "emoji-renderer.mpe" }
    }
}

val dexPatches = tasks.register<JavaExec>("dexPatches") {
    val bundleOutput = bundleDex.get().asFile
    inputs.file(tasks.jar.flatMap { it.archiveFile })
    outputs.dir(bundleOutput)
    classpath = d8
    mainClass = "com.android.tools.r8.D8"
    doFirst {
        bundleOutput.mkdirs()
        args(
            "--min-api", "26", "--lib", androidStub.singleFile.absolutePath,
            "--classpath", desktopJar.get().asFile.absolutePath,
            "--output", bundleOutput.absolutePath,
            tasks.jar.get().archiveFile.get().asFile.absolutePath,
        )
    }
}

tasks.register<Jar>("bundle") {
    archiveFileName = "patches-${project.version}.mpp"
    manifest.from(tasks.jar.get().manifest)
    from(tasks.jar.map { zipTree(it.archiveFile.get().asFile) }) {
        exclude("META-INF/MANIFEST.MF")
    }
    from(dexPatches.map { bundleDex.get().file("classes.dex") })
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}
