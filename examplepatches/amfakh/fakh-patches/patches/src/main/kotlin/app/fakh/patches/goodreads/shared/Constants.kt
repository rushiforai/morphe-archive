/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.goodreads.shared

import app.fakh.patches.shared.Feature
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GOODREADS = Compatibility(
        name = "Goodreads",
        packageName = "com.goodreads",
        signatures = setOf("179724ffb65de35190befe003e521eb697ab61dedce25e46f5482b8452c53330"),
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x382110,
        targets = listOf(AppTarget(version = "2.78.0 Build 4", versionCode = 1292078004)),
    )

    val MATERIAL_YOU = Feature("fakh_material_you", "Material You", "Appearance")
    val EXPRESSIVE = Feature("fakh_material_3_expressive", "Material 3 Expressive", "Appearance")
    val CUSTOM_FONT = Feature("fakh_custom_font", "Custom font", "Appearance", description = "Uses a font file you pick for the app's text.")
}
