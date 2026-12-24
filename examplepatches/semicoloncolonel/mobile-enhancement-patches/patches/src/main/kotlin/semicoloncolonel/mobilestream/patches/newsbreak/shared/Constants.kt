package semicoloncolonel.mobilestream.patches.newsbreak.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "NewsBreak",
        packageName = "com.particlenews.newsbreak",
        description = "The NewsBreak local news app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xF4462A,
        targets = listOf(
            AppTarget("26.46.0", versionCode = 26460028),
            AppTarget("26.46.1", versionCode = 26460110),
            AppTarget("26.46.2", versionCode = 26460202),
            AppTarget("26.49.0", versionCode = 26490012),
            devTarget("26.50.0", versionCode = 26500029),
            devTarget("26.50.1", versionCode = 26500103),
            devTarget("26.51.0", versionCode = 26510034),
            devTarget("26.51.1", versionCode = 26510105),
            AppTarget("26.45.1", versionCode = 26450101),
            AppTarget("26.44.1", versionCode = 26440104),
        )
    )
}
