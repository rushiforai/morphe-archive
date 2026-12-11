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

group = "app.nopro200"

patches {
    about {
        name = "NoPro200's Patches"
        description = "Patches for apps I like"
        source = "https://github.com/NoPro200/Morphe-Patches"
        author = "NoPro200"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)

    // Provides the shared settings/preference framework (preference screens, resource helpers).
    implementation(libs.morphe.patches.library)

    patchListGeneratorClasspath(libs.gson)

    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

animalsniffer {
    // Checking only the compiled sources would miss bundled dependencies,
    // so the whole patches file is checked by checkAndroidApi below.
    sourceSets = emptyList()
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    // The translated strings of addresources, converted to JSON at build time, so patching
    // only has to copy them. Each locale and app gets a file of its own; the settings
    // framework reads them at runtime.
    val addResourcesJson = register<JavaExec>("addResourcesJson") {
        description = "Converts the translated addresources strings to JSON"

        val source = layout.projectDirectory.dir("src/main/resources/addresources")
        val output = layout.buildDirectory.dir("generated/addresources-json")
        inputs.dir(source)
        outputs.dir(output)

        classpath = files(sourceSets["main"].output.classesDirs, configurations["runtimeClasspath"])
        mainClass.set("app.morphe.patches.all.misc.resources.TranslationsJson")
        args(source.asFile.path, output.get().asFile.path)
    }

    processResources {
        dependsOn(addResourcesJson)
        from(addResourcesJson.map { it.outputs })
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
        // The runtime classpath is needed because the bundled Morphe patches library
        // references its own dependencies (guava, kotlinx-coroutines, ...) which are
        // not Android APIs and would otherwise be reported as missing.
        classpath = sourceSets["main"].compileClasspath + configurations["runtimeClasspath"]
        animalsnifferSignatures = configurations["signature"]
        animalsnifferClasspath = configurations["animalsniffer"]
        // The bundled patches library and its transitive dependencies (e.g. the Morphe
        // patcher) contain desktop-only helper classes that use JDK APIs which do not
        // exist on Android: sun.misc.Unsafe is never part of android.jar at all, and
        // FileInputStream.readNBytes(int) is JDK 9+ (Android only has it since API 33).
        // The check matches the owner class of the missing reference, so ignoring the two
        // owners is as narrow as it gets.
        ignoreClasses = listOf("sun.misc.Unsafe", "java.io.FileInputStream")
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
