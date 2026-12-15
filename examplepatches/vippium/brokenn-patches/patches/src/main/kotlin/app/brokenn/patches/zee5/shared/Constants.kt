package app.brokenn.patches.zee5.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

val COMPATIBILITY_ZEE5 = Compatibility(
    name = "ZEE5",
    packageName = "com.graymatrix.did",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x8230C6,
    formFactor = FormFactor.MOBILE,
    targets = listOf(
        AppTarget(version = "39.64.5")
    )
)
