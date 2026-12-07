package app.morphe.patches.yahoofantasy.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val YAHOO_FANTASY_PACKAGE_NAME = "com.yahoo.mobile.client.android.fantasyfootball"

    val COMPATIBILITY_YAHOO_FANTASY = Compatibility(
        name = "Yahoo Fantasy Sports",
        packageName = YAHOO_FANTASY_PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x6001D2, // Yahoo purple.
        signatures = setOf(
            "d3f1fb1b2c81e096e3f5809a503afda0cfaf56b9d39dedc656ee2660acef614c" // CN=Yahoo! mobile CA, O=Yahoo! Inc.
        ),
        targets = listOf(
            AppTarget(
                version = "12.13.1",
                minSdk = 32
            )
        )
    )
}
