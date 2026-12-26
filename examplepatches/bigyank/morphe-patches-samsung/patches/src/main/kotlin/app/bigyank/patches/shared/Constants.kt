package app.bigyank.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SHEALTH = Compatibility(
        name = "Samsung Health",
        packageName = "com.sec.android.app.shealth",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1DC9A0,
        targets = listOf(
            // 2026-12 stable (version-watch issue #18); desktop-verified, device test pending
            AppTarget(version = "7.1.4.003", minSdk = 29),
            // 2026-09 stable; Knox 0x1 device-verified via v1.3.0-dev.1
            AppTarget(version = "7.00.6.011"),
            // Major redesign (APKMirror, Jun 2026)
            AppTarget(version = "7.00.0.107"),
            // Previous 6.3x stable
            AppTarget(version = "6.32.0.001"),
            // minSdk read from the APK manifest; the patcher's validator rejects
            // a target without it. Not checked for the versions above.
            AppTarget(version = "6.31.3.013", minSdk = 29),
            // Any unconfirmed build: opt-in, unverified. Nothing patches blindly:
            // a scan that finds nothing skips itself, and a Knox/login fingerprint
            // that no longer matches fails its patch loudly. When a new build is
            // verified, promote it to a concrete target above.
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Unconfirmed build — not verified to work. Try it and please report back.",
            ),
        ),
    )
}
