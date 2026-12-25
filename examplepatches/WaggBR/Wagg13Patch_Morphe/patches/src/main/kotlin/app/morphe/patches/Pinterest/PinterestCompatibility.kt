package app.morphe.patches.pinterest

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object PinterestCompatibility {
    // Versões suportadas: 14.39.0 a 14.47.0 (conferidas no DEX).
    // O app é distribuído como APK único (Google Play / APKMirror).
    val PINTEREST = Compatibility(
        name = "Pinterest",
        packageName = "com.pinterest",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "14.39.0"),
            AppTarget(version = "14.40.0"),
            AppTarget(version = "14.41.0"),
            AppTarget(version = "14.44.0"),
            AppTarget(version = "14.45.0"),
            AppTarget(version = "14.46.0"),
            AppTarget(version = "14.47.0"),
        )
    )
}
