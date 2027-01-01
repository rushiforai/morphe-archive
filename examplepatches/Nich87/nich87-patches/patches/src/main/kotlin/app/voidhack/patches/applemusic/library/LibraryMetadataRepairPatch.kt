package app.voidhack.patches.applemusic.library

import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLibraryToolsExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import app.voidhack.patches.applemusic.shared.settingsStrings

private val metadataRepairResources = settingsStrings("metadata", "voidhack_metadata_repair")

@Suppress("unused")
val libraryMetadataRepairPatch = appleMusicBytecodePatch(
    name = "Repair Japanese library metadata",
    description = "Finds romanized library metadata and repairs selected songs using Japanese catalog data, preserving library entries and syncing changes to the account.",
) {
    category("Library & Playlists")
    dependsOn(appleMusicLibraryToolsExtension)

    dependsOn(metadataRepairResources)
    compatibleWith(appleMusicCompatibility)

    execute {
        enableSettingsEntry("metadataRepair")
    }
}
