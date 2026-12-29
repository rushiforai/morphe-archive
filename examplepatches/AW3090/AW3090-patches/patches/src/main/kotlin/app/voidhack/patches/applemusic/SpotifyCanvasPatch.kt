package app.voidhack.patches.applemusic

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val spotifyCanvasPatch = bytecodePatch(
    name = "Spotify Canvas",
    description = "Shows Spotify Canvas loops over Now Playing artwork.",
    default = false,
) {
    category("Now Playing")

    compatibleWith(appleMusicCompatibility)
    dependsOn(playerSessionHooks, lyricsSettingsPatch)

    execute {
        enableSettingsEntry("canvas")
    }
}
