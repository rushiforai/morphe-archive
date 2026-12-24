package semicoloncolonel.mobilestream.patches.xbox.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Xbox",
        packageName = "com.microsoft.xboxone.smartglass",
        description = "The Xbox companion app.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x107C10,
        targets = listOf(
            devTarget("2612.1.1", versionCode = 326433665),
        ),
    )
}
