package app.yoga.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_YOGA = Compatibility(
        name = "Yoga for Weight Loss",
        packageName = "yogaworkout.dailyyoga.go.weightloss.loseweight",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE91E63,
        targets = listOf(
            AppTarget(version = "1.10.9"),
            AppTarget(version = "1.10.8"),
        )
    )
}
