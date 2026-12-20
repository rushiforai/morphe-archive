/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gphotos.patches.camera

import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel

/**
 * Google Photos' "is this path the camera folder?" check: `(String)Z`, skips Photos' own `/mars_files/`, then
 * accepts the DCIM root, anything under it, and the Pixel camera volume. The media scanner stores its answer on every
 * item, so this one method decides what counts as camera roll (and is always backed up).
 */
private val cameraFolderCheck = Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("/mars_files/", "/dcim/"),
)

private val cameraFlag = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.dcimcamera") }
    }
}

/**
 * The one hook on the camera-folder check, shared by this patch and Removable storage: PhotosDevice.folderRule asks
 * the SD/USB rule first, then the camera-folder rule, each only when its patch is applied (its manifest flag).
 */
internal val photosFolderRuleHook = bytecodePatch {
    execute {
        val method = cameraFolderCheck.method
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, Lapp/jigar/extension/PhotosDevice;->folderRule(Ljava/lang/String;)I
                move-result v0
                if-ltz v0, :photos_rule
                return v0
            """,
            ExternalLabel("photos_rule", method.getInstruction(0)),
        )
    }
}

@Suppress("unused")
val cameraFolderPatch = resourcePatch(
    name = "Only real camera photos count as Camera",
    description = "Only DCIM/Camera counts as Camera, so screenshots and other DCIM folders become normal folders " +
        "you choose to back up.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GPHOTOS)
    category("Backup")
    dependsOn(menuPatch, cameraFlag, photosFolderRuleHook)
}
