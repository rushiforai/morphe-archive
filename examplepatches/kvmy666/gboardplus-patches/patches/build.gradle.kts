import org.gradle.process.CommandLineArgumentProvider

plugins {
    kotlin("jvm")
}

group = "io.github.kvmy666.gboardplus.patches"
version = rootProject.version

repositories {
    mavenLocal()
    mavenCentral()
    google()
    maven {
        url = uri("https://jitpack.io")
        content {
            includeGroup("com.github.MorpheApp.smali")
            includeGroup("com.github.MorpheApp")
        }
    }
}

// ── Android dex generation ──────────────────────────────────────────────
// Morphe on Android names patch classes from the bundle's .class entries but loads them through a
// DexClassLoader over the bundle, so the .mpp needs a root classes.dex. Desktop loads the same
// .class entries through a URLClassLoader, so both forms must stay in the archive.
val sdkDir = System.getenv("ANDROID_HOME")?.let(::File)
    ?: throw GradleException("ANDROID_HOME must point at an Android SDK")

val androidJar = listOf("android-37.0", "android-36")
    .map { sdkDir.resolve("platforms/$it/android.jar") }
    .firstOrNull { it.isFile }
    ?: throw GradleException(
        "Android SDK platform jar not found. Looked for android-37.0 and android-36 under " +
            sdkDir.resolve("platforms") + ". Set ANDROID_HOME to an installed Android SDK."
    )

val buildToolsDir = sdkDir.resolve("build-tools")
val buildToolsWithD8 = buildToolsDir.listFiles { dir -> dir.isDirectory && dir.resolve("lib/d8.jar").isFile }
    ?.sortedByDescending { it.name }
    ?.map { it.resolve("lib/d8.jar") }
    .orEmpty()
val buildToolsWithR8 = buildToolsDir.listFiles { dir -> dir.isDirectory && dir.resolve("lib/r8.jar").isFile }
    ?.sortedByDescending { it.name }
    ?.map { it.resolve("lib/r8.jar") }
    .orEmpty()
val d8Jar = (buildToolsWithD8 + buildToolsWithR8 + listOf(sdkDir.resolve("cmdline-tools/latest/lib/r8.jar")))
    .firstOrNull { it.isFile }
    ?: throw GradleException(
        "D8/R8 jar not found. Looked for build-tools/*/lib/{d8,r8}.jar under " + buildToolsDir +
            " and " + sdkDir.resolve("cmdline-tools/latest/lib/r8.jar") + ". Install build-tools or cmdline-tools."
    )

logger.lifecycle("Gboard+ patches: using Android platform jar ${androidJar.absolutePath}")
logger.lifecycle("Gboard+ patches: using D8/R8 ${d8Jar.absolutePath}")

// Separate configuration so gson is available at runtime for the generatePatchesList task but
// never bundled into the patch archive.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    // The patcher API is provided by Morphe at runtime; it must not be bundled.
    compileOnly("app.morphe:morphe-patcher:2.8.2")
    // dexlib2 types appear in the patcher API (ClassDef/Method) and are provided at runtime.
    compileOnly("com.github.MorpheApp.smali:smali-dexlib2:a68ae1212f")
    // Compile-only for util.PatchListGenerator; the task resolves it from the configuration below.
    compileOnly("com.google.code.gson:gson:2.8.9")
    add(patchListGeneratorClasspath.name, "com.google.code.gson:gson:2.8.9")
    add(patchListGeneratorClasspath.name, "app.morphe:morphe-patcher:2.8.2")
    testImplementation("app.morphe:morphe-patcher:2.8.2")
    // The bundle-dex test parses classes.dex with the same dexlib2 the patcher loads patches through.
    testImplementation("com.github.MorpheApp.smali:smali-dexlib2:a68ae1212f")
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        // Bundle classes must stay at or below Java 17 class file version 61.
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        // morphe-patcher 2.8.2 is published with newer Kotlin metadata than the root Kotlin plugin.
        freeCompilerArgs.add("-Xskip-metadata-version-check")
    }
}

tasks.test {
    useJUnitPlatform()

    // PatchSurfaceTest loads the built bundle, so build it first and hand over its path.
    dependsOn(tasks.named("jar"))
    val patchJar = tasks.named<Jar>("jar").flatMap { it.archiveFile }
    systemProperty("gboard.patches.jar", patchJar.get().asFile.absolutePath)

    // Tests read the decoded smali tree. Pass -Dgboard.smali.dir to test a fixture instead.
    val defaultSmaliDir = rootProject.file("out/apktool-base").absolutePath
    val smaliDir = providers.systemProperty("gboard.smali.dir").orElse(defaultSmaliDir)
    systemProperty("gboard.smali.dir", smaliDir.get())

    testLogging {
        events("passed", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStackTraces = true
        showStandardStreams = true
    }
}

val bundleManifest = mapOf(
    "Name" to "Gboard+ patches",
    "Version" to project.version.toString(),
    "Description" to "Gboard+ features for Gboard.",
    "Author" to "kvmy666",
    "License" to "GPLv3",
    "Patcher-Version" to "2.8.2",
    "Source" to "https://github.com/kvmy666/gboardplus-patches",
)

val patchesFile = tasks.named<Jar>("jar").flatMap { it.archiveFile }

tasks.register<JavaExec>("generatePatchesList") {
    group = "build"
    description = "Generates the repo-root patches-list.json from the built patch bundle."

    dependsOn(tasks.named("jar"))

    classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
    mainClass.set("util.PatchListGeneratorKt")
    workingDir = projectDir
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(patchesFile.get().asFile.absolutePath)
    })
}

// The conventional jar carries the same manifest so classes load from either artifact.
tasks.named<Jar>("jar") {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true

    manifest {
        attributes(bundleManifest)
    }
}

// Dexes the compiled patch classes for the Android bundle. Only the main output classes are program
// inputs: patcher, dexlib2, gson and kotlin-stdlib are runtime-provided (declared compileOnly or the
// Kotlin default) and must never be dexed in. D8 rejects a directory program input, so the compiled
// .class files are enumerated and passed individually.
val patchesDexDir = layout.buildDirectory.dir("dex-patches")
val patchesDexFile = layout.buildDirectory.file("dex-patches/classes.dex")
val javaExecutable = File(System.getProperty("java.home"), "bin/java")

val d8Patches by tasks.registering(Exec::class) {
    group = "build"
    description = "Dexes the patch classes into build/dex-patches/classes.dex for the Android bundle."

    dependsOn(tasks.named("classes"))

    val mainClassesDirs = sourceSets.main.get().output.classesDirs
    val compileClasspath = configurations.getByName("compileClasspath")

    inputs.files(mainClassesDirs)
    inputs.files(compileClasspath)
    inputs.file(androidJar)
    inputs.file(d8Jar)
    outputs.file(patchesDexFile)

    executable = javaExecutable.absolutePath

    doFirst {
        val outputDir = patchesDexDir.get().asFile
        outputDir.deleteRecursively()
        if (!outputDir.mkdirs() && !outputDir.isDirectory) {
            throw GradleException("Could not create D8 output directory: $outputDir")
        }
        val programInputs = mainClassesDirs.files
            .filter { it.isDirectory }
            .flatMap { dir -> dir.walkTopDown().filter { it.isFile && it.extension == "class" }.toList() }
        if (programInputs.isEmpty()) {
            throw GradleException("No compiled patch classes found in $mainClassesDirs")
        }
        val command = mutableListOf(
            "-cp", d8Jar.absolutePath,
            "com.android.tools.r8.D8",
            "--release",
            "--min-api", "26",
            "--lib", androidJar.absolutePath,
        )
        compileClasspath.files.filter { it.exists() }.forEach { command += listOf("--classpath", it.absolutePath) }
        command += listOf("--output", outputDir.absolutePath)
        programInputs.forEach { command += it.absolutePath }
        setArgs(command)
    }

    doLast {
        val dex = patchesDexFile.get().asFile
        if (!dex.isFile || dex.length() == 0L) {
            throw GradleException("D8 produced no classes.dex at $dex")
        }
    }
}

val buildAndroid by tasks.registering(Jar::class) {
    group = "build"
    description = "Builds the Gboard+ patches bundle (.mpp) with the dexed extension."

    archiveBaseName.set("patches")
    archiveExtension.set("mpp")
    destinationDirectory.set(layout.buildDirectory.dir("libs"))

    dependsOn(tasks.named("classes"))
    dependsOn(d8Patches)
    // String path avoids realizing the extension project during configuration.
    dependsOn(":extensions:extension:d8Extension")

    from(sourceSets.main.get().output)

    // Android needs a root classes.dex; the .class entries above stay for desktop URLClassLoader.
    from(patchesDexFile)

    from(project(":extensions:extension").layout.buildDirectory.file("dex/classes.dex")) {
        rename { "extension.mpe" }
        into("extensions")
    }

    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true

    manifest {
        attributes(bundleManifest)
    }
}

// The bundle-dex test loads the real .mpp produced by buildAndroid, so build it first and hand over
// its path. GBOARD_REFERENCE_MPP, when set in the environment, is inherited by the test worker.
tasks.named<Test>("test") {
    dependsOn(buildAndroid)
    val patchesMpp = buildAndroid.flatMap { it.archiveFile }
    systemProperty("gboard.patches.mpp", patchesMpp.get().asFile.absolutePath)
}
