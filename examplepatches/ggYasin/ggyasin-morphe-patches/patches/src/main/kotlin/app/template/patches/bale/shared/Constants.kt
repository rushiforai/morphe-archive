package app.template.patches.bale.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

val COMPATIBILITY_BALE =
    Compatibility(
        name = "Bale",
        packageName = "ir.nasim",
        apkFileType = ApkFileType.APK,
        signatures = setOf(
            "01e57ffe9c7250e08d804c3e6bdfce097807bf5a9b30577629c9eb1b0422494c",
        ),
        targets = listOf(
            AppTarget(
                version = "10.05.08 (180792)",
                versionCode = 180792,
                minSdk = 24,
            ),
        ),
    )
