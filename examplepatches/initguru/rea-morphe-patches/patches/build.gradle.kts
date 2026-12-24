import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer
import java.util.zip.ZipFile

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

group = "dev.rea.morphe.patches"

patches {
    about {
        name = "REA Morphe Patches"
        description = "Morphe patches for SSM and other apps"
        source = "https://github.com/initguru/rea-morphe-patches"
        author = "REA"
        contact = "na"
        website = "https://github.com/initguru/rea-morphe-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

val desktop = sourceSets.create("desktop") {
    compileClasspath += sourceSets["main"].output.classesDirs
}
val desktopTest = sourceSets.create("desktopTest") {
    compileClasspath += desktop.output.classesDirs + sourceSets["main"].output.classesDirs
    kotlin.srcDir("src/desktopTestSupport/kotlin")
}
configurations[desktopTest.implementationConfigurationName].extendsFrom(
    configurations[desktop.implementationConfigurationName],
)

val commonPath = "dev/rea/morphe/patches/common"
val desktopDependencyPrefixes = listOf("com/android/apksig/", "com/reandroid/", "com/sun/jna/")
val desktopCommon = sourceSets["main"].output.classesDirs.asFileTree.matching {
    include("$commonPath/**")
    exclude("$commonPath/AppPolicy*", "$commonPath/SigningCertificate*", "$commonPath/MorpheHost*")
}
val desktopCatalog = listOf(
    "ssm/v5_5_14_2648.json", "ssm/classes3.dex", "store/v1_26_0.json",
    "portable/store_native_v2_1_26_0.json",
)
val bundleDesktopHost = tasks.register<Zip>("bundleDesktopHost") {
    archiveFileName.set("rea-patch-runtime.jar")
    archiveExtension.set("jar")
    destinationDirectory.set(layout.buildDirectory.dir("desktop-dist"))
    from(desktop.output.classesDirs)
    from(desktopCommon)
    from(sourceSets["main"].output) { include(desktopCatalog) }
    duplicatesStrategy = DuplicatesStrategy.FAIL
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}
desktopTest.runtimeClasspath += files(bundleDesktopHost.flatMap { it.archiveFile })
configurations.create("desktopHostDistribution") {
    isCanBeConsumed = true
    isCanBeResolved = false
    outgoing.artifact(bundleDesktopHost) {
        type = "jar"
        extension = "jar"
    }
}
val checkDesktopHostBundle = tasks.register("checkDesktopHostBundle") {
    group = "verification"
    val archive = bundleDesktopHost.flatMap { it.archiveFile }
    inputs.file(archive)
    inputs.files(desktop.output.classesDirs, desktopCommon)
    doLast {
        val expected = desktopCatalog.toMutableSet()
        for (tree in listOf(desktop.output.classesDirs.asFileTree, desktopCommon)) {
            tree.visit { if (!isDirectory) expected.add(relativePath.pathString) }
        }
        ZipFile(archive.get().asFile).use { zip ->
            val entries = zip.entries().asSequence().toList()
            check(entries.map { it.name }.distinct().size == entries.size)
            val files = entries.filterNot { it.isDirectory }
            check(files.map { it.name }.toSet() == expected) { "Unexpected desktop bundle contents" }
            val forbidden = desktopDependencyPrefixes + listOf("app/morphe/", "com/google/gson/", "org/bouncycastle/")
            check(entries.none { entry -> forbidden.any(entry.name::startsWith) }) {
                "Forbidden desktop bundle entries"
            }
            for (entry in files.filter { it.name.endsWith(".class") }) {
                val classBytes = zip.getInputStream(entry).use { it.readBytes() }.toString(Charsets.ISO_8859_1)
                check("app/morphe/" !in classBytes && "app.morphe." !in classBytes) {
                    "Morphe bytecode reference in ${entry.name}"
                }
            }
        }
    }
}

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    add(desktop.implementationConfigurationName, libs.apksig)
    add(desktop.implementationConfigurationName, libs.jna)
    add(desktop.implementationConfigurationName, libs.arsc.lib)
    add(desktopTest.implementationConfigurationName, libs.junit.jupiter)
    add(desktopTest.implementationConfigurationName, "org.bouncycastle:bcpkix-jdk18on:1.80.2")
    add(desktopTest.runtimeOnlyConfigurationName, libs.junit.platform.launcher)
    testImplementation(libs.gson)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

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

    // Grant internal visibility through class directories, not the main jar.
    named<KotlinCompile>("compileDesktopKotlin") {
        friendPaths.from(sourceSets["main"].output.classesDirs)
    }
    named<KotlinCompile>("compileDesktopTestKotlin") {
        friendPaths.from(desktop.output.classesDirs, sourceSets["main"].output.classesDirs)
    }
    val runDesktopTests = register<Test>("desktopTest") {
        testClassesDirs = desktopTest.output.classesDirs
        classpath = desktopTest.runtimeClasspath
        useJUnitPlatform()
    }
    register<JavaExec>("generateDesktopSmokeApks") {
        val output = layout.buildDirectory.dir("desktop-fixtures")
        classpath = desktopTest.runtimeClasspath
        mainClass.set("dev.rea.morphe.patches.desktop.DesktopFixturesKt")
        outputs.dir(output)
        argumentProviders.add(CommandLineArgumentProvider { listOf(output.get().asFile.absolutePath) })
    }

    test {
        useJUnitPlatform()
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
        dependsOn(checkDesktopHostBundle, runDesktopTests)
    }

    // buildAndroid does not depend on check.
    named("buildAndroid") {
        dependsOn(checkAndroidApi)
        doLast {
            val forbidden = desktopDependencyPrefixes + "dev/rea/morphe/patches/desktop/"
            ZipFile(patchesFile.get().asFile).use { bundle ->
                for (entry in bundle.entries().asSequence()) {
                    check(forbidden.none(entry.name::startsWith)) { "Desktop class in .mpp: ${entry.name}" }
                    if (entry.name.endsWith(".class") || entry.name.endsWith(".dex")) {
                        val symbols = bundle.getInputStream(entry).use { it.readBytes() }.toString(Charsets.ISO_8859_1)
                        check(forbidden.none { prefix -> prefix in symbols }) {
                            "Desktop dependency reference in .mpp: ${entry.name}"
                        }
                    }
                }
            }
        }
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
