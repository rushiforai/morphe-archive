import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import java.io.File
import java.util.jar.JarFile
import org.gradle.api.GradleException
import org.gradle.jvm.tasks.Jar
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

val candidate = providers.gradleProperty("neoFilmCandidate").orNull == "true"
val bundleVariant = if (candidate) "candidate" else "stable"
val expectedBundleName =
    if (candidate) "Craft — Creative Patches (NeoFilm Testing)" else "Craft — Creative Patches"

if (candidate) {
    layout.buildDirectory.set(layout.projectDirectory.dir("build-candidate"))
    base.archivesName.set("patches-candidate")
}

val spotifyPatchesDir = rootProject.layout.projectDirectory.dir("spotify/patches/src/main")

kotlin.sourceSets.named("main") {
    kotlin.srcDir(if (candidate) "src/candidate/kotlin" else "src/supported/kotlin")
    kotlin.srcDir(spotifyPatchesDir.dir("kotlin"))
}

group = "dev.filmcraft.patches"

patches {
    about {
        name = expectedBundleName
        description = "Craft — Creative Android patches for NeoFilm (FilmCraft) and Spotify (SongCraft, powered by Mornye). New NeoFilm patch update coming soon! Not affiliated with ZERO dev, Spotify, or Morphe."
        source = "https://github.com/Idoatelunch/Craft"
        author = "Independent Contributor"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")
val nativeBridgeAssembler = configurations.create("nativeBridgeAssembler")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    nativeBridgeAssembler("com.github.MorpheApp.smali:smali:${libs.versions.smali.get()}")

    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

val bridgeDexOutput = layout.buildDirectory.dir("generated/mornye-bridge")
val spotifySmaliDir = spotifyPatchesDir.dir("smali")
val assembleMornyeBridge = tasks.register<JavaExec>("assembleMornyeBridge") {
    classpath = nativeBridgeAssembler
    mainClass.set("com.android.tools.smali.smali.Main")
    inputs.dir(spotifySmaliDir)
    outputs.dir(bridgeDexOutput)
    doFirst {
        bridgeDexOutput.get().dir("extensions").asFile.mkdirs()
    }
    args(
        "assemble",
        spotifySmaliDir.asFile.absolutePath,
        "--api",
        "24",
        "--output",
        bridgeDexOutput.get().file("extensions/mornye_bridge.dex").asFile.absolutePath,
    )
}

sourceSets.main {
    resources.srcDir(assembleMornyeBridge)
    resources.srcDir(spotifyPatchesDir.dir("resources"))
}

animalsniffer {
    // Checking only the compiled sources would miss bundled dependencies,
    // so the whole patches file is checked by checkAndroidApi below.
    sourceSets = emptyList()
}

afterEvaluate {
    // Keep sources and javadoc archives out of installable .mpp globbing and bundle directories.
    tasks.withType<Jar>().matching { it.name == "sourcesJar" || it.name == "javadocJar" }.configureEach {
        archiveExtension.set("jar")
    }
}

tasks {
    val libsDir = layout.buildDirectory.dir("libs")
    val deliveryDirProvider = rootProject.layout.projectDirectory.dir("delivery/${project.version}")
    val preservedBundleProvider = deliveryDirProvider.file("craft-${project.version}-$bundleVariant.mpp")
    val catalogOutputFile =
        if (candidate) layout.buildDirectory.file("patches-list-candidate.json").get().asFile
        else rootProject.file("patches-list.json")
    val preservedCatalogFile = File(deliveryDirProvider.asFile, "patches-list-$bundleVariant.json")

    val preserveInstallableBundle = register("preserveInstallableBundle") {
        description = "Verifies and preserves the compiled installable .mpp bundle without overwriting the other configuration."
        group = "distribution"

        dependsOn("jar")
        mustRunAfter("checkAndroidApi")
        outputs.upToDateWhen { false }
        outputs.file(preservedBundleProvider)

        doLast {
            val libs = libsDir.get().asFile
            val mppFiles = libs.listFiles { file ->
                file.isFile &&
                    !file.name.contains("sources") &&
                    !file.name.contains("javadoc") &&
                    file.name.endsWith(".mpp")
            }?.toList().orEmpty()
            if (mppFiles.size != 1) {
                throw GradleException("Expected exactly 1 installable .mpp in ${libs.path}, found ${mppFiles.map { it.name }}")
            }
            val bundleFile = mppFiles.single()
            JarFile(bundleFile).use { jarFile ->
                val actualName = jarFile.manifest?.mainAttributes?.getValue("Name")
                if (actualName != expectedBundleName) {
                    throw GradleException("Manifest Name '$actualName' did not match expected '$expectedBundleName' in ${bundleFile.name}")
                }
                if (jarFile.getEntry("classes.dex") == null) {
                    throw GradleException("${bundleFile.name} is missing classes.dex; run buildAndroid rather than raw jar.")
                }
                if (jarFile.getEntry("extensions/neofilm.mpe") == null) {
                    throw GradleException("${bundleFile.name} is missing extensions/neofilm.mpe.")
                }
                if (jarFile.getEntry("extensions/spotify.mpe") == null) {
                    throw GradleException("${bundleFile.name} is missing extensions/spotify.mpe.")
                }
                if (jarFile.getEntry("extensions/mornye_bridge.dex") == null) {
                    throw GradleException("${bundleFile.name} is missing extensions/mornye_bridge.dex.")
                }
                if (jarFile.getEntry("native/arm64-v8a/libfilmcraft_mornye.so") == null) {
                    throw GradleException(
                        "${bundleFile.name} is missing native/arm64-v8a/libfilmcraft_mornye.so. Run spotify/scripts/build-native.sh first."
                    )
                }
                val invalidEntry = jarFile.entries().asSequence().firstOrNull { entry ->
                    entry.name.endsWith(".java") || entry.name.endsWith(".kt") || entry.name.endsWith("package-summary.html")
                }
                if (invalidEntry != null) {
                    throw GradleException("${bundleFile.name} unexpectedly contains source/javadoc entry ${invalidEntry.name}")
                }
            }
            val out = preservedBundleProvider.asFile
            out.parentFile.mkdirs()
            bundleFile.copyTo(out, overwrite = true)
            logger.lifecycle("Preserved $bundleVariant installable bundle at ${out.absolutePath}")
        }
    }

    register<JavaExec>("generatePatchesList") {
        description = "Generate patch catalog from the verified Android .mpp bundle"

        dependsOn("buildAndroid")
        mustRunAfter(preserveInstallableBundle)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        args(libsDir.get().asFile.absolutePath, catalogOutputFile.absolutePath)

        doLast {
            preservedCatalogFile.parentFile.mkdirs()
            catalogOutputFile.copyTo(preservedCatalogFile, overwrite = true)
        }
    }

    // Runs D8 on every class in the patches file (the patches and all bundled dependencies)
    // but outputs class files instead of dex, so the check sees the code as it runs on Android,
    // after D8 has replaced methods it backports such as List.of() and Optional.isEmpty().
    val desugarPatchesClasses = register("desugarPatchesClasses") {
        val patchesFile = jar.flatMap { it.archiveFile }
        val classpath = sourceSets["main"].compileClasspath
        val output = layout.buildDirectory.file("animalsniffer/patches-desugared.jar")

        inputs.file(patchesFile)
        inputs.files(classpath)
        outputs.file(output)

        doLast {
            val patchesPath = patchesFile.get().asFile.toPath()
            val outputPath = output.get().asFile.toPath()

            D8.run(
                D8Command.builder()
                    .addProgramResourceProvider(ArchiveResourceProvider.fromArchive(patchesPath, true))
                    .addClasspathFiles(classpath.files.filter { it.exists() }.map { it.toPath() })
                    .setMode(CompilationMode.DEBUG)
                    .setMinApiLevel(26)
                    .setOutput(outputPath, OutputMode.ClassFile)
                    .build()
            )
        }
    }

    val extractPatchesClasses = register<Sync>("extractPatchesClasses") {
        from(desugarPatchesClasses.map { zipTree(it.outputs.files.singleFile) }) {
            include("**/*.class")
        }
        into(layout.buildDirectory.dir("animalsniffer/patches-classes"))
    }

    val checkAndroidApi = register<AnimalSniffer>("checkAndroidApi") {
        description = "Checks that the patches file only uses APIs available on Android."
        group = "verification"

        source(extractPatchesClasses)
        classpath = sourceSets["main"].compileClasspath
        animalsnifferSignatures = configurations["signature"]
        animalsnifferClasspath = configurations["animalsniffer"]
        // Only used to show source lines in the report.
        sourcesDirs = sourceSets["main"].allSource.sourceDirectories
        reports.text.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.text")
        reports.csv.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.csv")
    }

    check {
        dependsOn(checkAndroidApi)
    }

    // buildAndroid does not depend on check.
    named("buildAndroid") {
        dependsOn(checkAndroidApi)
        finalizedBy(preserveInstallableBundle)
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
