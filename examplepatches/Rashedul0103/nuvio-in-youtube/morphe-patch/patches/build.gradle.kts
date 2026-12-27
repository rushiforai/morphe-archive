plugins {
    alias(libs.plugins.animalsniffer)
}

group = "app.tubestream"
version = (findProperty("patchVersion") as String?)?.takeIf { it.isNotBlank() } ?: "1.0.0"

patches {
    about {
        name = "TubeStream Stremio Patch"
        description = "Update-safe Stremio addon browser with Nuvio-style UI, Media3 ExoPlayer (proxyHeaders + .srt/.vtt + external player fallback), disk caching, and SAF backup/restore."
        source = "https://github.com/Rashedul0103/nuvio-in-youtube.git"
        author = "TubeStream"
        contact = "https://github.com/Rashedul0103/nuvio-in-youtube/issues"
        website = "https://github.com/Rashedul0103/nuvio-in-youtube"
        license = "GPLv3"
    }
}

// Gson is only needed to run the patches list generator, never bundled into the patches.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
    compileOnly(libs.morphe.patcher)
    compileOnly(libs.morphe.patches.library)
    signature(libs.android.api.signature) {
        artifact { type = "signature" }
    }
}

animalsniffer {
    sourceSets = emptyList()
}

tasks {
    val patchesFile = jar.flatMap { it.archiveFile }

    // Writes morphe-patch/patches-list.json, which patch listing sites read.
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"
        dependsOn(build)
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(patchesFile.get().asFile.absolutePath)
        })
    }
}
