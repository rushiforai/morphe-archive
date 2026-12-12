package semicoloncolonel.mobilestream.patches.samsclub.shared

import app.morphe.patcher.patch.ApkFileType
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
            devTarget("26.11.50", versionCode = 26115048, minSdk = 28),
        )
    )
}
