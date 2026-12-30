package app.voidhack.patches.applemusic

import app.morphe.patcher.patch.bytecodePatch

private val unavailableTracksResources = settingsStrings("unavailable", "voidhack_unavailable_repair")

@Suppress("unused")
val unavailableTracksRepairPatch = bytecodePatch(
    name = "Repair unavailable library tracks",
    description = "Detects unavailable tracks in the library and playlists, compares playable album replacements using Apple Music equivalents, ISRC and catalog search, and repairs selected tracks while preserving playlist positions.",
) {
    dependsOn(recordApplied("Repair unavailable library tracks"))
    category("Library & Playlists")

    dependsOn(unavailableTracksResources, appleMusicSettingsPatch)
    compatibleWith(appleMusicCompatibility)

    execute {
        enableSettingsEntry("unavailableRepair")
    }
}
