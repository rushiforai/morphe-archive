package semicoloncolonel.mobilestream.patches.cna.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "CNA",
        packageName = "com.channelnewsasia",
        description = "The CNA (Channel NewsAsia) news app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE4002B,
        targets = listOf(AppTarget("4.5.2", versionCode = 253), devTarget("4.5.3", versionCode = 254))
    )
}
