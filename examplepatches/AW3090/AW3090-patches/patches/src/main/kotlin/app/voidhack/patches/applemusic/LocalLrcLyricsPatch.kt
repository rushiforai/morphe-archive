package app.voidhack.patches.applemusic

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val localLrcLyricsPatch = bytecodePatch(
    name = "Local LRC lyrics",
    description = "Loads local LRC and Apple TTML files for individual songs or from an auto-matched folder, and accepts pasted plain text, LRC, or Apple TTML. Works offline with per-song overrides, timing offsets, LRC export, and a source indicator. Works standalone or alongside LRCLIB lyrics.",
) {
    dependsOn(recordApplied("Local LRC lyrics"))
    category("Lyrics")

    dependsOn(externalLyricsBasePatch)
    compatibleWith(appleMusicCompatibility)
    extendWith("extensions/extension.mpe")

    execute {
        enableLyricsFeature("localLyrics")
    }
}
