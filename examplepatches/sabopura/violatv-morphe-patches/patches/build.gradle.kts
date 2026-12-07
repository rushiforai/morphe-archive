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

group = "io.github.sabopura.violatv"

patches {
    about {
        name = "ViolaTV"
        description = "Ad-free, tracker-free Twitch that keeps channel points, Drops and watch time"
        source = "git@github.com:sabopura/violatv-morphe-patches.git"
        author = "sabopura"
        contact = "https://github.com/sabopura/violatv-morphe-patches/issues"
        website = "https://github.com/sabopura/violatv-morphe-patches"
        license = "GPLv3"
    }
}

// Goal T2: two builds of one commit give byte-identical patches files. The Morphe plugin stamps the
// manifest with the build's clock; use the commit's time instead, the only input that should change it.
val commitMillis = providers.exec { commandLine("git", "log", "-1", "--format=%ct") }
    .standardOutput.asText.map { (it.trim().toLong() * 1000).toString() }

tasks.named<Jar>("jar") {
    doFirst { manifest.attributes["Timestamp"] = commitMillis.get() }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    // The registry is bundled into the patches file: the patches read each feature's group and texts.
    implementation(project(":registry"))
    compileOnly(libs.gson)
    testImplementation(kotlin("test-junit"))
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
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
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
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}

// Developer tools that run on the PC and never reach the patches file.
val tools: SourceSet = sourceSets.create("tools") {
    compileClasspath += sourceSets.main.get().output + configurations.testCompileClasspath.get()
    runtimeClasspath += sourceSets.main.get().output + configurations.testRuntimeClasspath.get()
}

dependencies {
    // The patcher's own coroutines version (its pom scopes it to runtime, so tools must name it to compile).
    "toolsImplementation"("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.10.2")
}

// gates/fpscan: ./gradlew :patches:fpscan -Papks="a.apkm b.apkm"
tasks.register<JavaExec>("fpscan") {
    description = "Counts the methods each target matches in each given Twitch version (goal R6)."
    group = "verification"
    classpath = tools.runtimeClasspath
    mainClass.set("io.github.sabopura.violatv.tools.FpScanKt")
    val apks = providers.gradleProperty("apks").map { it.split(' ').filter(String::isNotBlank) }
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(layout.buildDirectory.dir("fpscan").get().asFile.path) + apks.getOrElse(emptyList())
    })
}

// Gate S2: the Twitch versions ViolaTV declares and what each leaves out, for gates/versions.py.
tasks.register<JavaExec>("twitchVersions") {
    description = "Writes the declared Twitch versions and the features each leaves out (gate S2)."
    group = "verification"
    classpath = tools.runtimeClasspath
    mainClass.set("io.github.sabopura.violatv.tools.TwitchVersionsKt")
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(layout.buildDirectory.file("twitch-versions.json").get().asFile.path)
    })
}

sourceSets.test {
    compileClasspath += tools.output
    runtimeClasspath += tools.output
}

// LayerTest and BridgeTest write the dex files gate G2 verifies on a device (gates/run.py). As outputs of the test
// task, the build cache restores them with the test results; otherwise a cached test run leaves them out.
tasks.named<Test>("test") {
    outputs.dir(layout.buildDirectory.dir("layer-check"))
}

// Gate G4: ./gradlew :patches:entryContract -Papk=patched.apk
tasks.register<JavaExec>("entryContract") {
    description = "Fails when a ViolaTV method that Twitch calls does not catch everything (goal R5)."
    group = "verification"
    classpath = tools.runtimeClasspath
    mainClass.set("io.github.sabopura.violatv.tools.EntryContractKt")
    argumentProviders.add(CommandLineArgumentProvider {
        listOf(providers.gradleProperty("apk").get()) + listOfNotNull(providers.gradleProperty("entries").orNull)
    })
}
