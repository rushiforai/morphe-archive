package app.drikpanchang.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_DRIKPANCHANG = Compatibility(
        name = "Hindu Calendar - Drik Panchang",
        packageName = "com.drikp.core",
        apkFileType = ApkFileType.XAPK,
        // App theme_blue_primary (#454478); adaptive icon background is white.
        appIconColor = 0x454478,
        signatures = setOf(
            "c220127d4bd508d1fbdeb2b6e0c57776a12e4ffbe9ef9030e93bd808f8f9bb11"
        ),
        targets = listOf(
            AppTarget(
                version = "2.6.7",
                minSdk = 32
            )
        )
    )
}
