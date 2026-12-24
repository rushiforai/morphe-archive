package semicoloncolonel.mobilestream.patches.truthsocial.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Truth Social",
        packageName = "com.truthsocial.android.app",
        description = "The Truth Social phone app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x5448EE,
        targets = listOf(AppTarget("1.29.0", versionCode = 1282), devTarget("1.29.1", versionCode = 1283), AppTarget(version = "1.28.3", versionCode = 1279), AppTarget("1.28.4", versionCode = 1281)),
    )
}
