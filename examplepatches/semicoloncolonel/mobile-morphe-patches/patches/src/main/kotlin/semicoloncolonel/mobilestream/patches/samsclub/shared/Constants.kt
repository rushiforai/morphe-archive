package semicoloncolonel.mobilestream.patches.samsclub.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Sam's Club",
        packageName = "com.rfi.sams.android",
        description = "The Sam's Club shopping app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0067A0,
        targets = listOf(
            AppTarget("26.11.50", versionCode = 26115048, minSdk = 28),
            devTarget("26.12.10", versionCode = 26121020, minSdk = 28),
            devTarget("26.12.20", versionCode = 26122035),
        )
    )
}
