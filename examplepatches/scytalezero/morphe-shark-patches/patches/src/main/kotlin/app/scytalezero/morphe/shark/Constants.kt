package app.scytalezero.morphe.shark

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val SHARKCLEAN = Compatibility(
        name = "SharkClean",
        packageName = "com.sharkninja.shark",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x6C4CA0,
        targets = listOf(
            AppTarget(
                version = "6.32.0",
                isExperimental = false,
            ),
        ),
    )
}
