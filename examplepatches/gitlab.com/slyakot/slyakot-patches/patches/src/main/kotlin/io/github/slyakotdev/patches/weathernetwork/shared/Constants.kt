package io.github.slyakotdev.patches.weathernetwork.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_WEATHERNETWORK = Compatibility(
        name = "The Weather Network",
        packageName = "com.pelmorex.WeatherEyeAndroid",
        apkFileType = ApkFileType.XAPK,
        // Blue from the app icon.
        appIconColor = 0x169BD5,
        targets = listOf(
            // 7.18.1.11215 is the last native (non-React Native) release.
            // 8.0.0.12544 is the first React Native release with a different
            // PairIP layout and ads implementation.
            AppTarget(
                version = "7.18.1.11215",
            ),
            AppTarget(
                version = "8.0.0.12544",
            ),
        ),
    )
}
