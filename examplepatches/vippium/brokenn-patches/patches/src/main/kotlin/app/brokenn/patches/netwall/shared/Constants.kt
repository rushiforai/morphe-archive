package app.brokenn.patches.netwall.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

val COMPATIBILITY_NETWALL = Compatibility(
    name = "NetWall",
    packageName = "com.ysy.app.firewall",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x1F8FFF,
    formFactor = FormFactor.MOBILE,
    targets = listOf(AppTarget(version = null)),
)
