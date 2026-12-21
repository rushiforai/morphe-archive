package app.v4n1x.patches.chargeprice.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val CHARGEPRICE_4_5_1 = "4.5.1"
    const val CHARGEPRICE_4_5_1_VERSION_CODE = "45100000"
    const val CHARGEPRICE_4_5_2 = "4.5.2"
    const val CHARGEPRICE_4_5_2_VERSION_CODE = "45200000"

    val SUPPORTED_CHARGEPRICE_VERSIONS = mapOf(
        CHARGEPRICE_4_5_1 to CHARGEPRICE_4_5_1_VERSION_CODE,
        CHARGEPRICE_4_5_2 to CHARGEPRICE_4_5_2_VERSION_CODE,
    )

    val COMPATIBILITY_CHARGEPRICE = Compatibility(
        name = "Chargeprice",
        packageName = "fr.chargeprice.app",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x007AFF,
        targets = listOf(
            AppTarget(
                version = CHARGEPRICE_4_5_1,
                versionCode = 45100000,
                minSdk = 29,
            ),
            AppTarget(
                version = CHARGEPRICE_4_5_2,
                versionCode = 45200000,
                minSdk = 32,
            ),
        ),
    )
}
