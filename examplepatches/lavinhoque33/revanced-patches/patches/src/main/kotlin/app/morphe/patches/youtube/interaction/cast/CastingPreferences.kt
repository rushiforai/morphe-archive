/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.interaction.cast

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.youtube.utils.extension.Constants.PATCH_STATUS_CLASS_DESCRIPTOR
import app.morphe.patches.youtube.utils.patch.PatchList.CASTING
import app.morphe.patches.youtube.utils.settings.ResourceUtils.RVX_PREFERENCE_PATH
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.ResourceUtils.getContext
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.updatePatchStatus

context(_: BytecodePatchContext)
internal fun addCastingPreferences(
    castWithoutAds: Boolean,
    keepsCastOnVideoSelect: Boolean,
    keepsCastOnPlayerClose: Boolean,
    minimizesPlayerOnSwipe: Boolean,
) {
    // Expose the Cast entry points by default only when this patch is included.
    updatePatchStatus(PATCH_STATUS_CLASS_DESCRIPTOR, "Casting")

    addPreference(arrayOf("PREFERENCE_SCREEN: PLAYER", "SETTINGS: CASTING"), CASTING)
    if (castWithoutAds) {
        addPreference(arrayOf("SETTINGS: CAST_WITHOUT_ADS"))
    }

    val summary = when {
        keepsCastOnVideoSelect && keepsCastOnPlayerClose -> "rvx_restore_old_cast_behavior_summary"
        keepsCastOnVideoSelect -> "rvx_restore_old_cast_behavior_summary_video_select"
        keepsCastOnPlayerClose -> "rvx_restore_old_cast_behavior_summary_player_close"
        minimizesPlayerOnSwipe -> "rvx_restore_old_cast_behavior_summary_swipe"
        else -> return
    }
    addPreference(arrayOf("SETTINGS: RESTORE_OLD_CAST_BEHAVIOR"))
    getContext().document(RVX_PREFERENCE_PATH).use { document ->
        document.childNodes.findElementByAttributeValueOrThrow("android:key", "rvx_restore_old_cast_behavior")
            .setAttribute("android:summary", "@string/$summary")
    }
}
