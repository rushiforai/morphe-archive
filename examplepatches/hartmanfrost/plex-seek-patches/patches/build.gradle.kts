import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

group = "app.plexseek"

patches {
    about {
        name = "Plex Seek Patches"
        description = "Faster seeking for Plex on Android TV"
        source = "git@github.com:hartmanfrost/plex-seek-patches.git"
        author = "hartmanfrost"
        contact = "https://github.com/hartmanfrost/plex-seek-patches/issues"
        website = "https://github.com/hartmanfrost/plex-seek-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)

    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

animalsniffer {
    // Checking only the compiled sources would miss bundled dependencies,
    // so the whole patches file is checked by checkAndroidApi below.
    sourceSets = emptyList()
}

// The extension is plain Java that only uses java.*, so it is compiled with javac and turned
// into dex with D8 here, without the Android SDK. Morphe loads `.mpe` files as dex.
val extensionClasses = layout.buildDirectory.dir("extension/classes")
val extensionResources = layout.buildDirectory.dir("extension/resources")

val compileExtension = tasks.register<JavaCompile>("compileExtension") {
    source = fileTree(rootProject.projectDir.resolve("extension/src")) { include("**/*.java") }
    classpath = files()
    destinationDirectory.set(extensionClasses)
    options.release.set(8)
}

val dexExtension = tasks.register("dexExtension") {
    dependsOn(compileExtension)
    inputs.dir(extensionClasses)
    outputs.dir(extensionResources)

    doLast {
        val outputDir = extensionResources.get().asFile.resolve("extensions")
        outputDir.deleteRecursively()
        outputDir.mkdirs()
        val dexDir = temporaryDir.also { it.deleteRecursively(); it.mkdirs() }

        D8.run(
            D8Command.builder()
                .addProgramFiles(
                    extensionClasses.get().asFile.walkTopDown()
                        .filter { it.extension == "class" }.map { it.toPath() }.toList()
                )
                // Keep the opt*() placeholders as separate methods for the patch to replace.
                .setMode(CompilationMode.DEBUG)
                .setMinApiLevel(24)
                .setOutput(dexDir.toPath(), OutputMode.DexIndexed)
                .build()
        )
        dexDir.resolve("classes.dex").copyTo(outputDir.resolve("plexseek.mpe"), overwrite = true)
    }
}

sourceSets["main"].resources.srcDir(extensionResources)

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    named("processResources") {
        dependsOn(dexExtension)
    }
    named("sourcesJar") {
        dependsOn(dexExtension)
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath)
        })
    }

    // Runs D8 on every class in the patches file (the patches and all bundled dependencies)
    // but outputs class files instead of dex, so the check sees the code as it runs on Android,
    // after D8 has replaced methods it backports such as List.of() and Optional.isEmpty().
    val desugarPatchesClasses = register("desugarPatchesClasses") {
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
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
