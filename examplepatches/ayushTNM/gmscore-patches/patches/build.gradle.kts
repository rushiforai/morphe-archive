import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer
import java.nio.file.Files
import java.nio.file.LinkOption
import java.security.MessageDigest
import java.util.zip.ZipFile

plugins {
    // Fails the build if the patches file uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

group = "io.github.ayushtnm.microg"

val ktlintSha256 = "a27854622198800f50971a049dcdba38f2105d47e7e7258786c7d28045c5735d"
val standardApkSha256 =
    mapOf(
        "1094fa60ace2367ac52bd08d1bd4f33fa8144ba930e355121b28234b8ebbf382" to "0.3.18.252432",
        "9538d04e2a9dec0d4bc6bf1fdc6f10fa1d538633b5c2bef828f4225ab3fe2390" to "0.3.19.252432",
    )
val standardApk = providers.environmentVariable("APK")

fun verifiedStandardApk(): File {
    val path =
        standardApk.orNull?.takeIf { it.isNotBlank() }
            ?: throw GradleException("Tests need APK set to the absolute path of the standard microG Services APK.")
    val apk = File(path)
    if (!apk.isAbsolute || !apk.isFile) {
        throw GradleException("APK must be the absolute path of an existing file.")
    }
    val sha256 =
        MessageDigest.getInstance("SHA-256").let { digest ->
            apk.inputStream().use { input ->
                val buffer = ByteArray(1 shl 16)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    digest.update(buffer, 0, read)
                }
            }
            digest.digest().toHex()
        }
    if (sha256 !in standardApkSha256) {
        throw GradleException("APK has SHA-256 $sha256, which is none of the supported microG Services releases $standardApkSha256.")
    }
    return apk
}

fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

patches {
    // No extension projects.
    extensionsProjectPath = null

    about {
        name = "microG Patches"
        description = "Use the official microG Services with Morphe YouTube and YouTube Music. Unofficial, not made by microG or Morphe."
        source = "https://github.com/ayushTNM/gmscore-patches"
        author = "ayushTNM"
        contact = "https://github.com/ayushTNM/gmscore-patches/issues"
        website = "https://github.com/ayushTNM/gmscore-patches"
        license = "GPLv3"
    }
}

// ktlint runs from its standalone jar on a separate classpath, so it is never bundled.
val ktlint = configurations.dependencyScope("ktlint")
val ktlintClasspath =
    configurations.resolvable("ktlintClasspath") {
        extendsFrom(ktlint.get())
        isTransitive = false
    }

dependencies {
    testImplementation(libs.junit)

    add(ktlint.name, "com.pinterest.ktlint:ktlint-cli:${libs.versions.ktlint.get()}:all@jar")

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

    val formatCheck =
        register<JavaExec>("formatCheck") {
            description = "Checks the formatting of the Kotlin sources and Gradle scripts with ktlint."
            group = "verification"

            val ktlintJar = ktlintClasspath.map { it.singleFile }
            val rootDirectory = rootDir
            val checkedFiles =
                provider {
                    val sources =
                        fileTree("src") {
                            include("**/*.kt", "**/*.kts")
                            exclude("**/build/**")
                        }.files
                    val scripts = listOf("build.gradle.kts", "settings.gradle.kts", "patches/build.gradle.kts")
                    (sources.map { it.relativeTo(rootDirectory).invariantSeparatorsPath } + scripts).distinct().sorted()
                }

            classpath(ktlintJar)
            mainClass = "com.pinterest.ktlint.Main"
            workingDir = rootDirectory
            argumentProviders.add(CommandLineArgumentProvider { checkedFiles.get() })

            doFirst {
                val jar = ktlintJar.get()
                val sha256 = MessageDigest.getInstance("SHA-256").digest(jar.readBytes()).toHex()
                if (sha256 != ktlintSha256) {
                    throw GradleException("formatCheck: ${jar.name} has SHA-256 $sha256, expected $ktlintSha256.")
                }
            }
        }

    check {
        dependsOn(checkAndroidApi, formatCheck)
    }

    named<Test>("test") {
        useJUnit()

        // Every test reads the standard input APK from the APK environment variable.
        inputs.file(standardApk.map { File(it) }).withPropertyName("apk").withPathSensitivity(PathSensitivity.NONE)
        doFirst {
            environment("APK", verifiedStandardApk().path)
        }

        // A skipped test is a failure: every test must run.
        val skippedTests = mutableListOf<String>()
        doFirst { skippedTests.clear() }
        addTestListener(
            object : TestListener {
                override fun beforeSuite(suite: TestDescriptor) {}

                override fun afterSuite(
                    suite: TestDescriptor,
                    result: TestResult,
                ) {}

                override fun beforeTest(testDescriptor: TestDescriptor) {}

                override fun afterTest(
                    testDescriptor: TestDescriptor,
                    result: TestResult,
                ) {
                    if (result.resultType == TestResult.ResultType.SKIPPED) {
                        skippedTests += "${testDescriptor.className}.${testDescriptor.name}"
                    }
                }
            },
        )
        doLast {
            if (skippedTests.isNotEmpty()) {
                throw GradleException("Skipped tests are not allowed: ${skippedTests.joinToString()}")
            }
        }
    }

    // buildAndroid does not depend on check.
    named("buildAndroid") {
        dependsOn(checkAndroidApi)

        val rootDirectory = rootDir
        val patchesArchive = patchesFile
        val signingKeyVariable = providers.environmentVariable("MORPHE_SIGNING_KEY")

        // Repeats the settings guard right before the Morphe plugin's action, which would sign
        // the patches file if a signing key were present. Only presence is checked.
        doFirst {
            // The plugin reads the key with System.getenv, so check both views of the environment.
            if (signingKeyVariable.isPresent || System.getenv().containsKey("MORPHE_SIGNING_KEY")) {
                throw GradleException("microG Patches signing guard: unset MORPHE_SIGNING_KEY before buildAndroid.")
            }
            listOf("morphe-signing.key", "morphe-signing.pub")
                .filter { Files.exists(rootDirectory.toPath().resolve(it), LinkOption.NOFOLLOW_LINKS) }
                .takeIf { it.isNotEmpty() }
                ?.let { throw GradleException("microG Patches signing guard: remove ${it.joinToString()} before buildAndroid.") }
        }

        // A signed patches file carries its signature in the ZIP comment.
        doLast {
            val archive = patchesArchive.get().asFile
            val comment = ZipFile(archive).use { it.comment }
            if (!comment.isNullOrEmpty()) {
                throw GradleException("microG Patches signing guard: ${archive.name} has a ZIP comment and may be signed.")
            }
        }
    }
}

// The tests need the APK of a supported microG Services release, given as an absolute path in APK.
gradle.taskGraph.whenReady {
    if (hasTask(tasks.test.get())) verifiedStandardApk()
}

// Morphe's plugin applies maven-publish with a placeholder Maven Local repository.
// Nothing is published: no repositories, no publications.
publishing {
    repositories.clear()
}

afterEvaluate {
    if (publishing.publications.isNotEmpty() || publishing.repositories.isNotEmpty()) {
        throw GradleException("microG Patches publishing guard: publications and publishing repositories must stay empty.")
    }
}
