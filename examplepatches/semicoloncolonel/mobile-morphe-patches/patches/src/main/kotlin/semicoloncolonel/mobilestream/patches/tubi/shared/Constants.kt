package semicoloncolonel.mobilestream.patches.tubi.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Tubi",
        packageName = "com.tubitv",
        description = "The Tubi app for phones.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE9181C,
        targets = listOf(
            AppTarget("10.44.1", versionCode = 1063),
            AppTarget("10.44.3", versionCode = 1066),
            AppTarget("10.46.0", versionCode = 1068),
            AppTarget("10.46.1", versionCode = 1070),
            AppTarget("10.48.0", versionCode = 1072),
            devTarget("10.49.1", versionCode = 1076),
            devTarget("10.50.1", versionCode = 1079),
        )
    )

    // Skip "Are you still watching?" and Auto-skip were built against 10.48.0
    // and checked on it only.
    val PLAYER_FEATURES_COMPATIBILITY = Compatibility(
        name = "Tubi",
        packageName = "com.tubitv",
        description = "The Tubi app for phones.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE9181C,
        targets = listOf(AppTarget("10.48.0", versionCode = 1072, minSdk = 32)),
    )
}
