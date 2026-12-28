package app.schweizerle.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BEEPER = Compatibility(
        name = "Beeper",
        packageName = "com.beeper.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x734EF3,
        targets = listOf(
            AppTarget(version = "4.64.0"),
        ),
    )

    val COMPATIBILITY_BEREAL = Compatibility(
        name = "BeReal",
        packageName = "com.bereal.ft",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "3.98.0"),
        ),
    )
}
