package farm911tech.morphe.patches.com.lmr.lfm

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object LmrCompatibility {
    val LMR = Compatibility(
        name = "LMR - Copyleft Music",
        packageName = "com.lmr.lfm",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1DB954,
        targets = listOf(
            AppTarget(version = "6.8.8"),
        )
    )
}
