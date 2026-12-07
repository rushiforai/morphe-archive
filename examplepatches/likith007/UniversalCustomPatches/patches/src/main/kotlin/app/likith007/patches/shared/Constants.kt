package app.likith007.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

val COMPATIBILITY_BIZOM_NEXT = Compatibility(
    name = "Bizom Next",
    packageName = "co.bizom.apps",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1E88E5,
    targets = listOf(
        AppTarget(version = "3.0.47.010"),
    ),
)
