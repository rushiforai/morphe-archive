/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.utils.flyoutmenu

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.EXTENSION_PATH
import app.morphe.patches.youtube.utils.playbackRateBottomSheetBuilderFingerprint
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.util.addStaticFieldToExtension
import app.morphe.util.fingerprint.methodOrThrow
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_VIDEO_UTILS_CLASS_DESCRIPTOR =
    "$EXTENSION_PATH/utils/VideoUtils;"
private const val BLOCKS_CLIENT = "Lcom/google/android/libraries/blocks/runtime/BaseClient;"

val flyoutMenuHookPatch = bytecodePatch(
    description = "flyoutMenuHookPatch",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(sharedResourceIdPatch)

    execute {
        playbackRateBottomSheetBuilderFingerprint.methodOrThrow().apply {
            // The Blocks builder is not the old local list. It can show an empty sheet when
            // called directly from a shortcut without the stock menu's model.
            val needsBlocksModel = implementation!!.instructions.any {
                it.getReference<MethodReference>()?.definingClass == BLOCKS_CLIENT
            }
            if (!needsBlocksModel) {
                addStaticFieldToExtension(
                    EXTENSION_VIDEO_UTILS_CLASS_DESCRIPTOR,
                    "openNativeLegacyPlaybackSpeedMenu",
                    "playbackRateBottomSheetClass",
                    definingClass,
                    """
                        if-eqz v0, :unavailable
                        invoke-virtual {v0}, $definingClass->$name()V
                        const/4 v0, 0x1
                        return v0
                        :unavailable
                        const/4 v0, 0x0
                        return v0
                    """,
                )
            }
        }

        videoQualityBottomSheetClassFingerprint.methodOrThrow().apply {
            val smaliInstructions =
                """
                    if-eqz v0, :ignore
                    const/4 v1, 0x1
                    invoke-virtual {v0, v1}, $definingClass->$name(Z)V
                    :ignore
                    return-void
                    """

            addStaticFieldToExtension(
                EXTENSION_VIDEO_UTILS_CLASS_DESCRIPTOR,
                "showYouTubeLegacyVideoQualityFlyoutMenu",
                "videoQualityBottomSheetClass",
                definingClass,
                smaliInstructions
            )
        }
    }
}
