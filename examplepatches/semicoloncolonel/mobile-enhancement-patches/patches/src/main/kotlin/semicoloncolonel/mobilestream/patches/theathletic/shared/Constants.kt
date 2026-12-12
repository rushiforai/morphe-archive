package semicoloncolonel.mobilestream.patches.theathletic.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "The Athletic",
        packageName = "com.theathletic",
        description = "The Athletic sports news app from The New York Times.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x181818,
        targets = listOf(devTarget("13.160.0", versionCode = 33626696), devTarget("13.161.0", versionCode = 33626742)),
    )
}
