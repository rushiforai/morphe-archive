package semicoloncolonel.mobilestream.patches.cvs.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "CVS",
        packageName = "com.cvs.launchers.cvs",
        description = "The CVS Pharmacy app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xCC0000,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget(version = "26.11.30"),
            AppTarget("26.11.31", versionCode = 2611311),
            AppTarget("26.11.50", versionCode = 2611503),
            devTarget("26.12.20", versionCode = 2612201),
            // No version code: predates the version code rule.
            AppTarget("26.10.50"),
        )
    )
}
