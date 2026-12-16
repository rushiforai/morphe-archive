group = "dev.syrup.tekelsilen"

// Gradle orders smali's commit hashes as versions, so an older transitive revision can win.
val smaliRevision = libs.versions.smali.get()
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "com.github.MorpheApp.smali") useVersion(smaliRevision)
    }
}

patches {
    about {
        name = "Tekel Silen"
        description = "Removes ads and popups from apps and makes them nicer to use"
        source = "https://github.com/syrupderg/TekelSilen"
        author = "syrup"
        contact = "syrupderg@proton.me"
        website = "syrupderg.dev"
        license = "GNU General Public License v3.0"
    }
}

dependencies {
    testImplementation("app.morphe:morphe-patcher:${libs.versions.morphe.patcher.get()}")
    testImplementation("com.google.code.gson:gson:2.15.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:${libs.versions.coroutines.get()}")
}

// ./gradlew patchApk -Pbundle=<folder with base.apk and its splits>
tasks.register<JavaExec>("patchApk") {
    description = "Applies the patches to an extracted APK bundle and signs the result for adb."
    group = "verification"

    val patchesFile = tasks.named<AbstractArchiveTask>("jar").flatMap { it.archiveFile }
    dependsOn("jar")

    classpath = sourceSets["test"].runtimeClasspath
    mainClass = "PatchApkKt"
    maxHeapSize = "4g"
    argumentProviders.add(
        CommandLineArgumentProvider {
            listOf(
                patchesFile.get().asFile.path,
                rootDir.resolve(providers.gradleProperty("bundle").get()).path,
                rootDir.resolve("build/patched").path,
                rootDir.resolve("debug.keystore").path,
            )
        },
    )
}

// ./gradlew generatePatchesList
tasks.register<JavaExec>("generatePatchesList") {
    description = "Writes patches-list.json, which other sites and tools use to list the patches."
    group = "publishing"

    val patchesFile = tasks.named<AbstractArchiveTask>("jar").flatMap { it.archiveFile }
    dependsOn("buildAndroid")

    classpath = sourceSets["test"].runtimeClasspath
    mainClass = "PatchListGeneratorKt"
    argumentProviders.add(CommandLineArgumentProvider { listOf(patchesFile.get().asFile.path) })
}

// Java code that the patches add to the app. The stubs stand in for the app's own classes.
val androidSdk = providers.environmentVariable("ANDROID_HOME").getOrElse("${System.getProperty("user.home")}/Android/Sdk")
val extensionDir = rootDir.resolve("extension")

val compileExtension = tasks.register<JavaCompile>("compileExtension") {
    source(extensionDir.resolve("src"), extensionDir.resolve("stubs"))
    classpath = files("$androidSdk/platforms/android-36/android.jar") + configurations["compileClasspath"]
    destinationDirectory = layout.buildDirectory.dir("extension/classes")
    options.release = 17
}

val dexExtension = tasks.register<JavaExec>("dexExtension") {
    val classes = compileExtension.flatMap { it.destinationDirectory }
    val output = layout.buildDirectory.dir("extension/dex")
    inputs.dir(classes)
    outputs.dir(output)
    classpath = files("$androidSdk/build-tools/36.0.0/lib/d8.jar")
    mainClass = "com.android.tools.r8.D8"
    argumentProviders.add(
        CommandLineArgumentProvider {
            val own = classes.get().asFile.resolve("dev/syrup/tekelsilen/extension").listFiles()!!.map { it.path }.sorted()
            listOf("--release", "--min-api", "26", "--lib", "$androidSdk/platforms/android-36/android.jar") +
                listOf("--classpath", classes.get().asFile.path, "--output", output.get().asFile.path) + own
        },
    )
}

tasks.named<ProcessResources>("processResources") {
    from(dexExtension) {
        include("classes.dex")
        rename { "vodafone.mpe" }
        into("extensions")
    }
}
