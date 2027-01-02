/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.misc.installer

import app.morphe.patches.shared.misc.installer.installerPackageNameOptionPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.INSTALLER_PACKAGE_NAME_OPTION
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch

@Suppress("unused")
val installerPackageNameOptionPatch = installerPackageNameOptionPatch(
    title = INSTALLER_PACKAGE_NAME_OPTION.title,
    summary = INSTALLER_PACKAGE_NAME_OPTION.summary,
    block = {
        dependsOn(sharedExtensionPatch, settingsPatch)
        compatibleWith(COMPATIBILITY_YOUTUBE)
    },
    executeBlock = {
        addPreference(arrayOf("SETTINGS: INSTALLER_PACKAGE_NAME_OPTION"), INSTALLER_PACKAGE_NAME_OPTION)
    },
)
