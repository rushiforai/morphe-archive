package semicoloncolonel.mobilestream.patches.nytcooking.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "NYT Cooking",
        packageName = "com.nytimes.cooking",
        description = "The New York Times Cooking app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC80A0A,
        targets = listOf(AppTarget("2.144.0", versionCode = 2413182)),
    )
}
