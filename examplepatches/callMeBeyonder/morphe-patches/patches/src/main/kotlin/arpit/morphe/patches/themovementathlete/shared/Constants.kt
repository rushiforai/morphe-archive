package arpit.morphe.patches.themovementathlete.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_THEMOVEMENTATHLETE = Compatibility(
        name = "The Movement Athlete",
        packageName = "com.themovementathlete.app",
        // Google Play ships the app as a bundletool APKS split container
        // (base APK plus arm64, density and locale splits); the base APK
        // alone is not installable.
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x111111,
        signatures = setOf(
            "cd1d98ed1d4de8e3650f810324f10645c229e484dd668d64de02b9495e808464"
        ),
        targets = listOf(
            AppTarget(
                version = "1.70.64",
                versionCode = 50
            )
        )
    )
}
