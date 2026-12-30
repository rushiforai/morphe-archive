package app.voidhack.patches.applemusic

import app.morphe.patcher.patch.bytecodePatch

private val metadataRepairResources = settingsStrings("metadata", "voidhack_metadata_repair")

@Suppress("unused")
val libraryMetadataRepairPatch = bytecodePatch(
    name = "Repair Japanese library metadata",
    description = "Finds romanized library metadata and repairs selected songs using Japanese catalog data, preserving library entries and syncing changes to the account.",
) {
    dependsOn(recordApplied("Repair Japanese library metadata"))
    category("Library & Playlists")

    dependsOn(metadataRepairResources, appleMusicSettingsPatch)
    compatibleWith(appleMusicCompatibility)

    execute {
        enableSettingsEntry("metadataRepair")
    }
}
