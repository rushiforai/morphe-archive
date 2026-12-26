package semicoloncolonel.mobilestream.patches.foxone.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Fox One",
        packageName = "com.fox.foxone",
        description = "The Fox One app. Needs the Pairip license-check patch to run once re-signed.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x030B1A,
        targets = listOf(
            AppTarget("1.20.0"),
            AppTarget("1.21.0", versionCode = 520261111),
            AppTarget("1.22.0", versionCode = 520261120),
            AppTarget("1.23.0", versionCode = 520261209),
        ),
        formFactor = FormFactor.TV,
    )
}
