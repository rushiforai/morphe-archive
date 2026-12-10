/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/Constants.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget compatibility metadata

package app.zaxor.patches.locket.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_GOLD_APPEARANCE = "Gold & Appearance"
    const val CATEGORY_CAMERA_MEDIA = "Camera & Media"
    const val CATEGORY_FEED_PRIVACY = "Feed & Privacy"
    const val CATEGORY_SYSTEM_TOOLS = "Widgets & Tools"

    val COMPATIBILITY_LOCKET = Compatibility(
        name = "Locket Widget",
        packageName = "com.locket.Locket",
        description = "Share live photos from your best friends right to your home screen.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFB000,
        formFactor = FormFactor.MOBILE,
        targets = listOf(
            AppTarget(version = "1.247.3", minSdk = 27),
            AppTarget(version = null, isExperimental = true, minSdk = 27),
        ),
    )
}
