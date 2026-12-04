package mightymich.morphe.patches.com.phoenix.read

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object HongguoCompatibility {
    val HONGGUO = Compatibility(
        name = "Hongguo",
        packageName = "com.phoenix.read",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF4D4D,
        targets = listOf(
            AppTarget(version = "7.4.7.32"),
            AppTarget(version = "7.4.7", isExperimental = true),
            AppTarget(version = "7.4.5.69", isExperimental = true),
        ),
    )
}
