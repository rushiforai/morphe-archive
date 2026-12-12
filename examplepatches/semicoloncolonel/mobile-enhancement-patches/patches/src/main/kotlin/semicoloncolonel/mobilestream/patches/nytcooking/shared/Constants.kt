package semicoloncolonel.mobilestream.patches.nytcooking.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "NYT Cooking",
        packageName = "com.nytimes.cooking",
        description = "The New York Times Cooking app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC80A0A,
        targets = listOf(devTarget("2.144.0", versionCode = 2413182)),
    )
}
