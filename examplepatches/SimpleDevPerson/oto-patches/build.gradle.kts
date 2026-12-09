import java.net.URI
import java.security.MessageDigest

plugins { base }

version = "1.1.4"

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
    additionalClasspath: Provider<Directory>? = null) =
    tasks.register<JavaExec>(name) {
        dependsOn(dependency)
        val classes = input.map { it.asFileTree.matching { include("**/*.class") } }
        val output = layout.buildDirectory.dir("dex/$name")
        inputs.files(classes, r8Jar, library)
        if (name == "dexPatches") inputs.file(desktopJar)
        additionalClasspath?.let { inputs.dir(it) }
        outputs.dir(output)
        classpath = files(r8Jar)
        mainClass = "com.android.tools.r8.D8"
        doFirst {
            output.get().asFile.mkdirs()
            args("--release", "--min-api", "28", "--lib", library.get().path, "--output", output.get().asFile.path)
            if (name == "dexPatches") args("--classpath", desktopJar.get().path)
            additionalClasspath?.let { args("--classpath", it.get().asFile.path) }
            args(classes.get().files.sorted().map { it.path })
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
    manifest.attributes(mapOf(
        "Name" to "Oto Music Patches", "Version" to project.version,
        "Description" to "Coda prioritaria, Scrobbling Last.fm, Brani mancanti negli album, Copertine per Collegamento al telefono, Barra di navigazione fluttuante, Personalizzazione tema Glow e Gesti per la coda", "License" to "GPL-3.0",
        "Patcher-Version" to patcherVersion,
    ))
}

val extensionNames = listOf("queue", "lastfm", "album", "artwork", "navigation", "glow", "swipe")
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
    val compile = tasks.register<JavaCompile>("compile${extension.replaceFirstChar { it.uppercase() }}") {
        source = fileTree("extensions/$extension/src/main/java") { include("**/*.java") }
        classpath = files(androidJar)
        sourceCompatibility = "11"
        targetCompatibility = "11"
        options.release = 11
        options.encoding = "UTF-8"
        destinationDirectory = classes
        if (extension == "album") classpath += files(compileAlbumStubs.flatMap { it.destinationDirectory })
    }
    val stubs = if (extension == "album") compileAlbumStubs.flatMap { it.destinationDirectory } else null
    val dex = registerDex("dex_$extension", classes, compile, androidJar, stubs)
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
