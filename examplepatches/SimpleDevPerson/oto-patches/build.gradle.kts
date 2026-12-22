import java.net.URI
import java.security.MessageDigest

plugins { base }

version = "1.2.12"

val desktopVersion = "2.6.3"
val patcherVersion = "2.8.2"
val desktopSha256 = "21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628"
val desktopJar = providers.gradleProperty("morpheDesktop").map { file(it) }
    .orElse(layout.buildDirectory.file("tools/morphe-desktop-$desktopVersion.jar").map { it.asFile })
val sdk = providers.gradleProperty("androidSdk").orElse(providers.environmentVariable("ANDROID_SDK_ROOT"))
    .orElse(providers.environmentVariable("ANDROID_HOME"))
val androidJar = sdk.map { file("$it/platforms/android-36/android.jar") }
val r8Jar = sdk.map { file("$it/build-tools/36.0.0/lib/d8.jar") }
val gradleLib = requireNotNull(gradle.gradleHomeDir).resolve("lib")
val compiler = fileTree(gradleLib) { include("*.jar") }

val morpheTools = tasks.register("morpheTools") {
    inputs.property("sha256", desktopSha256)
    outputs.file(desktopJar)
    doLast {
        val jar = desktopJar.get()
        if (!jar.isFile && !providers.gradleProperty("morpheDesktop").isPresent) {
            jar.parentFile.mkdirs()
            val download = temporaryDir.resolve("desktop.jar")
            val url = "https://github.com/MorpheApp/morphe-desktop/releases/download/v$desktopVersion/morphe-desktop-$desktopVersion-all.jar"
            URI(url).toURL().openStream().use { input -> download.outputStream().use { input.copyTo(it) } }
            download.copyTo(jar, overwrite = true)
        }
        check(jar.isFile) { "Missing Morphe Desktop JAR: $jar" }
        val hash = MessageDigest.getInstance("SHA-256").digest(jar.readBytes()).joinToString("") { "%02x".format(it) }
        check(hash == desktopSha256) { "Unexpected SHA-256 for $jar ($hash)" }
    }
}

val patchSources = fileTree("patches/src/main/kotlin") { include("**/*.kt") }
val patchClasses = layout.buildDirectory.dir("classes/patches")
val compilePatches = tasks.register<JavaExec>("compilePatches") {
    dependsOn(morpheTools)
    inputs.files(patchSources, desktopJar)
    outputs.dir(patchClasses)
    classpath = compiler
    mainClass = "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler"
    doFirst {
        // The standalone compiler does not remove classes from deleted Kotlin sources.
        patchClasses.get().asFile.deleteRecursively()
        args("-no-stdlib", "-no-reflect", "-jvm-target", "17", "-Xmetadata-version=2.2.0", "-classpath", desktopJar.get().path,
            "-d", patchClasses.get().asFile.path)
        args(patchSources.files.sorted().map { it.path })
    }
}

fun registerDex(name: String, input: Provider<Directory>, dependency: TaskProvider<out Task>, library: Provider<File>,
    additionalClasspath: FileCollection = files(), dependencies: FileCollection = files()) =
    tasks.register<JavaExec>(name) {
        dependsOn(dependency)
        val classes = input.map { it.asFileTree.matching { include("**/*.class") } }
        val output = layout.buildDirectory.dir("dex/$name")
        inputs.files(classes, r8Jar, library, additionalClasspath, dependencies)
        if (name == "dexPatches") inputs.file(desktopJar)
        outputs.dir(output)
        classpath = files(r8Jar)
        mainClass = "com.android.tools.r8.D8"
        doFirst {
            output.get().asFile.mkdirs()
            args("--release", "--min-api", "28", "--lib", library.get().path, "--output", output.get().asFile.path)
            if (name == "dexPatches") args("--classpath", desktopJar.get().path)
            additionalClasspath.files.forEach { args("--classpath", it.path) }
            args(classes.get().files.sorted().map { it.path })
            args(dependencies.files.sorted().map { it.path })
        }
    }

val dexPatches = registerDex("dexPatches", patchClasses, compilePatches, androidJar)
val bundle = tasks.register<Jar>("bundle") {
    dependsOn(compilePatches, dexPatches)
    archiveBaseName = "oto-patches"
    archiveExtension = "mpp"
    destinationDirectory = layout.buildDirectory.dir("libs")
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    from(patchClasses, dexPatches)
    from("LICENSE", "NOTICE")
    from("licenses/online") { into("licenses/online") }
    manifest.attributes(mapOf(
        "Name" to "Oto Music Patches", "Version" to project.version,
        "Description" to "Coda prioritaria, Scrobbling Last.fm, Brani mancanti negli album, Copertine per Collegamento al telefono, Barra di navigazione fluttuante, Personalizzazione tema Glow, Gesti per la coda, Fonti dei brani e Canvas, Ricerca e streaming online, Fonti dei testi, Notifica di riproduzione in pausa, Icona app personalizzata, Tag ReplayGain, Test ABX e compressione", "License" to "GPL-3.0",
        "Patcher-Version" to patcherVersion,
    ))
}

val onlineArtifacts = mapOf(
    "https://jitpack.io/com/github/TeamNewPipe/NewPipeExtractor/v0.26.5/NewPipeExtractor-v0.26.5.jar" to "923bf0a60938d570ad176ed7b08fa9fec7d0772d7a386ca89a2dd3b9212979c7",
    "https://jitpack.io/com/github/TeamNewPipe/nanojson/e9d656ddb49a412a5a0a5d5ef20ca7ef09549996/nanojson-e9d656ddb49a412a5a0a5d5ef20ca7ef09549996.jar" to "d495881a322b3c72e5d43284afd7d7021520028ca8b7c6ba861e3fd8d90614d5",
    "https://repo.maven.apache.org/maven2/org/jsoup/jsoup/1.22.2/jsoup-1.22.2.jar" to "596785996d3c6df16f544c232d10a9a1d88783b2a4740cf5251cb616f2be704d",
    "https://repo.maven.apache.org/maven2/com/google/re2j/re2j/1.8/re2j-1.8.jar" to "7b52c72156dd7f98b3237a5b35c1d34fba381b21048c89208913ad80a45dfbd7",
    "https://repo.maven.apache.org/maven2/com/google/protobuf/protobuf-javalite/4.35.1/protobuf-javalite-4.35.1.jar" to "45d3769189888e491ab7d58125f2014c2a86fb8104c7aa3878c723943fce7a14",
    "https://repo.maven.apache.org/maven2/org/mozilla/rhino/1.7.15/rhino-1.7.15.jar" to "2427fdcbc149ca0a25ccfbb7c71b01f39ad42708773a47816cd2342861766b63",
)
val onlineDirectory = layout.buildDirectory.dir("tools/online")
val onlineLibraries = files(onlineDirectory.map { dir -> onlineArtifacts.keys.map { dir.file(it.substringAfterLast('/')) } })
val onlineTools = tasks.register("onlineTools") {
    inputs.property("artifacts", onlineArtifacts)
    outputs.files(onlineLibraries)
    doLast {
        val directory = onlineDirectory.get().asFile
        directory.mkdirs()
        for ((url, expected) in onlineArtifacts) {
            val artifact = directory.resolve(url.substringAfterLast('/'))
            if (!artifact.isFile) {
                check(!gradle.startParameter.isOffline) { "Missing online dependency ${artifact.name}. Run onlineTools with network access." }
                val temporary = temporaryDir.resolve(artifact.name)
                URI(url).toURL().openStream().use { input -> temporary.outputStream().use { input.copyTo(it) } }
                temporary.copyTo(artifact, overwrite = true)
            }
            val actual = MessageDigest.getInstance("SHA-256").digest(artifact.readBytes())
                .joinToString("") { "%02x".format(it) }
            check(actual == expected) { "Unexpected SHA-256 for ${artifact.name}: $actual" }
        }
    }
}
val upstreamExtractor = onlineDirectory.map { it.file("NewPipeExtractor-v0.26.5.jar") }
val androidExtractor = tasks.register<Jar>("androidExtractor") {
    dependsOn(onlineTools)
    archiveFileName = "newpipe-extractor-android.jar"
    destinationDirectory = layout.buildDirectory.dir("prepared")
    from(upstreamExtractor.map { zipTree(it) }) {
        exclude("org/schabi/newpipe/extractor/utils/JavaScript.class")
    }
}

val extensionNames = listOf("catalog", "settings", "queue", "lastfm", "album", "artwork", "navigation", "glow", "swipe", "sources", "online", "lyrics", "playback", "audiotools")
val catalogUsers = setOf("album", "sources", "online", "lyrics", "queue")
val settingsUsers = setOf("sources", "lastfm", "audiotools")
val catalogClasses = layout.buildDirectory.dir("classes/catalog")
val settingsClasses = layout.buildDirectory.dir("classes/settings")
val compileAlbumStubs = tasks.register<JavaCompile>("compileAlbumStubs") {
    source = fileTree("extensions/album/src/stubs/java") { include("**/*.java") }
    classpath = files(androidJar)
    sourceCompatibility = "11"
    targetCompatibility = "11"
    options.release = 11
    destinationDirectory = layout.buildDirectory.dir("classes/album-stubs")
}
for (extension in extensionNames) {
    val classes = layout.buildDirectory.dir("classes/$extension")
    val extensionClasspath = files(
        listOfNotNull(
            compileAlbumStubs.flatMap { it.destinationDirectory }.takeIf { extension == "album" },
            catalogClasses.takeIf { extension in catalogUsers },
            settingsClasses.takeIf { extension in settingsUsers },
        )
    )
    val compile = tasks.register<JavaCompile>("compile${extension.replaceFirstChar { it.uppercase() }}") {
        source = fileTree("extensions/$extension/src/main/java") { include("**/*.java") }
        classpath = files(androidJar) + extensionClasspath
        sourceCompatibility = "11"
        targetCompatibility = "11"
        options.release = 11
        options.encoding = "UTF-8"
        destinationDirectory = classes
        if (extension in catalogUsers) dependsOn("compileCatalog")
        if (extension in settingsUsers) dependsOn("compileSettings")
        if (extension == "online") {
            dependsOn(onlineTools)
            classpath += onlineLibraries
        }
    }
    val dexLibraries = if (extension == "online") {
        onlineLibraries.minus(files(upstreamExtractor)) + files(androidExtractor.flatMap { it.archiveFile })
    } else files()
    val dex = registerDex("dex_$extension", classes, compile, androidJar, extensionClasspath, dexLibraries)
    if (extension == "online") dex.configure { dependsOn(androidExtractor) }
    bundle.configure {
        dependsOn(dex)
        from(dex) {
            include("classes.dex")
            into("extensions")
            rename { "$extension.mpe" }
        }
    }
}

val compileTests = tasks.register<JavaCompile>("compileTests") {
    source = fileTree("tests/src") { include("**/*.java") }
    classpath = files(extensionNames.map { layout.buildDirectory.dir("classes/$it") })
    dependsOn(extensionNames.map { "compile${it.replaceFirstChar { c -> c.uppercase() }}" })
    sourceCompatibility = "11"
    targetCompatibility = "11"
    options.release = 11
    options.encoding = "UTF-8"
    destinationDirectory = layout.buildDirectory.dir("classes/tests")
}

val test = tasks.register<JavaExec>("test") {
    dependsOn(compileTests)
    classpath = files(compileTests.flatMap { it.destinationDirectory }) + compileTests.get().classpath
    mainClass = "oto.tests.PatchTests"
}

tasks.check { dependsOn(test) }
tasks.assemble { dependsOn(bundle) }
