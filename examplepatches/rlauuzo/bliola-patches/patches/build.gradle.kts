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

group = "app.bliola"

patches {
    about {
        name = "Bliola"
        description = "Patches for Discord's new native client"
        source = "git@github.com:rlauuzo/bliola-patches.git"
        author = "rlauuzo"
        contact = "na"
        website = "https://github.com/rlauuzo/bliola-patches"
        license = "AGPL-3.0-or-later"
    }
}

// The patches file bundles its dependencies whole, so only the runtime's list of names ships here.
val phoenixRuntime = configurations.create("phoenixRuntime") { isTransitive = false }

// checkApk runs on a developer's machine only, since Discord APKs stay out of the repository.
val checkApkSourceSet = sourceSets.create("checkApk") {
    compileClasspath += sourceSets.main.get().compileClasspath
    runtimeClasspath += sourceSets.main.get().runtimeClasspath
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    implementation(libs.morphe.patches.library)

    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)

    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }

    testImplementation(kotlin("test-junit"))

    phoenixRuntime(libs.phoenix.runtime)
    "checkApkImplementation"(libs.kotlinx.coroutines)
}

val phoenixNames = tasks.register<Sync>("phoenixNames") {
    from({ phoenixRuntime.map(::zipTree) }) { include("META-INF/phoenix/host-names.txt") }
    into(layout.buildDirectory.dir("generated/phoenix-names"))
}

sourceSets.main { resources.srcDir(phoenixNames) }

animalsniffer {
    // Checking only the compiled sources would miss bundled dependencies,
    // so the whole patches file is checked by checkAndroidApi below.
    sourceSets = emptyList()
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    register<JavaExec>("checkApk") {
        description = "Applies every Discord patch to the newest APKM in local/, or to the APK or APKM -Papk names."
        group = "verification"

        dependsOn(jar)

        val apk = providers.gradleProperty("apk").map { rootProject.file(it) }.orElse(provider {
            rootProject.file("local").listFiles { file -> file.extension == "apkm" }?.maxByOrNull { it.lastModified() }
                ?: throw GradleException("Put a Discord APKM in local/, or pass -Papk=<path>.")
        })
        val workDir = layout.buildDirectory.dir("checkApk")

        classpath = checkApkSourceSet.runtimeClasspath
        mainClass.set("CheckApkKt")
        maxHeapSize = "4g"
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath, apk.get().absolutePath, workDir.get().asFile.absolutePath)
        })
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
        // checkApk needs an APK that CI lacks, so CI only compiles it.
        dependsOn(checkApkSourceSet.classesTaskName)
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
