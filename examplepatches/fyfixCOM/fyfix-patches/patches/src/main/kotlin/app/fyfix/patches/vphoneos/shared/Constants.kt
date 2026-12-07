package app.fyfix.patches.vphoneos.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_VPHONEOS = Compatibility(
        name = "VPhoneOS",
        packageName = "com.yoyo.snake.rush",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3858F8,
        targets = listOf(
            // Verified against the APK dissected for this bundle
            // (versionName 5.3.2 / versionCode 7187, minSdk 23, targetSdk 36).
            AppTarget(version = "5.3.2", versionCode = 7187, minSdk = 23),
            // Any other version: patch away at your own risk.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )

    /**
     * The "website version" of the same app, downloaded from vphoneos.com instead
     * of Google Play.
     *
     * It keeps the exact same code namespace (`com.vphonegaga.titan.*`), so every
     * VPhoneOS patch resolves unchanged. The difference is distribution: this build
     * is a plain APK that bundles the guest ROMs under `assets/`, while the Play
     * build fetches them through Play Asset Delivery — which is why the Play build
     * fails with `AssetPackErrorCode.INTERNAL_ERROR` (-100) on a patched install.
     */
    val COMPATIBILITY_VPHONEOS_TITAN = Compatibility(
        name = "VPhoneOS (website version)",
        packageName = "com.vphoneos.titan",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3858F8,
        signatures = setOf(
            "62bb93769262e79f40cefb3c1b17a5eba3a7a6ea292676c524d7cf8833e5563a",
        ),
        targets = listOf(
            // Verified against the website APK dissected for this bundle
            // (versionName 5.2.6 / versionCode 6956, minSdk 23, targetSdk 36,
            // v2-signed only, ROMs bundled in assets/).
            AppTarget(version = "5.2.6", versionCode = 6956, minSdk = 23),
            // Any other version: patch away at your own risk.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
