package app.w0nderh0y.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_FLICKER_METER = Compatibility(
        name = "Flicker Meter",
        packageName = "com.contechity.flicker_meter",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(
                version = "3.6.0",
                minSdk = 24
            )
        )
    )
}
