package app.surfline.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shared target metadata for **Surfline** (`com.surfline.android`).
 *
 * Surfline is a native Kotlin/Android app that manages Premium / Premium Plus entitlements
 * through its internal `EntitlementsManager` (`sl_premium_plus`, `com.surfline.android`).
 * Because the fingerprint matches unobfuscated entitlement strings rather than R8-obfuscated
 * class names, updating for new Surfline releases usually only requires bumping [TARGET_VERSION].
 *
 * See `apps/surfline/README.md` for full update instructions.
 */
object Constants {
    const val PACKAGE_NAME = "com.surfline.android"
    const val TARGET_VERSION = "13.3.2"

    val COMPATIBILITY_SURFLINE = Compatibility(
        name = "Surfline",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0077B6,
        targets = listOf(
            AppTarget(version = TARGET_VERSION),
        ),
    )
}
