import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer
import java.util.Properties

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

group = "app.artur9010"

patches {
    about {
        name = "Artur Patches"
        description = "Morphe patches maintained by artur9010"
        source = "https://github.com/artur9010/artur-morphe"
        author = "artur9010"
        contact = "https://github.com/artur9010/artur-morphe/issues"
        website = "https://github.com/artur9010/artur-morphe"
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

// The extension is a plain Java class compiled against android.jar and dexed with D8. The
// template's AGP extension module is not used because its aapt2 binary is a generic Linux
// executable that cannot run on NixOS without nix-ld.
val sdkDir = run {
    val local = rootProject.file("local.properties")
    val fromLocal = if (local.exists()) {
        Properties().apply { local.inputStream().use { stream -> load(stream) } }.getProperty("sdk.dir")
    } else {
        null
    }
    fromLocal ?: System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT")
        ?: error("Set sdk.dir in local.properties or ANDROID_HOME")
}
val androidJar = rootProject.file("$sdkDir/platforms/android-36/android.jar")
val extensionSourceDir = rootProject.layout.projectDirectory.dir("extensions/extension/src/main/java")
val extensionClassesDir = layout.buildDirectory.dir("extension/classes")
val extensionDexDir = layout.buildDirectory.dir("extension/dex")

val compileExtension = tasks.register<JavaCompile>("compileExtension") {
    source(extensionSourceDir)
    classpath = files(androidJar)
    destinationDirectory.set(extensionClassesDir)
    sourceCompatibility = JavaVersion.VERSION_17.toString()
    targetCompatibility = JavaVersion.VERSION_17.toString()
    options.encoding = "UTF-8"
}

val dexExtension = tasks.register("dexExtension") {
    dependsOn(compileExtension)

    inputs.dir(extensionClassesDir)
    outputs.dir(extensionDexDir)

    doLast {
        val outputDir = extensionDexDir.get().asFile
        outputDir.deleteRecursively()
        outputDir.mkdirs()

        val classFiles = extensionClassesDir.get().asFile
            .walkTopDown()
            .filter { it.isFile && it.extension == "class" }
            .map { it.toPath() }
            .toList()
        check(classFiles.isNotEmpty()) { "No extension classes were compiled" }

        D8.run(
            D8Command.builder()
                .addProgramFiles(classFiles)
                .addClasspathFiles(androidJar.toPath())
                .setMinApiLevel(23)
                .setMode(CompilationMode.RELEASE)
                .setOutput(outputDir.toPath(), OutputMode.DexIndexed)
                .build()
        )

        val dex = outputDir.resolve("classes.dex")
        val targetDir = outputDir.resolve("extensions")
        targetDir.mkdirs()
        check(dex.renameTo(targetDir.resolve("extension.mpe"))) {
            "Could not move the extension dex to extensions/extension.mpe"
        }
    }
}

sourceSets["main"].resources.srcDir(extensionDexDir)
tasks.named("processResources") {
    dependsOn(dexExtension)
}
// sourcesJar also packages the resources source set, so it consumes the generated extension dex.
tasks.named("sourcesJar") {
    dependsOn(dexExtension)
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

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
