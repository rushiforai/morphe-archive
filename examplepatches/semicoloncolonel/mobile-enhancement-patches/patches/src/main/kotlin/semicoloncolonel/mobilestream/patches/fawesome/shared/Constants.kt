package semicoloncolonel.mobilestream.patches.fawesome.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import semicoloncolonel.mobilestream.patches.shared.misc.devTarget

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Fawesome",
        packageName = "com.future.moviesByFawesomeAndroidTV",
        description = "The Fawesome app for phones and tablets.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(AppTarget("20.8", versionCode = 200))
    )

    // Auto-skip and Respect rotation lock were built against 21.6 and checked
    // on it only.
    val PLAYER_FEATURES_COMPATIBILITY = Compatibility(
        name = "Fawesome",
        packageName = "com.future.moviesByFawesomeAndroidTV",
        description = "The Fawesome app for phones and tablets.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(devTarget("21.6", versionCode = 212)),
    )
}
