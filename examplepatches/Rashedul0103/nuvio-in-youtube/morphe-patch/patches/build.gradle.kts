plugins {
    alias(libs.plugins.animalsniffer)
}

group = "app.tubestream"
version = (findProperty("patchVersion") as String?)?.takeIf { it.isNotBlank() } ?: "1.0.0"

patches {
    about {
        name = "TubeStream Stremio Patch"
        description = "Update-safe Stremio addon browser with Nuvio-style UI, Media3 ExoPlayer (proxyHeaders + .srt/.vtt + external player fallback), disk caching, and SAF backup/restore (~4.9 MB)."
        source = "https://github.com/Rashedul0103/nuvio-in-youtube.git"
        author = "TubeStream"
        contact = "https://github.com/Rashedul0103/nuvio-in-youtube/issues"
        website = "https://github.com/Rashedul0103/nuvio-in-youtube"
        license = "GPLv3"
    }
}

dependencies {
    compileOnly(libs.morphe.patcher)
    compileOnly(libs.morphe.patches.library)
    signature(libs.android.api.signature) {
        artifact { type = "signature" }
    }
}

animalsniffer {
    sourceSets = emptyList()
}
