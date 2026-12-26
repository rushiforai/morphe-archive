package app.godusopp.patches.websankul.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_WEBSANKUL = Compatibility(
        name = "WebSankul Live",
        packageName = "co.nick.uzlji",
        apkFileType = ApkFileType.APK,
        formFactor = FormFactor.MOBILE,
        appIconColor = 0x1A73E8,
        targets = listOf(
            AppTarget(
                version = "3.7.10",
                minSdk = 24,
            ),
        ),
    )
}
