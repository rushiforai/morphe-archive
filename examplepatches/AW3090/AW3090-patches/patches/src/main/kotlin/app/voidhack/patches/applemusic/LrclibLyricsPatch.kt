package app.voidhack.patches.applemusic

import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val lrclibLyricsPatch = bytecodePatch(
    name = "LRCLIB lyrics",
    description = "Loads synced and unsynced lyrics from LRCLIB (lrclib.net) with automatic matching, manual search, per-song overrides, timing offsets, LRC export, and a source indicator. Can be used standalone or alongside Local LRC lyrics.",
) {
    dependsOn(recordApplied("LRCLIB lyrics"))
    category("Lyrics")

    dependsOn(externalLyricsBasePatch)
    compatibleWith(appleMusicCompatibility)
    extendWith("extensions/extension.mpe")

    execute {
        enableLyricsFeature("lrclib")
    }
}
