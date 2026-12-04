package app.fyfix.patches.vneditor.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_VN = Compatibility(
        name = "VN",
        packageName = "com.frontrow.vlog",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x42484B,
        targets = listOf(
            // Original development target (paresh-patches).
            AppTarget(
                version = "2.12.0"
            ),
            // Verified community targets (riky-dev confirmation matrix).
            AppTarget(
                version = "2.20.0"
            ),
            AppTarget(
                version = "2.22.1"
            ),
            // Latest release line. Fingerprints match on stable facade
            // (PremiumServiceImpl) and a persistent SharedPreferences key
            // (FORCE_PRO), both of which survive R8 renaming.
            AppTarget(
                version = "2.26.2"
            ),
            // Any other version: patch away at your own risk.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
