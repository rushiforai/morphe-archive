/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Standalone Save Instants patch: HushGram's fork patch of the same name, made to depend on
 * nothing else of HushGram.
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.instagram.misc.extension.patchLog
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val saveInstantsPatch = bytecodePatch(
    name = "Save Instants",
    description = "Keeps the Instants you receive while you view them. The Save Instants page in " +
        "Instagram's Settings and activity screen offers offline copies, bulk downloads, favorites, cleanup, " +
        "and backup and restore. Capture starts off. Supported cameras get a gallery button for posting " +
        "photos and videos, and supported viewers get a download button.",
    default = true,
) {
    category("Downloads")
    dependsOn(saveInstantsExtensionPatch)
    compatibleWith(*AppCompatibilities.instagram())

    execute {
        // Everything is found first, so a build where any anchor moved stops here, naming it,
        // before a single instruction has been written.
        val media = mediaModel(NAMED_MEDIA, "XDTMediaDict")
        val user = mediaModel(NAMED_USER, "XDTUserDict")
        val writeMediaBridges = mediaBridges(SAVE_INSTANTS_PATCH, media, user)
        val writeImageBridges = imageBridges(SAVE_INSTANTS_PATCH, media)
        val itemType = findInstantItemType(media)
        val writeInstantItemHook = instantItemHook(itemType, media)
        settingsScreenType()
        // Optional: the viewer button. Found now, before anything is written, so a miss changes nothing.
        val viewer = findViewerAnchors(itemType)
        val gallery = try {
            cameraGalleryHook()
        } catch (problem: PatchException) {
            patchLog.warning("Save Instants: ${problem.message}. The camera gallery setting is unavailable on this APK.")
            null
        }

        writeMediaBridges()
        writeImageBridges()
        writeInstantItemHook()
        addSettingsRow()
        gallery?.invoke()

        when (viewer) {
            is ViewerSearch.Found -> hookViewer(viewer.anchors, media)
            is ViewerSearch.Missing -> patchLog.warning(
                "$SAVE_INSTANTS_PATCH: ${viewer.reason}. The download button on the Instants viewer is left out; " +
                    "everything else is applied.",
            )
        }
    }
}
