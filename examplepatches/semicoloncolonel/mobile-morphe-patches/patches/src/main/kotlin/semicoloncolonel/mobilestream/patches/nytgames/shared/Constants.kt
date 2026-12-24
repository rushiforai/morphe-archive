package semicoloncolonel.mobilestream.patches.nytgames.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "NYT Games",
        packageName = "com.nytimes.crossword",
        description = "The New York Times Games app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(AppTarget("6.51.0", versionCode = 6428514), devTarget("6.52.0", versionCode = 6428639), devTarget("6.53.0", versionCode = 6428696)),
    )
}
