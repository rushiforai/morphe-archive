/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the atvTools patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 2.0.0 build 66.
 */

package dev.hyzor.patches.atvtools.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** `dev.vodik7.atvtools.App`: the Application subclass the billing helper is built with. */
    const val APP = "Ldev/vodik7/atvtools/App;"

    /** The premium upsell activity; `Unlock Premium` finishes it as soon as it starts. */
    const val PREMIUM_ACTIVITY = "Ldev/vodik7/atvtools/PremiumActivity;"

    /** `toString()` literal of the Play Billing `Purchase` model; anchors the Purchase class. */
    const val PURCHASE_JSON_PREFIX = "Purchase. Json: "

    val ATVTOOLS = Compatibility(
        name = "atvTools",
        packageName = "dev.vodik7.atvtools",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2F2F2F,

        // The tested artifact is the plain universal 2.0.0 APK (versionCode 66, all four ABIs).
        targets = listOf(
            AppTarget(version = "2.0.0", versionCode = 66, minSdk = 26),
        ),
    )
}
