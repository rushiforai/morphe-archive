package app.brokenn.patches.cryptomator.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_CRYPTOMATOR = Compatibility(
        name = "Cryptomator",
        packageName = "org.cryptomator.freemium",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x49B04A,
        formFactor = FormFactor.MOBILE,
        targets = listOf(
            AppTarget(version = "3.0.0")
        )
    )
}
