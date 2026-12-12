package semicoloncolonel.mobilestream.patches.businesstimes.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "The Business Times",
        packageName = "com.ps.bt",
        description = "The Business Times news app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1A1A1A,
        targets = listOf(AppTarget("8.29.0", versionCode = 22045, isExperimental = true), AppTarget("8.27.0", versionCode = 22039, isExperimental = true))
    )
}
