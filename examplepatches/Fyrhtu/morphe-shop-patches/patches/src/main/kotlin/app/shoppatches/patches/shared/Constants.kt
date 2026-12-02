package app.shoppatches.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shop is published as a split bundle. Uptodown ships that bundle as an XAPK,
 * which is the file type these patches were developed against.
 */
val SHOP_COMPATIBILITY = Compatibility(
    name = "Shop",
    packageName = "com.shopify.arrive",
    apkFileType = ApkFileType.XAPK,
    // Shop's bag icon sits on a near-black tile.
    appIconColor = 0x1A1A1A,
    targets = listOf(
        AppTarget(
            version = "3.21.0",
            minSdk = 29,
        ),
    ),
)
