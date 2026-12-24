package semicoloncolonel.mobilestream.patches.bjs.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "BJ's Wholesale Club",
        packageName = "com.brandingbrand.reactnative.and.bjs",
        description = "The BJ's Wholesale Club shopping app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xD2232A,
        targets = listOf(
            AppTarget("15.15.0", versionCode = 1615150002, minSdk = 26),
            devTarget("15.16.0", versionCode = 1615160003, minSdk = 26),
        )
    )
}
