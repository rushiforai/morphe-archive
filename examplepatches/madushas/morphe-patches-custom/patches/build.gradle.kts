import java.io.File
import java.security.MessageDigest

group = "app.madushas.pdb-patches"

patches {
    about {
        name = "Madusha's Morphe Patches"
        description = "Patches for Pdb (pdb.app), MyDialog (net.omobio.dialogsc) and Strava (com.strava): telemetry removal, security-check bypasses, ad removal, premium unlock and power-user features."
        source = "https://github.com/madushas/morphe-patches-custom"
        author = "madushas"
        contact = "https://github.com/madushas"
        website = "https://morphe.software/add-source?github=madushas/morphe-patches-custom"
        license = "GPLv3"
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}

val generatedSecretsDir = layout.buildDirectory.dir("generated/secrets/kotlin")

sourceSets {
    main {
        kotlin.srcDir(generatedSecretsDir)
    }
}

fun String.kotlinStringLiteral() = replace("\\", "\\\\").replace("\"", "\\\"")

val generateSecrets by tasks.registering {
    val sharedMapsApiKey = providers.environmentVariable("SHARED_MAPS_API_KEY")
    inputs.property("SHARED_MAPS_API_KEY", sharedMapsApiKey.orElse(""))
    outputs.dir(generatedSecretsDir)

    doLast {
        val outputDir = generatedSecretsDir.get().asFile.resolve("app/template/patches/shared")
        outputDir.mkdirs()
        outputDir.resolve("BuildSecrets.kt").writeText(
            """
            package app.template.patches.shared

            internal object BuildSecrets {
                const val SHARED_MAPS_API_KEY = "${sharedMapsApiKey.orNull.orEmpty().kotlinStringLiteral()}"
            }
            """.trimIndent(),
        )
    }
}

tasks.named("compileKotlin") {
    dependsOn(generateSecrets)
}

tasks.named("sourcesJar") {
    dependsOn(generateSecrets)
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath: Configuration by configurations.creating

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    testImplementation("junit:junit:4.13.2")
    testImplementation(libs.gson)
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
        classpath = sourceSets["test"].runtimeClasspath + patchListGeneratorClasspath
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

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
