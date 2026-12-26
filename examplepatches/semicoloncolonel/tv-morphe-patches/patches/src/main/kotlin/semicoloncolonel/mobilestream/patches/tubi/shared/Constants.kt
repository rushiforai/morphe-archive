package semicoloncolonel.mobilestream.patches.tubi.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Tubi",
        packageName = "com.tubitv",
        description = "The Tubi app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE9181C,
        targets = listOf(
            AppTarget("10.44.5001", versionCode = 1067),
            AppTarget("10.46.5000", versionCode = 1069),
            AppTarget("10.48.5000", versionCode = 1073),
            AppTarget("10.49.5000", versionCode = 1077),
            AppTarget("10.50.5001", versionCode = 1081),
        ),
        formFactor = FormFactor.TV,
    )
}
