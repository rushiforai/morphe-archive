package app.morphe.patches.adguardvpn

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val adguardVpn = Compatibility(
    name = "AdGuard VPN",
    packageName = "com.adguard.vpn",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF01002B.toInt(),
    signatures = setOf("d2a1529cdff93bef67e50259326f248f82f0e0bc8443e714eedb87a05aca2415"),
    targets = listOf(AppTarget(version = "2.17.2", versionCode = 22121001, minSdk = 28)),
)