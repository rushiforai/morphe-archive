package app.voidhack.patches.applemusic.lyrics

import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLyricsExtension

@Suppress("unused")
val localLrcLyricsPatch = appleMusicBytecodePatch(
    name = "Local LRC lyrics",
    description = "Loads local LRC and Apple TTML files for individual songs or from an auto-matched folder, and accepts pasted plain text, LRC, or Apple TTML. Works offline with per-song overrides, timing offsets, LRC export, and a source indicator. Works standalone or alongside LRCLIB lyrics.",
) {
    category("Lyrics")
    dependsOn(appleMusicLyricsExtension)

    dependsOn(externalLyricsBasePatch)
    compatibleWith(appleMusicCompatibility)

    execute {
        enableLyricsFeature("localLyrics")
    }
}
