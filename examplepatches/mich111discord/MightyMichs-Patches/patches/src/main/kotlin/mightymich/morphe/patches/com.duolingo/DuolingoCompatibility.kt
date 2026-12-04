package mightymich.morphe.patches.com.duolingo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object DuolingoCompatibility {
    val DUOLINGO = Compatibility(
        name = "Duolingo",
        packageName = "com.duolingo",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x58CC02,
        targets = listOf(
            AppTarget(version = "6.106.7"),
            AppTarget(version = "6.106.0", isExperimental = true),
            AppTarget(version = "6.105.0", isExperimental = true),
        ),
    )
}
