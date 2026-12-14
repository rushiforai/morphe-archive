package app.stabmag.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shared target metadata for **Stab Premium / StabMag** (`com.maz.combo3891`).
 *
 * StabMag is built on the MAZ Systems (`core2.maz.com.core2`) native Android framework.
 * Because `core2.maz.com.core2` class and method names are unobfuscated, fingerprints target
 * `PurchaseHelper`, `BaseClass`, `GenericUtilsKt`, and `Menu` directly.
 *
 * See `apps/stabmag/README.md` for full update instructions.
 */
object Constants {
    const val PACKAGE_NAME = "com.maz.combo3891"
    const val TARGET_VERSION = "5.2"

    val COMPATIBILITY_STABMAG = Compatibility(
        name = "Stab Premium",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x111111,
        targets = listOf(
            AppTarget(version = TARGET_VERSION),
        ),
    )
}
