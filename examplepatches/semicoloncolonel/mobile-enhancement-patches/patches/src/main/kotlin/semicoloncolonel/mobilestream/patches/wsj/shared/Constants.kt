package semicoloncolonel.mobilestream.patches.wsj.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget


object Constants {
    val COMPATIBILITY = Compatibility(
        name = "The Wall Street Journal",
        packageName = "wsj.reader_sp",
        description = "The Wall Street Journal news app.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x111111,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("15.12.0.42675"),
            AppTarget("15.13.0.44249", versionCode = 710044249),
            AppTarget("15.14.0.44975", versionCode = 710044975),
            devTarget("15.15.0.46456", versionCode = 710046456),
        )
    )
}
