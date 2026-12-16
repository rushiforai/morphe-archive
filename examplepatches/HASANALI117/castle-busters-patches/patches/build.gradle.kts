import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer
import java.nio.ByteBuffer
import java.nio.ByteOrder

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

group = "app.castlebusters"

patches {
    about {
        name = "Castle Busters Patches"
        description = "Morphe patches for the Android game Castle Busters"
        source = "git@github.com:HASANALI117/castle-busters-patches.git"
        author = "HASANALI117"
        contact = "https://github.com/HASANALI117/castle-busters-patches/issues"
        website = "https://github.com/HASANALI117/castle-busters-patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

// Tools that make the old designs' data for a game version. They run on the build machine
// and are not part of the patches file.
val generator: SourceSet = sourceSets.create("generator") {
    compileClasspath += sourceSets["main"].output
    runtimeClasspath += sourceSets["main"].output
}

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    "generatorImplementation"(libs.xz)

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

    register<JavaExec>("generateBundleDelta") {
        description = "Builds a bundle delta. Usage: -Pprimary=<file> -Psecondary=<file> -Ptarget=<file> -Pout=<file> [-Prebuilt=<file>]"

        dependsOn(classes)

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("util.BundleDeltaGeneratorKt")
        maxHeapSize = "6g"
        // Relative paths are taken from the repository root.
        workingDir = rootDir
        argumentProviders.add(CommandLineArgumentProvider {
            listOf("primary", "secondary", "target", "out").map { project.property(it).toString() } +
                listOfNotNull(project.findProperty("rebuilt")?.toString())
        })
    }

    register<JavaExec>("generateOldSkinsDelta") {
        description = "Ports the 1.16.2 character designs to a game version and builds its delta. " +
            "Usage: -Ptarget=<new version .apkm> -Plegacy=<1.16.2 .apkm> -Pdump=<new version il2cpp.cs> -Pout=<file> [-Pported=<file>]"

        dependsOn("generatorClasses")

        classpath = generator.runtimeClasspath
        mainClass.set("app.castlebusters.generator.GenerateOldSkinsKt")
        maxHeapSize = "6g"
        // Relative paths are taken from the repository root.
        workingDir = rootDir
        argumentProviders.add(CommandLineArgumentProvider {
            listOf("target", "legacy", "dump", "out").map { project.property(it).toString() } +
                listOfNotNull(project.findProperty("ported")?.toString())
        })
    }

    // The old designs' code hooks for a game version, built from src/native/oldskins with Rust.
    // The result is committed, so building the patches does not need Rust.
    register("buildOldSkinsHooks") {
        description = "Builds the old character designs' code hooks for a game version (needs rustup). " +
            "Usage: -PgameVersion=<version, e.g. 1.24.0>"

        val version = providers.gradleProperty("gameVersion")
        val sources = file("src/native/oldskins")
        val elf = layout.buildDirectory.file("oldskins-hooks/aarch64-unknown-none/release/oldskins-hooks")
        val resources = file("src/main/resources/app/castlebusters/patches/oldskins")

        doLast {
            val game = sources.resolve("src/il2cpp-${version.get()}.rs")
            require(game.isFile) { "No ${game.name}: the hooks are made for each game version" }
            val cargo = ProcessBuilder("cargo", "build", "--release").directory(sources).redirectErrorStream(true)
                .apply { environment()["GAME_VERSION"] = version.get() }.start()
            val log = cargo.inputStream.bufferedReader().readText()
            require(cargo.waitFor() == 0) { "cargo failed:\n$log" }

            val bytes = elf.get().asFile.readBytes()
            val data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            fun field(section: Int, offset: Int) = data.getLong(0x28).toInt() + section * data.getShort(0x3A) + offset
            fun offset(section: Int) = data.getLong(field(section, 0x18)).toInt()
            fun size(section: Int) = data.getLong(field(section, 0x20)).toInt()
            fun name(section: Int): String {
                val start = offset(data.getShort(0x3E).toInt()) + data.getInt(field(section, 0))
                return String(bytes, start, (start until bytes.size).first { bytes[it] == 0.toByte() } - start)
            }
            val sections = 0 until data.getShort(0x3C)
            val loaded = sections.filter { data.getLong(field(it, 8)) and 2L != 0L }
            require(loaded.map { name(it) } == listOf(".text")) { "The hooks have sections other than .text: ${loaded.map { name(it) }}" }
            // The library loads anywhere, so an address stored as data would be wrong: the code may
            // only refer to things relative to itself. These relocation types are those.
            val relative = setOf(260, 261, 262, 273, 274, 275, 276, 277, 278, 279, 280, 282, 283, 284, 285, 286, 299)
            val types = sections.filter { data.getInt(field(it, 4)) == 4 }
                .flatMap { rela -> (0 until size(rela) / 24).map { data.getInt(offset(rela) + 24 * it + 8) } }
            require(types.isNotEmpty() && types.all { it in relative }) {
                "The hooks store addresses (ELF relocation types ${types.filterNot { it in relative }.toSet()})"
            }
            val text = loaded.single().let { bytes.copyOfRange(offset(it), offset(it) + size(it)) }
            require(String(text, 0, 4) == "CBHK") { "The hooks do not start with their table" }
            val out = File(resources, "libil2cpp-${version.get()}.hooks")
            out.writeBytes(text)
            println("wrote $out (${out.length()} bytes)")
        }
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
