/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Standalone Save Instants patch: HushGram's fork patch of the same name, made to depend on
 * nothing else of HushGram.
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.instagram.misc.extension.patchLog
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val saveInstantsPatch = bytecodePatch(
    name = "Save Instants",
    description = "Keeps the Instants you receive on your phone while you view them. Adds a Save Instants " +
        "page, reached from a row at the top of Instagram's Settings and activity screen, where you turn " +
        "capture on, browse what was kept, download it and choose whose Instants to keep. Capture starts off. " +
        "Where Instagram's Instants viewer can be reached, it also gets a download button.",
    default = true,
) {
    category("Downloads")
    dependsOn(saveInstantsExtensionPatch)
    compatibleWith(*AppCompatibilities.instagram())

    execute {
        // Everything is found first, so a build where any anchor moved stops here, naming it,
        // before a single instruction has been written.
        val writeMediaBridges = mediaBridges(SAVE_INSTANTS_PATCH)
        val writeImageBridges = imageBridges(SAVE_INSTANTS_PATCH)
        val itemType = findInstantItemType()
        settingsScreenType()
        // Optional: the viewer button. Found now, before anything is written, so a miss changes nothing.
        val viewer = findViewerAnchors(itemType)

        writeMediaBridges()
        writeImageBridges()
        hookInstantItem(itemType)
        addSettingsRow()

        when (viewer) {
            is ViewerSearch.Found -> hookViewer(viewer.anchors)
            is ViewerSearch.Missing -> patchLog.warning(
                "$SAVE_INSTANTS_PATCH: ${viewer.reason}. The download button on the Instants viewer is left out; " +
                    "everything else is applied.",
            )
        }
    }
}