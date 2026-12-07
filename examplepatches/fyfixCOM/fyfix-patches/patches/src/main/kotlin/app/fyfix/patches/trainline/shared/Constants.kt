package app.fyfix.patches.trainline.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_TRAINLINE = Compatibility(
        name = "Trainline",
        packageName = "com.thetrainline",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00B189,
        targets = listOf(
            AppTarget(version = "443.0.0.186294"),
            AppTarget(version = "441.0.0.185329")
        )
    )
}
