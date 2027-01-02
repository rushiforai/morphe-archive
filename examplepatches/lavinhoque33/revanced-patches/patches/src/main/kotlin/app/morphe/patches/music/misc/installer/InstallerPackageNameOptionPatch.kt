/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.music.misc.installer

import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.patch.PatchList.INSTALLER_PACKAGE_NAME_OPTION
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.shared.misc.installer.installerPackageNameOptionPatch

@Suppress("unused")
val installerPackageNameOptionPatch = installerPackageNameOptionPatch(
    title = INSTALLER_PACKAGE_NAME_OPTION.title,
    summary = INSTALLER_PACKAGE_NAME_OPTION.summary,
    block = {
        dependsOn(sharedExtensionPatch, settingsPatch)
        compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    },
    executeBlock = {
        addSwitchPreference(CategoryType.MISC, "morphe_spoof_installer", "false")
        updatePatchStatus(INSTALLER_PACKAGE_NAME_OPTION)
    },
)
