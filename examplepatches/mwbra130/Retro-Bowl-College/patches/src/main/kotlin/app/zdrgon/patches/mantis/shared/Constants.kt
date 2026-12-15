package app.zdrgon.patches.mantis.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MANTIS = Compatibility(
        name = Strings.APP_NAME,
        packageName = "app.mantispro.gamepad",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xC0F020,
        targets = listOf(AppTarget("3.4.9.3")),
    )
}
