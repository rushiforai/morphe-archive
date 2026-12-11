import groovy.json.JsonOutput
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import java.util.zip.ZipInputStream

group = "app.morphe"

val httpLibraryResources by configurations.creating
val youtubePlayerResources by configurations.creating

patches {
    about {
        name = "rifpatch"
        description = "Morphe Patches for RIF is fun 5.6.22"
        source = "https://github.com/nullfieldloop/rifpatch"
        author = "nullfieldloop"
        contact = "https://github.com/nullfieldloop/rifpatch/issues"
        website = "https://github.com/nullfieldloop/rifpatch"
        license = "GPLv3 with Section 7 attribution terms (derived from wchill/patcheddit). See LICENSE and NOTICE."
    }
}

dependencies {
    httpLibraryResources(libs.okhttp.transport) {
        isTransitive = false
    }
    youtubePlayerResources(variantOf(libs.youtube.player) { artifactType("aar") }) {
        isTransitive = false
    }
    implementation(libs.jackson.databind)

    // Required due to smali, or build fails. Can be removed once smali is bumped.
    implementation(libs.guava)

    implementation(libs.morphe.patches.library) {
        // The library still requests the older smali hash, which Gradle sorts above the patcher's.
        exclude(group = "com.github.MorpheApp.smali", module = "smali")
    }

    // Android API stubs defined here.
    compileOnly(project(":patches:stub"))

    testImplementation(kotlin("test-junit"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
}

val prepareHttpLibraryResources by tasks.registering(Sync::class) {
    from({ httpLibraryResources.map { zipTree(it) } }) {
        include("okhttp3/internal/publicsuffix/PublicSuffixDatabase.gz")
        include("okhttp3/internal/publicsuffix/NOTICE")
        into("http")
    }
    into(layout.buildDirectory.dir("generated/http-resources"))
    doLast {
        check(destinationDir.resolve("http/okhttp3/internal/publicsuffix/PublicSuffixDatabase.gz").isFile) {
            "OkHttp public suffix database was not found"
        }
    }
}

val prepareYoutubePlayerResources by tasks.registering(Sync::class) {
    from({ zipTree(youtubePlayerResources.singleFile) }) {
        include("res/raw/ayp_youtube_player.html")
        eachFile {
            path = "youtube/raw/patcheddit_youtube_player.html"
        }
        includeEmptyDirs = false
    }
    into(layout.buildDirectory.dir("generated/youtube-resources"))
    doLast {
        check(destinationDir.resolve("youtube/raw/patcheddit_youtube_player.html").isFile) {
            "The bundled android-youtube-player HTML was not found."
        }
    }
}

val bundledExtensionLibraries = provider {
    rootProject.subprojects.filter { it.path.startsWith(":extensions:") && !it.path.endsWith(":stub") }
        .flatMap { project ->
            listOf("releaseRuntimeClasspath", "vendoredGuava", "vendoredJackson").flatMap { name ->
                project.configurations.findByName(name)?.incoming?.artifactView {
                    componentFilter { it is ModuleComponentIdentifier }
                }?.artifacts?.artifacts.orEmpty()
            }
        }
        .map { (it.id.componentIdentifier as ModuleComponentIdentifier) to it.file }
        .distinctBy { it.first.displayName }
        .sortedBy { it.first.displayName }
}

val prepareAboutLicenses by tasks.registering {
    val licenseDirectory = file("src/main/resources/settings/licenses")
    val outputDirectory = layout.buildDirectory.dir("generated/about-resources")
    val output = outputDirectory.map { it.file("settings/raw/patcheddit_licenses.json") }
    inputs.dir(licenseDirectory)
    inputs.files(
        rootProject.files("LICENSE", "NOTICE"),
        file("src/main/resources/branding-license/LICENSE_MORPHE.TXT"),
    )
    inputs.files(bundledExtensionLibraries.map { libraries -> libraries.map { it.second } })
    outputs.dir(outputDirectory)
    doLast {
        fun document(name: String) = licenseDirectory.resolve(name).readText()
        val gpl = rootProject.file("LICENSE").readText()
        val apache = document("Apache-2.0.txt")
        val notices = mutableListOf(
            mapOf("name" to "rifpatch", "text" to rootProject.file("NOTICE").readText() + "\n\n" + gpl),
            mapOf(
                "name" to "Patcheddit (upstream reference)",
                "text" to "This app uses code from Patcheddit. To learn more, visit https://reddit.com/r/patcheddit\n\n" + gpl,
            ),
            mapOf(
                "name" to "Morphe and ReVanced-derived code",
                "text" to
                    document("Morphe-patches-NOTICE.txt") + "\n\n" + document("Morphe-library-NOTICE.txt") +
                    "\n\n" + file("src/main/resources/branding-license/LICENSE_MORPHE.TXT").readText() + "\n\n" + gpl,
            ),
            mapOf(
                "name" to "Morphe branding",
                "text" to
                    "Copyright 2025 Morphe. Morphe branding is not licensed under open-source terms.\n" +
                    "https://github.com/MorpheApp/morphe-branding\n\n" +
                    "rifpatch is a separate project, not the official Morphe patches.",
            ),
            mapOf(
                "name" to "Google Material Design icons",
                "text" to "https://github.com/google/material-design-icons\n\n$apache",
            ),
        )
        fun embeddedNotices(input: java.io.InputStream, prefix: String = ""): List<String> =
            ZipInputStream(input).use { zip ->
                buildList {
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        if (entry.isDirectory) continue
                        if (entry.name == "classes.jar") {
                            addAll(embeddedNotices(zip.readBytes().inputStream(), "$prefix/classes.jar"))
                        } else if (entry.name.substringAfterLast('/').matches(
                                Regex("(?i)(licen[cs]e|notice|copying)([._-].*)?"),
                            )
                        ) {
                            add("$prefix/${entry.name}\n\n${zip.readBytes().toString(Charsets.UTF_8)}")
                        }
                    }
                }
            }
        for ((id, artifact) in bundledExtensionLibraries.get()) {
            if (id.group == "app.morphe") continue
            check(
                id.group.startsWith("androidx.") ||
                    id.group in setOf(
                        "org.jetbrains",
                        "org.jetbrains.kotlin",
                        "org.jetbrains.kotlinx",
                        "com.google.errorprone",
                        "com.google.guava",
                        "com.google.re2j",
                        "com.squareup.okhttp3",
                        "com.squareup.okio",
                        "com.fasterxml.jackson.core",
                        "org.jspecify",
                        "com.pierfrancescosoffritti.androidyoutubeplayer",
                    ),
            ) {
                "Review the license for the new bundled dependency $id"
            }
            val embedded = artifact.inputStream().use { embeddedNotices(it) }.joinToString("\n\n")
            val license = when (id.group) {
                "com.pierfrancescosoffritti.androidyoutubeplayer" -> document("Android-YouTube-Player-LICENSE.txt")
                "com.google.re2j" -> document("RE2J-LICENSE.txt")
                else -> apache
            }
            notices += mapOf("name" to id.displayName, "text" to "${id.displayName}\n\n$embedded\n\n$license")
        }
        notices += mapOf(
            "name" to "Public Suffix List",
            "text" to
                "OkHttp's PublicSuffixDatabase.gz is compiled from https://publicsuffix.org/list/public_suffix_list.dat\n" +
                "It is subject to the Mozilla Public License, version 2.0.\n\n" + document("MPL-2.0.txt"),
        )
        notices += mapOf(
            "name" to "OpenJDK desugaring libraries",
            "text" to document("Desugar-LICENSE.txt") + "\n\n" + document("Desugar-ADDITIONAL_LICENSE_INFO.txt"),
        )
        output.get().asFile.apply {
            parentFile.mkdirs()
            writeText(JsonOutput.toJson(notices))
        }
    }
}

sourceSets.main {
    resources.srcDir(prepareHttpLibraryResources)
    resources.srcDir(prepareYoutubePlayerResources)
    resources.srcDir(prepareAboutLicenses)
}

tasks {
    test {
        useJUnit()
        for (name in listOf("RIF_FREE_APK")) {
            val path = providers.environmentVariable(name).orNull
            inputs.property(name, path.orEmpty())
            if (path != null) {
                val apk = rootProject.file(path)
                inputs.file(apk).withPropertyName(name)
                environment(name, apk.absolutePath)
            }
        }
    }

    register<JavaExec>("checkStringResources") {
        description = "Checks resource strings for invalid formatting"
        dependsOn(compileKotlin)
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.resource.CheckStringResourcesKt")
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"
        dependsOn(build)
        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }
}
