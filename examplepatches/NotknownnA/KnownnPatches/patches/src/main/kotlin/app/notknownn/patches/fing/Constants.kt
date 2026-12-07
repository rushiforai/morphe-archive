package app.notknownn.patches.fing

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_FING = Compatibility(
        name = "Fing",
        packageName = "com.overlook.android.fing",
        apkFileType = ApkFileType.APKS,
        // Fing's Material accent color, accent100 = #1a6aff.
        appIconColor = 0x1A6AFF,
        targets = listOf(
            AppTarget(
                version = "12.13.6",
                minSdk = 32
            )
        )
    )
}
