/*
 * Copyright 2026 Morphe.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.layout.shortsseekbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.hasResourceId
import app.morphe.patches.shared.mapping.resourceMappingPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.SHORTS_SEEKBAR_POSITION
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn

private const val EXTENSION = "Lapp/morphe/extension/youtube/patches/shortsseekbar/ShortsSeekbarPositionPatch;"

private object InlineTimeBarWrapperOnLayoutFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/app/common/player/overlay/InlineTimeBarWrapper;",
    name = "onLayout",
    returnType = "V",
    parameters = listOf("Z", "I", "I", "I", "I")
)

@Suppress("unused")
val shortsSeekbarPositionPatch = bytecodePatch(
    SHORTS_SEEKBAR_POSITION.title,
    SHORTS_SEEKBAR_POSITION.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)
    dependsOn(resourceMappingPatch, sharedExtensionPatch, settingsPatch)

    execute {
        val layout = InlineTimeBarWrapperOnLayoutFingerprint.matchOrNull()?.method
        if (layout == null || !hasResourceId(ResourceType.ID, "reel_time_bar") ||
            !hasResourceId(ResourceType.ID, "time_bar_reference_view")
        ) {
            printWarn("Shorts seekbar position is unavailable: cannot find the native time bar or its layout anchors.")
            return@execute
        }

        layout.addInstruction(
            0,
            "invoke-static/range {p0 .. p0}, $EXTENSION->onInlineTimeBarWrapperLayout(Landroid/view/ViewGroup;)V",
        )
        addPreference(
            arrayOf("PREFERENCE_SCREEN: SHORTS", "SETTINGS: SHORTS_SEEKBAR_POSITION"),
            SHORTS_SEEKBAR_POSITION,
        )
    }
}
