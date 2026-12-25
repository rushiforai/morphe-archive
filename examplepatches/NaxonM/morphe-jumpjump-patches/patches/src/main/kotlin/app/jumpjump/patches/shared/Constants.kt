package app.jumpjump.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    const val PACKAGE_NAME = "app.jumpjumpvpn.jumpjumpvpn"
    const val EXTENSION_PACKAGE = "Lapp/jumpjump/extension"

    private const val APKMIRROR_365_URL =
        "https://www.apkmirror.com/apk/soon-bodywerkz/jumpjumpvpn-fast-secure-vpn/jumpjumpvpn-fast-secure-3-6-5-release/"

    val COMPATIBILITY_JUMPJUMP = Compatibility(
        name = "JumpJump VPN",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2563EB,
        targets = listOf(
            AppTarget(
                version = "3.6.5",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 365),
                minSdk = 24,
                description = "Download 3.6.5 bundle from APKMirror: $APKMIRROR_365_URL"
            ),
        )
    )

    val COMPATIBILITY_JUMPJUMP_365 = Compatibility(
        name = "JumpJump VPN",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2563EB,
        targets = listOf(
            AppTarget(
                version = "3.6.5",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 365),
                minSdk = 24,
                description = "Exact native offsets verified for JumpJump VPN 3.6.5 (arm64-v8a). Download: $APKMIRROR_365_URL"
            ),
        )
    )
}
