package app.voidhack.patches.applemusic.lyrics

import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLyricsExtension

@Suppress("unused")
val lrclibLyricsPatch = appleMusicBytecodePatch(
    name = "LRCLIB lyrics",
    description = "Loads synced and unsynced lyrics from LRCLIB (lrclib.net) with automatic matching, manual search, per-song overrides, timing offsets, LRC export, and a source indicator. Can be used standalone or alongside Local LRC lyrics.",
) {
    category("Lyrics")
    dependsOn(appleMusicLyricsExtension)

    dependsOn(externalLyricsBasePatch)
    compatibleWith(appleMusicCompatibility)

    execute {
        enableLyricsFeature("lrclib")
    }
}
