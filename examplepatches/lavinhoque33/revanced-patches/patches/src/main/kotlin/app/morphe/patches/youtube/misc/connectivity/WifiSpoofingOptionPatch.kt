/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.misc.connectivity

import app.morphe.patches.shared.misc.connectivity.wifiSpoofingOptionPatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.WIFI_SPOOFING_OPTION
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch

@Suppress("unused")
val wifiSpoofingOptionPatch = wifiSpoofingOptionPatch(
    title = WIFI_SPOOFING_OPTION.title,
    summary = WIFI_SPOOFING_OPTION.summary,
    block = {
        dependsOn(sharedExtensionPatch, settingsPatch)
        compatibleWith(COMPATIBILITY_YOUTUBE)
    },
    executeBlock = {
        addPreference(arrayOf("SETTINGS: WIFI_SPOOFING_OPTION"), WIFI_SPOOFING_OPTION)
    },
)
