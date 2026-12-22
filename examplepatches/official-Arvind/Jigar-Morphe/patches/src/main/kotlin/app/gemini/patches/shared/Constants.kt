/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gemini.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** Google Gemini (core Robin engine inside the Google app / AGSA). */
object Constants {
    const val PACKAGE = "com.google.android.googlequicksearchbox"

    val COMPATIBILITY_GEMINI = Compatibility(
        name = "Gemini",
        packageName = PACKAGE,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        targets = listOf(
            AppTarget(version = "17.83.19.ve.arm64"),
            AppTarget(version = null, isExperimental = true),
        ),
    )

    const val CAPABILITY_ANCHOR_1 = "CAN_SEE_CANVAS_CREATE"
    const val CAPABILITY_ANCHOR_2 = "CAN_USE_SCHEDULED_ACTIONS"
    const val SETTINGS_ANCHOR_URL = "https://support.google.com/pixelphone?p=proactive_assistance"
}
