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

group = "fr.jakubiak"

patches {
    about {
        name = "jakubiakfr Patches"
        description = "Patches for the reMarkable mobile app"
        source = "git@github.com:jakubiakfr/morphe_patches.git"
        author = "jakubiakfr"
        contact = "na"
        website = "https://github.com/jakubiakfr/morphe_patches"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

// ---- Native library of the "Custom cloud server" patch ----

// ShadowHook ships prebuilt in its AAR, together with its header.
val shadowhook = configurations.create("shadowhook") { isTransitive = false }

val unpackShadowhook = tasks.register<Sync>("unpackShadowhook") {
    from(shadowhook.elements.map { files -> files.map { zipTree(it) } })
    into(layout.buildDirectory.dir("shadowhook"))
}

val buildNative = tasks.register<Exec>("buildNative") {
    description = "Compiles librmcloud.so with the Android NDK and collects the libraries to bundle."

    // Newest installed NDK, unless ANDROID_NDK_HOME names one. GitHub runners provide both.
    val sdk = providers.environmentVariable("ANDROID_HOME")
    val ndk = providers.environmentVariable("ANDROID_NDK_HOME").orElse(
        sdk.map { home ->
            File(home, "ndk").listFiles().orEmpty()
                .maxByOrNull { it.name.substringBefore('.').toIntOrNull() ?: 0 }
                ?.absolutePath ?: throw GradleException("No Android NDK in $home/ndk")
        },
    )
    val source = rootProject.file("native/rmcloud/rmcloud.cpp")
    val hook = layout.buildDirectory.dir("shadowhook")
    val output = layout.buildDirectory.dir("native")
    val libraries = output.map { it.dir("rmcloud/arm64-v8a") }

    dependsOn(unpackShadowhook)
    val notices = rootProject.file("THIRD_PARTY_NOTICES.md")

    inputs.file(source)
    inputs.file(notices)
    inputs.dir(hook)
    inputs.property("ndk", ndk)
    outputs.dir(output)

    executable = "sh"
    doFirst {
        val toolchain = File(ndk.get(), "toolchains/llvm/prebuilt").listFiles()!!.single()
        val target = libraries.get().asFile.apply { mkdirs() }
        notices.copyTo(target.parentFile.resolve("THIRD_PARTY_NOTICES.md"), overwrite = true)
        val module = hook.get().asFile.resolve("prefab/modules/shadowhook")
        val jni = hook.get().asFile.resolve("jni/arm64-v8a")
        listOf("libshadowhook.so", "libshadowhook_nothing.so").forEach {
            jni.resolve(it).copyTo(target.resolve(it), overwrite = true)
        }
        args(
            "-c", "exec \"\$0\" \"\$@\"",
            toolchain.resolve("bin/aarch64-linux-android30-clang++").absolutePath,
            "-std=c++17", "-O2", "-fPIC", "-shared", "-Wall", "-Werror",
            "-fvisibility=hidden", "-static-libstdc++",
            "-Wl,-soname,librmcloud.so", "-Wl,-z,max-page-size=16384", "-Wl,--no-undefined", "-s",
            "-I", module.resolve("include").absolutePath,
            source.absolutePath,
            "-o", target.resolve("librmcloud.so").absolutePath,
            "-L", jni.absolutePath, "-lshadowhook", "-llog",
        )
    }
}

sourceSets.main { resources.srcDir(buildNative) }

dependencies {
    shadowhook("com.bytedance.android:shadowhook:2.0.1@aar")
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

    // buildAndroid does not depend on check.
    named("buildAndroid") {
        dependsOn(checkAndroidApi)
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
