package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Exact baseline supplied for this project. Runtime fingerprints and hooks
     * must still be verified against the actual APK before any functional patch
     * is declared compatible.
     */
    val SAMSUNG_MUSIC = Compatibility(
        name = "Samsung Music",
        packageName = "com.sec.android.app.music",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x202020,
        targets = listOf(
            AppTarget(version = "16.2.46.0")
        )
    )
}
