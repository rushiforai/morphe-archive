package io.github.fitbit.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_HEALTH = Compatibility(
        name = "Health",
        packageName = "com.fitbit.FitbitMobile",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00AEEF,
        targets = listOf(
            AppTarget(
                // The fingerprint was verified against Health 5.14.1.
                version = "5.14.1.health-mobile-1104154608-1038138226",
                minSdk = 32,
            ),
        ),
    )
}
