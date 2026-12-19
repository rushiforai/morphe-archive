package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {

    val AMAZON_IN_COMPATIBILITY = Compatibility(
        name = "Amazon India",
        packageName = "in.amazon.mShop.android.shopping",
        appIconColor = 0xFF9900,
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "32.20.2.300", versionCode = 1243262206),
        )
    )

    val FLIPKART_COMPATIBILITY = Compatibility(
        name = "Flipkart",
        packageName = "com.flipkart.android",
        appIconColor = 0x2874F0,
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "9.16", versionCode = 3251200),
        )
    )

    val MYNTRA_COMPATIBILITY = Compatibility(
        name = "Myntra",
        packageName = "com.myntra.android",
        appIconColor = 0xFF3F6C,
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "4.2611.16", versionCode = 80110602),
        )
    )

    val MEESHO_COMPATIBILITY = Compatibility(
        name = "Meesho",
        packageName = "com.meesho.supply",
        appIconColor = 0x9F2089,
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "30.3", versionCode = 889),
        )
    )

    val PRICE_HISTORY_COMPATIBILITY = Compatibility(
        name = "Price History",
        packageName = "in.pricehistory.app",
        appIconColor = 0x6A1B9A,
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(version = "20.4.0", versionCode = 2040),
        )
    )

    /** Every app that gets ad and telemetry removal. */
    val ALL_BLOCKING_COMPATIBILITY = arrayOf(
        AMAZON_IN_COMPATIBILITY,
        FLIPKART_COMPATIBILITY,
        MYNTRA_COMPATIBILITY,
        MEESHO_COMPATIBILITY,
        PRICE_HISTORY_COMPATIBILITY,
    )
}
