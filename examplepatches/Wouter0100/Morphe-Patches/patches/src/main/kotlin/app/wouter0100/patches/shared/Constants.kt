package app.wouter0100.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_DONETICK = Compatibility(
        name = "Donetick",
        packageName = "com.donetick.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x488AFF,
        // No version pin, so tools that pick the newest listed version patch the latest release.
        // The patch only touches Capacitor classes that the app keeps unobfuscated, and fails
        // with a PatchException if they change. Tested with 1.2.81.
        targets = listOf(
            AppTarget(
                version = null,
                minSdk = 28,
            ),
        ),
    )

    val COMPATIBILITY_DAWARICH = Compatibility(
        name = "Dawarich",
        packageName = "app.dawarich.Dawarich",
        // No version pin, so tools that pick the newest listed version patch the latest release.
        // The patch finds OkHttp and react-native-webview by signatures and strings that survive
        // obfuscation, and fails with a PatchException if a fingerprint stops matching.
        // Tested with 2.8 (version code 153) and 2.9 (version code 165).
        targets = listOf(
            AppTarget(
                version = null,
                minSdk = 24,
            ),
        ),
    )
}
