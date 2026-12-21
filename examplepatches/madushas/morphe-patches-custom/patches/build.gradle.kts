import java.io.File
import java.security.MessageDigest

group = "app.madushas.morphe-patches"

patches {
    about {
        name = "Madusha's Morphe Patches"
        description = "Multi-app Morphe patches: telemetry removal, security-check bypasses, ad removal, premium unlock, settings screens and power-user features for Pdb, MyDialog, Strava, Runna, Hutch, Nike Run Club, Glassdoor, Jooble, Pluralsight, Skillshare, Shima+, Material Capsule, We Love Deals and other supported apps."
        source = "https://github.com/madushas/morphe-patches-custom"
        author = "madushas"
        contact = "https://github.com/madushas"
        website = "https://morphe.software/add-source?github=madushas/morphe-patches-custom"
        license = "GPLv3"
    }
}

// Debug-only patch sources are excluded from the shipped catalogue unless
// explicitly requested (-PincludeDebugPatches=true or MORPHE_INCLUDE_DEBUG_PATCHES=true).
val includeDebugPatches = providers.gradleProperty("includeDebugPatches")
    .orElse(providers.environmentVariable("MORPHE_INCLUDE_DEBUG_PATCHES"))
    .map { it.equals("true", ignoreCase = true) || it == "1" }
    .getOrElse(false)

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
    sourceSets.named("main") {
        if (!includeDebugPatches) {
            kotlin.exclude("app/template/patches/runna/premium/DebugLoggingPatch.kt")
        }
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath: Configuration by configurations.creating

// Lazy test helper classpath for verifyBundle/fingerprintHealth/syntheticApply:
// no eager resolution and no task dependency edge back to :patches:jar. The Morphe
// plugin's jar task rewrites build/libs/patches-*.mpp without classes.dex, which
// clobbers the artifact from :patches:buildAndroid. Keep :patches:test/build before
// buildAndroid so test helper classes exist when these tasks run.
val testHelperClasspath = files(provider { sourceSets["test"].runtimeClasspath.files }) + patchListGeneratorClasspath

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    testImplementation("junit:junit:4.13.2")
    testImplementation(libs.gson)
    // Matches morphe-patcher's runtime coroutines version; used by the synthetic
    // apply utility/test source set (never bundled into the shipped patch JAR).
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.10.2")
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(jar.flatMap { it.archiveFile }.get().asFile.absolutePath)
        })
    }

    register<JavaExec>("verifyBundle") {
        description = "Independently verify an existing MPP without rebuilding or modifying it"
        // The verifier reads Gson and lives in the test source set on purpose: it must not
        // enter the shipped patch JAR, whose classes Morphe loads without Gson.
        classpath = testHelperClasspath
        mainClass.set("util.BundleVerifier")

        // Resolve at execution time so unrelated tasks do not require verification properties.
        doFirst {
            val bundlePath = providers.gradleProperty("bundle")
                .getOrElse("${layout.buildDirectory.get()}/libs/patches-${project.version}.mpp")
            val patchListPath = providers.gradleProperty("patchList")
                .getOrElse("${rootDir}/patches-list.json")
            val expectedVersion = providers.gradleProperty("expectedVersion")
                .getOrElse(project.version.toString())
            // Hash after task dependencies have produced the final artifact. An external
            // hash remains supported for independent clean-worktree comparison.
            val expectedSha = providers.gradleProperty("expectedSha256").orNull
                ?: MessageDigest.getInstance("SHA-256")
                    .digest(File(bundlePath).readBytes())
                    .joinToString("") { "%02x".format(it) }
            args = listOf(bundlePath, patchListPath, expectedVersion, expectedSha)
        }
    }

    register<JavaExec>("fingerprintHealth") {
        description = "Print per-fingerprint match counts for an APK/APKS or directory of dex files"
        classpath = testHelperClasspath
        mainClass.set("util.FingerprintHealth")
        doFirst {
            val bundlePath = providers.gradleProperty("bundle").orNull
                ?: error("Pass -Pbundle=<path-to.mpp>")
            val targetPath = providers.gradleProperty("target").orNull
                ?: error("Pass -Ptarget=<apk|apks|dex-or-dir>")
            val format = providers.gradleProperty("format").orNull.orEmpty()
            args = listOf(bundlePath, targetPath) + if (format == "markdown") listOf("--markdown") else emptyList()
        }
    }

    register<JavaExec>("syntheticApply") {
        description = "Apply selected bundle patches headlessly to an APK (CI smoke/synthetic job)"
        classpath = testHelperClasspath
        mainClass.set("util.SyntheticApply")
        doFirst {
            val bundlePath = providers.gradleProperty("bundle").orNull
                ?: error("Pass -Pbundle=<path-to.mpp>")
            val inputPath = providers.gradleProperty("input").orNull
                ?: error("Pass -Pinput=<input.apk>")
            val outputPath = providers.gradleProperty("output").orNull
                ?: error("Pass -Poutput=<output.apk>")
            val spec = providers.gradleProperty("patchSpec").orNull.orEmpty()
            args = listOf(bundlePath, inputPath, outputPath) +
                spec.split(";;").map { it.trim() }.filter { it.isNotEmpty() }
        }
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
