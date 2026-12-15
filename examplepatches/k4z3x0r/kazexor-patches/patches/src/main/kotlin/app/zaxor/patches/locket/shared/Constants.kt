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
    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_GOLD_APPEARANCE = "01 · Gold & Appearance"
    const val CATEGORY_CAMERA_MEDIA = "02 · Camera & Media Studios"
    const val CATEGORY_FEED_PRIVACY = "03 · Feed & Privacy"
    const val CATEGORY_SYSTEM_TOOLS = "04 · Widgets, Backup & Tools"

    val COMPATIBILITY_LOCKET = Compatibility(
        name = "Locket Widget",
        packageName = "com.locket.Locket",
        description = "Share live photos from your best friends right to your home screen.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFB000,
        formFactor = FormFactor.MOBILE,
        targets = listOf(
            AppTarget(version = "2.5.0", minSdk = 32),
            AppTarget(version = "2.4.1", minSdk = 32),
            AppTarget(version = "2.2.3", minSdk = 29),
            AppTarget(version = null, isExperimental = true, minSdk = 29),
        ),
    )
}
