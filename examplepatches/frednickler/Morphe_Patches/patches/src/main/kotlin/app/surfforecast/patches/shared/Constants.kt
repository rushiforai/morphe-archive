package app.surfforecast.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shared target metadata for **Surf-Forecast** (`com.snowfore.surfforecast.com`).
 *
 * Surf-Forecast is a React Native (Hermes) app that manages Pro subscriptions and ad-free
 * entitlements via RevenueCat (`com.revenuecat.purchases.*` + `RNPurchasesModule`).
 * Because all hooks target RevenueCat's public Java/Kotlin bridge signatures (no native `.so`
 * offsets), updating for new versions usually only requires updating [TARGET_VERSION].
 *
 * See `apps/surfforecast/README.md` for full update instructions.
 */
object Constants {
    const val PACKAGE_NAME = "com.snowfore.surfforecast.com"
    const val TARGET_VERSION = "3.0.2"

    val COMPATIBILITY_SURF_FORECAST = Compatibility(
        name = "Surf-Forecast",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(version = TARGET_VERSION),
        ),
    )
}
