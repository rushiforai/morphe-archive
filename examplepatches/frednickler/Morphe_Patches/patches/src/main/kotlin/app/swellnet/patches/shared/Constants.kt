package app.swellnet.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shared target metadata for **Swellnet** (`com.app.swellnet`).
 *
 * Swellnet is a React Native (Hermes) app that manages Swellnet Pro entitlements via
 * RevenueCat (`com.revenuecat.purchases.*` + `RNPurchasesModule`).
 * Because all hooks target RevenueCat's public Java/Kotlin bridge signatures (no native `.so`
 * offsets), updating for new Swellnet versions usually only requires updating [TARGET_VERSION]
 * and verifying that RevenueCat's method parameter lists haven't changed.
 *
 * See `apps/swellnet/README.md` for full update instructions.
 */
object Constants {
    const val PACKAGE_NAME = "com.app.swellnet"
    const val TARGET_VERSION = "5.3.1"

    val COMPATIBILITY_SWELLNET = Compatibility(
        name = "Swellnet",
        packageName = PACKAGE_NAME,
        // Swellnet is distributed as a multi-split XAPK bundle
        // (base APK + config.arm64_v8a.apk + config.xxhdpi.apk + locale splits).
        apkFileType = ApkFileType.XAPK,
        // Brand cyan (#57C1CC) from adaptive icon background & splash screen.
        appIconColor = 0x57C1CC,
        targets = listOf(
            AppTarget(version = TARGET_VERSION),
        ),
    )
}
