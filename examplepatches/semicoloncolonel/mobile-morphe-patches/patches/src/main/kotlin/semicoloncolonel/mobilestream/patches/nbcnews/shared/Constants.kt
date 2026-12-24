package semicoloncolonel.mobilestream.patches.nbcnews.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "NBC News",
        packageName = "com.zumobi.msnbc",
        description = "The NBC News app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0A0A0A,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("15.0.1"),
            devTarget("15.1.1", versionCode = 1720240072),
        )
    )
}
