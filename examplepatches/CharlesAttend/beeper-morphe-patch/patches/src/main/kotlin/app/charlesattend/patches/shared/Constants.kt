package app.charlesattend.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BEEPER = Compatibility(
        name = "Beeper",
        packageName = "com.beeper.android",
        // APKMirror has Beeper as an APK bundle (APKM).
        apkFileType = ApkFileType.APKM,
        // Start color of the launcher icon gradient.
        appIconColor = 0x6953F2,
        targets = listOf(
            AppTarget(version = "4.63.0")
        )
    )

    val COMPATIBILITY_BEREAL = Compatibility(
        name = "BeReal",
        packageName = "com.bereal.ft",
        // APKMirror has BeReal as an APK bundle (APKM).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "3.105.1")
        )
    )
}
