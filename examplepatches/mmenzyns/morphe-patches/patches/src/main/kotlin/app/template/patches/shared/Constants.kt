package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ALZA = Compatibility(
        name = "Alza",
        packageName = "cz.alza.eshop",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00A651,
        targets = listOf(
            AppTarget(
                version = "2026.24.0"
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )

    // PeptIQ (com.krischase.peptiq) — React Native/Expo app, subscription handled by RevenueCat.
    // Icon color is a placeholder; adjust to the real brand color if desired.
    val COMPATIBILITY_PEPTIQ = Compatibility(
        name = "PeptIQ",
        packageName = "com.krischase.peptiq",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00FF7A59,
        targets = listOf(
            AppTarget(
                version = "1.0.88"
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}

