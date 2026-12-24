package semicoloncolonel.mobilestream.patches.cnbc.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "CNBC",
        packageName = "com.cnbc.client",
        description = "The CNBC business news app.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x005594,
        // No version targets: apply to any build.
    )
}
