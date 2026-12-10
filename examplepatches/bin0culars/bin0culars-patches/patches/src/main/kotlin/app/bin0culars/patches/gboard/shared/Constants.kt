package app.bin0culars.patches.gboard.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GBOARD =
        Compatibility(
            name = "Gboard",
            packageName = "com.google.android.inputmethod.latin",
            apkFileType = ApkFileType.APKM,
            appIconColor = 0x4285F4,
            targets = listOf(
                AppTarget(version = "18.8.3.1022711984-release-arm64-v8a"),
            ),
        )
}
