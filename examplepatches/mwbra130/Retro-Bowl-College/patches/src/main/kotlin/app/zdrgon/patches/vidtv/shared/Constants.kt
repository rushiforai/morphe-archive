package app.zdrgon.patches.vidtv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_VID_TV = Compatibility(
        name = "Vid TV",
        packageName = "com.abdelmoataztrans.app",

        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0052FF,
        targets = listOf(
            AppTarget(version = "2.0"),
        ),
    )
}
