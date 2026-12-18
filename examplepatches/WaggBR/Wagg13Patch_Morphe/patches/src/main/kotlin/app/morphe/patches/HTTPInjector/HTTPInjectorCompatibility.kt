package app.morphe.patches.httpinjector

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// HTTP Injector (SSH/V2ray) VPN 6.5.0, bundle .apks (versionCode 244).
// The app is packed by SecNeo/Bangcle: the visible dex is only the wrapper shell,
// so the premium logic only exists after the packer decrypts it at runtime.
// Patches are pinned to this exact build (arm64-v8a, the ABI the device test used).
internal val HTTP_INJECTOR_COMPATIBILITY = Compatibility(
    name = "HTTP Injector",
    packageName = "com.evozi.injector",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x008577,
    targets = listOf(
        AppTarget(
            version = "6.5.0",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 244),
        ),
    ),
)
