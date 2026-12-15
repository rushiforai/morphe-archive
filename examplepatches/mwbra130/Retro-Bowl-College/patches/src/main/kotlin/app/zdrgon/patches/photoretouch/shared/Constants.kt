package app.zdrgon.patches.photoretouch.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PHOTO_RETOUCH = Compatibility(
        name = "Photo Retouch",
        packageName = "photoeditor.photoretouch.removeobjects.retouch",
        apkFileType = ApkFileType.XAPK,

        appIconColor = 0x00DF8C,
        targets = listOf(
            AppTarget(version = "1.40.101")
        )
    )
}
