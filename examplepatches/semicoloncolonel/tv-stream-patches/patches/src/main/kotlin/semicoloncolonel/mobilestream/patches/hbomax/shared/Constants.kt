package semicoloncolonel.mobilestream.patches.hbomax.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "HBO Max",
        packageName = "com.wbd.hbomax",
        description = "The HBO Max app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x002BE7,
        targets = listOf(
            AppTarget(version = "22.0.0.36", versionCode = 1842000036, minSdk = 29),
            AppTarget("22.1.0.82", versionCode = 1842010082),
            AppTarget("22.2.0.77", versionCode = 1842020077),
        ),
        formFactor = FormFactor.TV,
    )

    // The package name the Play Store installs. Google Play delivers both the
    // phone build and the Android TV build under it (checked 2026-11-08).
    val STREAM_COMPATIBILITY = Compatibility(
        name = "HBO Max",
        packageName = "com.wbd.stream",
        description = "The HBO Max app as the Play Store installs it.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x002BE7,
        targets = listOf(
            AppTarget(version = "22.0.0.36", versionCode = 1842000036, minSdk = 29),
            AppTarget("22.1.0.82", versionCode = 1842010082),
            AppTarget("22.2.0.77", versionCode = 1842020077),
        ),
        formFactor = FormFactor.TV,
    )
}
