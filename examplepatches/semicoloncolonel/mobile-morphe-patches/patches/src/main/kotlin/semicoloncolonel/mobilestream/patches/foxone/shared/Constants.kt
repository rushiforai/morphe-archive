package semicoloncolonel.mobilestream.patches.foxone.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Fox One",
        packageName = "com.fox.foxone",
        description = "The Fox One phone app. Needs the Pairip license-check patch to run once re-signed.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x030B1A,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget(version = "1.25.1"),
            AppTarget("1.26.0", versionCode = 26110404),
            AppTarget("1.28.0", versionCode = 26111903),
            devTarget("1.29.0", versionCode = 26120302),
            AppTarget("1.24.0", versionCode = 26101302),
        )
    )
}
