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

group = "io.github.fantalab"

patches {
    about {
        name = "FantaLab Morphe patches"
        description = "Client-side premium unlock, analytics opt-out, CodePush disable, promotional popup blocking, home cleanup and install-alongside rename for FantaLab Manager."
        source = "git@github.com:MarioZuccon/fantalab-morphe-patches.git"
        author = "MarioZuccon"
        contact = "na"
        website = "https://github.com/MarioZuccon/fantalab-morphe-patches"
        license = "GNU General Public License v3.0"
    }
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(kotlin("reflect"))
    testImplementation(libs.gson)
    testImplementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.arsclib)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

// Resolve local composite build projects (smali, patcher) to jars for compilation, same as the
// runtime classpath. Otherwise both the classes directory and the jar are passed to D8 and it
// fails with "Classpath type already present".
configurations.compileClasspath {
    attributes {
        attribute(
            LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE,
            objects.named(LibraryElements.JAR),
        )
    }
}

tasks.test {
    useJUnitPlatform()
}

animalsniffer {
    // The whole patches file is checked by checkAndroidApi below, after D8 desugaring.
    sourceSets = emptyList()
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    // Generates patches-list.json, patches-bundle.json and PATCHES.md from the built bundle,
    // loaded through the patcher's own loader.
    register<JavaExec>("generatePatchesList") {
        description = "Generate the source metadata files from the built patch bundle"
        group = "verification"

        dependsOn("buildAndroid", testClasses)

        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("io.github.fantalab.patches.GeneratePatchesListKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(
                "--bundle", patchesFile.get().asFile.absolutePath,
                "--out", providers.gradleProperty("metaOutputDir")
                    .getOrElse(rootProject.projectDir.absolutePath),
                "--tag", providers.gradleProperty("releaseTag")
                    .getOrElse("v${project.version}"),
                "--repo", providers.gradleProperty("releaseRepo")
                    .getOrElse("MarioZuccon/fantalab-morphe-patches"),
                "--public-key",
                rootProject.projectDir.resolve("morphe-signing.pub").absolutePath,
            )
        })
    }

    // Runs D8 on every class in the patches file (the patches and all bundled dependencies)
    // but outputs class files instead of dex, so the check sees the code as it runs on Android.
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
        sourcesDirs = sourceSets["main"].allSource.sourceDirectories
        reports.text.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.text")
        reports.csv.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.csv")
    }

    check {
        dependsOn(checkAndroidApi)
    }

    named("buildAndroid") {
        dependsOn(checkAndroidApi)
    }

    // Loads the built bundle through Morphe Patcher's own loader, the entry point Morphe Manager
    // uses to enumerate a patch source. The other checks run the patch classes directly.
    register<JavaExec>("verifyManagerLoad") {
        description = "Enumerates the built bundle the way Morphe Manager imports a patch source"
        group = "verification"

        dependsOn("buildAndroid", testClasses)

        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("io.github.fantalab.patches.ManagerLoadCheckKt")

        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath)
        })
    }

    // Applies every patch to the stock FantaLab base APK and writes the unsigned patched APK.
    register<JavaExec>("validatePatches") {
        description = "Applies the patches to the stock FantaLab APK and writes the unsigned patched APK"
        group = "verification"

        dependsOn(testClasses)

        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("io.github.fantalab.patches.ValidatePatchesKt")

        doFirst {
            val stock = providers.gradleProperty("stockApk").orNull
                ?: throw GradleException("validatePatches requires -PstockApk=/absolute/path/base.apk")
            val patched = providers.gradleProperty("patchedApk").orNull
            val newPackageName = providers.gradleProperty("newPackageName").orNull
            setArgs(listOfNotNull(stock, patched, newPackageName))
        }
    }

    // Renames a split APK with ARSCLib (the patcher cannot read split manifests).
    register<JavaExec>("renameSplitApk") {
        description = "Renames the package of a split APK"
        group = "verification"

        dependsOn(testClasses)

        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("io.github.fantalab.patches.RenameSplitApkKt")

        doFirst {
            val split = providers.gradleProperty("splitApk").orNull
                ?: throw GradleException("renameSplitApk requires -PsplitApk=/absolute/path/split.apk")
            val output = providers.gradleProperty("renamedSplitApk").orNull
                ?: throw GradleException("renameSplitApk requires -PrenamedSplitApk=/absolute/path/out.apk")
            val packageName = providers.gradleProperty("newPackageName").orNull
                ?: throw GradleException("renameSplitApk requires -PnewPackageName=com.fantalab.app.morphe")
            setArgs(listOf(split, output, packageName))
        }
    }

    // Merges a split bundle (base + config splits) into one standalone APK.
    register<JavaExec>("mergeBundle") {
        description = "Merges a split bundle into one APK"
        group = "verification"

        dependsOn(testClasses)

        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("io.github.fantalab.patches.MergeBundleKt")

        doFirst {
            val bundle = providers.gradleProperty("bundleDir").orNull
                ?: throw GradleException("mergeBundle requires -PbundleDir=/absolute/path/to/bundle-dir")
            val merged = providers.gradleProperty("mergedApk").orNull
                ?: throw GradleException("mergeBundle requires -PmergedApk=/absolute/path/merged.apk")
            setArgs(listOf(bundle, merged))
        }
    }

    // Inspects the built .mpp (manifest, signature, patch classes in the DEX).
    register<JavaExec>("inspectBundle") {
        description = "Checks the built .mpp structure and its patch classes"
        group = "verification"

        dependsOn("buildAndroid", testClasses)

        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set("io.github.fantalab.patches.InspectBundleKt")

        doFirst {
            setArgs(listOf(patchesFile.get().asFile.absolutePath))
        }
    }
}
