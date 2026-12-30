package app.voidhack.patches.applemusic

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val CANVAS_NOTICE = "NOTICE-SpotifyCanvas.txt"

private val spotifyCanvasNotice = resourcePatch {
    execute {
        val path = "/applemusic/canvas/notices/$CANVAS_NOTICE"
        checkNotNull(CanvasNoticeResource::class.java.getResourceAsStream(path)) {
            "Missing bundled notice $path"
        }.use { input ->
            get("assets/voidhack/canvas/$CANVAS_NOTICE", false).apply { parentFile.mkdirs() }
                .outputStream().use { input.copyTo(it) }
        }
    }
}

private object CanvasNoticeResource

@Suppress("unused")
val spotifyCanvasPatch = bytecodePatch(
    name = "Spotify Canvas",
    description = "Shows Spotify Canvas loops over Now Playing artwork.",
    default = false,
) {
    dependsOn(recordApplied("Spotify Canvas"))
    category("Now Playing")

    compatibleWith(appleMusicCompatibility)
    dependsOn(playerSessionHooks, lyricsSettingsPatch, spotifyCanvasNotice, thirdPartyLicensesPatch)

    execute {
        enableSettingsEntry("canvas")
    }
}
