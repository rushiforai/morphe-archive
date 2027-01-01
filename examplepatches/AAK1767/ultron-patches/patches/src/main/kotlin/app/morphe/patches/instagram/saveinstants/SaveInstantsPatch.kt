/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Standalone Save Instants patch, adapted from HushGram's patch of the same name.
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities

internal val instantsSettingsPatch = bytecodePatch {
    dependsOn(saveInstantsExtensionPatch)

    execute { addSettingsRow() }
}

internal val instantsMediaPatch = bytecodePatch {
    dependsOn(saveInstantsExtensionPatch)

    execute {
        val media = mediaModel(NAMED_MEDIA, "XDTMediaDict")
        val user = mediaModel(NAMED_USER, "XDTUserDict")
        val writeMediaBridges = mediaBridges("Instants media", media, user)
        val writeImageBridges = imageBridges("Instants media", media)
        writeMediaBridges()
        writeImageBridges()
    }
}

@Suppress("unused")
val saveInstantsPatch = bytecodePatch(
    name = SAVE_INSTANTS_PATCH,
    description = "Keeps the Instants you receive while you view them. The Save Instants page in " +
        "Instagram's Settings and activity screen offers offline copies, bulk downloads, favorites, cleanup, " +
        "and backup and restore. Capture starts off.",
    default = true,
) {
    category("Downloads")
    dependsOn(instantsSettingsPatch, instantsMediaPatch)
    compatibleWith(*AppCompatibilities.instagram())

    execute {
        val media = mediaModel(NAMED_MEDIA, "XDTMediaDict")
        hookInstantCapture(findInstantItemType(media), media)
    }
}
