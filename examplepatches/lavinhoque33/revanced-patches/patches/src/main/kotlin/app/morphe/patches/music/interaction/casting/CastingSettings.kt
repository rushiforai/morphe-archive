/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.patches.music.interaction.casting

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.music.utils.extension.Constants.PATCH_STATUS_CLASS_DESCRIPTOR
import app.morphe.patches.music.utils.patch.PatchList.CASTING
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.util.updatePatchStatus

internal fun BytecodePatchContext.addCastingSettings() {
    addSwitchPreference(CategoryType.PLAYER, "rvx_music_casting", "false")

    // The default applies only to fresh settings. Keep any saved Hide Cast button choice.
    updatePatchStatus(PATCH_STATUS_CLASS_DESCRIPTOR, "Casting")
    ResourceUtils.updatePatchStatus(CASTING)
}
