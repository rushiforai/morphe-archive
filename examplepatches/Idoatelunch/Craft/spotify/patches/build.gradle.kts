import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import java.io.File
import java.util.jar.JarFile
import org.gradle.api.GradleException
import org.gradle.jvm.tasks.Jar
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer

plugins {
    alias(libs.plugins.animalsniffer)
}

group = "dev.filmcraft.patches.spotify"

val bundleName = "SongCraft Spotify Patches"

patches {
    about {
        name = bundleName
        description = "Mornye-powered on-device downloader patches for Spotify Android (compatible with Morphe). Brings your own Mornye extension registries."
        source = "https://github.com/Idoatelunch/Craft"
        author = "Independent Contributor"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")
val nativeBridgeAssembler = configurations.create("nativeBridgeAssembler")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    nativeBridgeAssembler("com.github.MorpheApp.smali:smali:${libs.versions.smali.get()}")
    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

animalsniffer {
    sourceSets = emptyList()
}

val bridgeDexOutput = layout.buildDirectory.dir("generated/mornye-bridge")
val assembleMornyeBridge = tasks.register<JavaExec>("assembleMornyeBridge") {
    classpath = nativeBridgeAssembler
    mainClass.set("com.android.tools.smali.smali.Main")
    inputs.dir("src/main/smali")
    outputs.dir(bridgeDexOutput)
    doFirst {
        bridgeDexOutput.get().dir("extensions").asFile.mkdirs()
    }
    args(
        "assemble",
        "src/main/smali",
        "--api",
        "24",
        "--output",
        bridgeDexOutput.get().file("extensions/mornye_bridge.dex").asFile.absolutePath,
    )
}

sourceSets.main {
    resources.srcDir(assembleMornyeBridge)
}

afterEvaluate {
    tasks.withType<Jar>().matching { it.name == "sourcesJar" || it.name == "javadocJar" }.configureEach {
        archiveExtension.set("jar")
    }
}

tasks {
    val libsDir = layout.buildDirectory.dir("libs")
    val deliveryDirProvider = rootProject.layout.projectDirectory.dir("delivery/${project.version}")
    val preservedBundleProvider = deliveryDirProvider.file("songcraft-spotify-${project.version}.mpp")

    val preserveInstallableBundle = register("preserveInstallableBundle") {
        description = "Verifies and preserves the compiled Spotify .mpp bundle."
        group = "distribution"

        dependsOn("jar")
        mustRunAfter("checkAndroidApi")
        outputs.upToDateWhen { false }
        outputs.file(preservedBundleProvider)

        doLast {
            val libs = libsDir.get().asFile
            val mppFiles = libs.listFiles { file ->
                file.isFile &&
                    !file.name.contains("sources") &&
                    !file.name.contains("javadoc") &&
                    file.name.endsWith(".mpp")
            }?.toList().orEmpty()
            if (mppFiles.size != 1) {
                throw GradleException("Expected 1 .mpp in ${libs.path}, found ${mppFiles.map { it.name }}")
            }
            val bundleFile = mppFiles.single()
            JarFile(bundleFile).use { jarFile ->
                val actualName = jarFile.manifest?.mainAttributes?.getValue("Name")
                if (actualName != bundleName) {
                    throw GradleException("Manifest Name '$actualName' did not match '$bundleName'")
                }
                if (jarFile.getEntry("classes.dex") == null) {
                    throw GradleException("${bundleFile.name} is missing classes.dex; run buildAndroid.")
                }
                if (jarFile.getEntry("extensions/spotify.mpe") == null) {
                    throw GradleException("${bundleFile.name} is missing extensions/spotify.mpe.")
                }
                if (jarFile.getEntry("extensions/mornye_bridge.dex") == null) {
                    throw GradleException("${bundleFile.name} is missing extensions/mornye_bridge.dex.")
                }
                if (jarFile.getEntry("native/arm64-v8a/libfilmcraft_mornye.so") == null) {
                    logger.warn("NOTE: ${bundleFile.name} was built without native/arm64-v8a/libfilmcraft_mornye.so (run scripts/build-native.sh first).")
                }
            }
            val out = preservedBundleProvider.asFile
            out.parentFile.mkdirs()
            bundleFile.copyTo(out, overwrite = true)
            logger.lifecycle("Preserved Spotify installable bundle at ${out.absolutePath}")
        }
    }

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
        description = "Checks that the Spotify patches only use APIs available on Android."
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
        finalizedBy(preserveInstallableBundle)
    }
}
