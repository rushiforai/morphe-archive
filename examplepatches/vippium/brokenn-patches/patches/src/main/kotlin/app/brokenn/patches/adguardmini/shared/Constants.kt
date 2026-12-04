package app.brokenn.patches.adguardmini.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_ADGUARD_MINI = Compatibility(
        name = "AdGuard Mini",
        packageName = "com.adguard.android.contentblocker",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x68BC71,
        formFactor = FormFactor.MOBILE,
        targets = listOf(
            AppTarget(version = "3.1.1")
        )
    )
}
