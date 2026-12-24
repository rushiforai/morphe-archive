package patches.sggmega

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_XWORDS = Compatibility(
    name = "I Love Crosswords",
    packageName = "com.sgg.mega",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x7E57C2, // purple
    // emptySet() = accept any signing key, so Manager lists an installed I Love Crosswords as patchable.
    signatures = emptySet(),
    targets = listOf(
        // 1.0.10 (versionCode 10) verified against the Play XAPK split set (base + arm64_v8a/en/fr/mdpi).
        // The app is R8-obfuscated into defpackage; the patches anchor on method shape where practical,
        // and the per-class names used here are the 1.0.10 (Android 16, targetSdk 37, AGP 9.2.1) mapping.
        AppTarget(
            version = "1.0.10",
            versionCode = 10,
            minSdk = 32,
        ),
    ),
)
