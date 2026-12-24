package semicoloncolonel.mobilestream.patches.scmp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "South China Morning Post",
        packageName = "com.scmp.newspulse",
        description = "The SCMP news app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x001246,
        targets = listOf(AppTarget("7.2.9", versionCode = 2000394), AppTarget("7.2.10", versionCode = 2000395), devTarget("7.2.11", versionCode = 2000396))
    )
}
