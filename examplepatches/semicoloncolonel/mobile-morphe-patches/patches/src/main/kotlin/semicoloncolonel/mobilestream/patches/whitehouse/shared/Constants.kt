package semicoloncolonel.mobilestream.patches.whitehouse.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "White House",
        packageName = "gov.whitehouse.app",
        description = "The official White House app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0A2240,
        targets = listOf(
            AppTarget("47.7.11", versionCode = 154),
            AppTarget("47.7.13", versionCode = 157),
            devTarget("47.8.1", versionCode = 161),
            // No version code: predates the version code rule.
            AppTarget("47.7.8"),
        )
    )
}
