/*
 * [INPUT]: Morphe Gradle 外掛、補丁類別與 Java 擴充
 * [OUTPUT]: Android MPP、API 稽核與補丁清單
 * [POS]: patches 的建置與發佈入口
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.jar.JarFile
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

group = "io.github.nekoouo"

patches {
    about {
        name = "Netflix Dual Subs Patches"
        description = "Dual official native subtitles patch for Netflix"
        source = "https://github.com/NeKoOuO/netflix-dual-subs-patches.git"
        author = "NeKoOuO"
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

    // The plugin writes D8 output back into the same archive produced by jar.
    val verifyAndroidBundle = register("verifyAndroidBundle") {
        group = "verification"
        dependsOn("buildAndroid")
        inputs.file(patchesFile)
        doLast {
            JarFile(patchesFile.get().asFile).use { bundle ->
                check(!bundle.manifest?.mainAttributes?.getValue("Patcher-Version").isNullOrBlank()) {
                    "Missing Morphe Patcher-Version"
                }
                val index = bundle.getJarEntry("META-INF/morphe/patch-classes")
                check(index != null && bundle.getInputStream(index).bufferedReader().useLines { lines ->
                    lines.any { it == "io.github.nekoouo.patches.netflix.dualsubs.DualSubsPatchKt" }
                }) { "Missing Dual Official Subtitles in Morphe patch index" }
                for (name in listOf("classes.dex", "extensions/extension.mpe")) {
                    val entry = bundle.entries().asSequence().singleOrNull { it.name == name }
                        ?: error("Expected one $name in Android bundle")
                    val header = bundle.getInputStream(entry).use { it.readNBytes(112) }
                    check(header.size == 112) { "Truncated DEX header in $name" }
                    val magic = String(header, 0, 8, Charsets.US_ASCII)
                    check(magic in setOf("dex\n035\u0000", "dex\n037\u0000", "dex\n038\u0000")) {
                        "Invalid or unsupported Android DEX header in $name"
                    }
                    val dex = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
                    // DEX file_size and class_defs_size.
                    check(dex.getInt(32).toLong() == entry.size && dex.getInt(96) > 0) {
                        "Truncated or empty DEX in $name"
                    }
                }
            }
        }
    }
    jar { finalizedBy(verifyAndroidBundle) }
    assemble { dependsOn(verifyAndroidBundle) }

    named("buildAndroid") {
        dependsOn(checkAndroidApi)
        finalizedBy(verifyAndroidBundle)
    }

    register<Sync>("stageAndroidBundle") {
        dependsOn(verifyAndroidBundle)
        from(patchesFile)
        into(layout.buildDirectory.dir("release"))
    }
}
