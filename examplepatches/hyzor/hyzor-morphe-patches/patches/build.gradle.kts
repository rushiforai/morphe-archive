import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer
import java.util.jar.Manifest
import java.util.zip.ZipFile

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
    alias(libs.plugins.ktlint)
}

group = "dev.hyzor"

patches {
    about {
        name = "Hyzor Patches"
        description = "Patches for apps I use"
        source = "git@github.com:hyzor/hyzor-morphe-patches.git"
        author = "hyzor"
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
    patchListGeneratorClasspath(libs.gson)

    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)

    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

ktlint {
    baseline = rootProject.file("config/ktlint/baseline.xml")
}

animalsniffer {
    // Checking only the compiled sources would miss bundled dependencies,
    // so the whole patches file is checked by checkAndroidApi below.
    sourceSets = emptyList()
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        // Pass the bundle explicitly: build/libs also holds older bundles, and the
        // generator must read the manifest of the one this build just produced.
        argumentProviders.add(
            CommandLineArgumentProvider {
                listOf(patchesFile.get().asFile.absolutePath)
            },
        )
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
                    .build(),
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

    // JUnit 6 needs Java 17. Only the tests are raised to it: the patches keep the Java 11 level that
    // the Morphe plugin sets. Gradle picks the test libraries by compileTestJava's level, so set both.
    compileTestJava {
        sourceCompatibility = JavaVersion.VERSION_17.toString()
        targetCompatibility = JavaVersion.VERSION_17.toString()
    }

    compileTestKotlin {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }

    named<Test>("test") {
        useJUnitPlatform()
    }

    // Verifies the built bundle's manifest, DEX and folded extension modules. Runs after
    // buildAndroid because that is what folds the .mpe files into the .mpp.
    val verifyBundle = register("verifyBundle") {
        description = "Checks the built patches bundle's manifest and extension entries."
        group = "verification"
        dependsOn("buildAndroid")

        doLast {
            val bundle = patchesFile.get().asFile
            val expectedExtensions = file("src/main/kotlin").walkTopDown()
                .filter { it.isFile && it.name == "Constants.kt" }
                .flatMap { it.readLines().asSequence() }
                .mapNotNull { Regex("const val EXTENSION_FILE = \"([^\"]+)\"").find(it)?.groupValues?.get(1) }
                .toSet()
            check(expectedExtensions.isNotEmpty()) { "no EXTENSION_FILE constants found" }

            ZipFile(bundle).use { zip ->
                val manifestEntry = zip.getEntry("META-INF/MANIFEST.MF")
                    ?: error("$bundle has no META-INF/MANIFEST.MF")
                val manifest = Manifest(zip.getInputStream(manifestEntry))
                val version = manifest.mainAttributes.getValue("Version")
                val patcherVersion = manifest.mainAttributes.getValue("Patcher-Version")
                check(version == project.version.toString()) {
                    "bundle manifest Version is '$version', expected '${project.version}'"
                }
                check(patcherVersion == libs.versions.morphe.patcher.get()) {
                    "bundle manifest Patcher-Version is '$patcherVersion', " +
                        "expected '${libs.versions.morphe.patcher.get()}'"
                }

                val names = zip.entries().asSequence().map { it.name }.toSet()
                check("classes.dex" in names) { "$bundle has no classes.dex" }
                check("META-INF/morphe/patch-classes" in names) {
                    "$bundle has no META-INF/morphe/patch-classes"
                }
                for (extension in expectedExtensions) {
                    val entry = zip.getEntry(extension)
                    check(entry != null && entry.size > 0) { "$bundle is missing extension $extension" }
                }
                val bundledExtensions = names.filter { it.startsWith("extensions/") && it.endsWith(".mpe") }.toSet()
                check(bundledExtensions == expectedExtensions) {
                    "bundle extensions $bundledExtensions do not match Constants.EXTENSION_FILE $expectedExtensions"
                }
            }
        }
    }

    check {
        dependsOn(checkAndroidApi, verifyBundle)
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
