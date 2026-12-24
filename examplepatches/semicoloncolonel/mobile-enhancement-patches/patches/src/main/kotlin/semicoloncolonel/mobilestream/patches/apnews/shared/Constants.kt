package semicoloncolonel.mobilestream.patches.apnews.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "AP News",
        packageName = "mnn.Android",
        description = "The AP News app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE11B22,
        targets = listOf(
            AppTarget("6.32.1 PROD", versionCode = 10464),
            AppTarget("6.33 PROD", versionCode = 10475),
            devTarget("6.34 PROD", versionCode = 10480),
            AppTarget("6.32 PROD", versionCode = 10459),
            // No version code: predates the version code rule.
            AppTarget("6.31.2 PROD"),
        )
    )
}
