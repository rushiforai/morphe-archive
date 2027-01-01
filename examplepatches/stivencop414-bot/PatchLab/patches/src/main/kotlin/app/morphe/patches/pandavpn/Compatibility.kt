package app.morphe.patches.pandavpn

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

val PANDA_VPN = Compatibility(
    name = "PandaVPN",
    packageName = "com.pandavpn.androidproxy",
    apkFileType = ApkFileType.XAPK,
    signatures = setOf(
        "a0bf2f4af5094a9addea7489c37b2302cfbcac04ac9c887ee6d38ed3a509df8a",
    ),
    targets = listOf(
        AppTarget(
            version = "10.3.1",
            versionCode = 26122301,
            minSdk = 32,
        ),
    ),
)
