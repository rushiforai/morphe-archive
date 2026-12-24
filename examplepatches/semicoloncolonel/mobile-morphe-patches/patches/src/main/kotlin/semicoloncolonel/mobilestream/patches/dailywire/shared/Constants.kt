package semicoloncolonel.mobilestream.patches.dailywire.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "The Daily Wire",
        packageName = "com.dailywire.thedailywire",
        description = "The DailyWire+ app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC8102E,
        // Multiple public Play versions are supported so users who cannot
        // update still get patches. The patches verified on both builds.
        targets = listOf(
            AppTarget("3.5.22", versionCode = 485),
            AppTarget("3.5.23", versionCode = 486),
            AppTarget("3.5.24", versionCode = 487),
            AppTarget("3.5.25", versionCode = 489),
            devTarget("3.5.26", versionCode = 490),
            devTarget("3.6.0", versionCode = 494),
            AppTarget("3.5.21", versionCode = 484),
        ),
    )
}
