package app.morphe.patches.linkex

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_LINKEX =
        Compatibility(
            name = "Linkex",
            packageName = "com.disk.linkex.and",
            apkFileType = ApkFileType.APK,
            targets =
                listOf(
                    AppTarget(
                        version = "2.11.0",
                    ),
                ),
        )
}
