package app.patches.adm

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val ENTITLEMENT_DISABLE_ADS = "Disable Ads"

    val COMPATIBILITY = Compatibility(
        name = "Advanced Download Manager",
        packageName = "com.dv.adm",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1976D2,
        targets = listOf(AppTarget(version = "14.0.43", minSdk = 26)),
    )
}
