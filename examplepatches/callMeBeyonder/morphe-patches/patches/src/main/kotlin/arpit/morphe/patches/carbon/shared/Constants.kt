package arpit.morphe.patches.carbon.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CARBON = Compatibility(
        name = "Carbon",
        packageName = "com.joincarbon.nutrition",
        // Google Play ships Carbon as an APKS split container (base APK plus ABI,
        // density and locale splits); the base APK alone is not installable.
        apkFileType = ApkFileType.APKS_REQUIRED,
        // Navy of the Carbon monogram on the launcher icon.
        appIconColor = 0x1B1F3B,
        targets = listOf(
            AppTarget(
                // Version and versionCode of the Google Play split bundle.
                version = "2.78.6162",
                versionCode = 1633629448,
            )
        )
    )
}
