package semicoloncolonel.mobilestream.patches.webmd.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "WebMD",
        packageName = "com.webmd.android",
        description = "WebMD consumer health app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0072CE,
        targets = listOf(
            AppTarget("11.37.1.17194737", versionCode = 295, isExperimental = true),
        )
    )
}
