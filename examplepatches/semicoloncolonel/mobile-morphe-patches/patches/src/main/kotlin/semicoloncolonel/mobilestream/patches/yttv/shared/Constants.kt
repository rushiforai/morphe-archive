package semicoloncolonel.mobilestream.patches.yttv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    const val PACKAGE_NAME = "com.google.android.apps.youtube.unplugged"

    val COMPATIBILITY = Compatibility(
        name = "YouTube TV",
        packageName = PACKAGE_NAME,
        description = "The phone app, not the Android TV app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF0000,
        targets = listOf(
            AppTarget("10.49.0", versionCode = 210490010),
            devTarget("10.50.3", versionCode = 210500310),
            // No version code: predates the version code rule.
            AppTarget("10.46.0"),
            AppTarget("10.47.0", versionCode = 210470010),
            // No version code: predates the version code rule.
            AppTarget("10.45.0"),
            // No version code: predates the version code rule.
            AppTarget("10.44.0"),
        )
    )
}
