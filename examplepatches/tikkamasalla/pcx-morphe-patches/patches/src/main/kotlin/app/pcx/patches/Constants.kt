package app.pcx.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    /** PC Express (Loblaw): versionCode 580; the manifest's versionName really is "26.9.11 (580)". */
    val COMPATIBILITY_PCX = Compatibility(
        name = "PC Express",
        packageName = "pc.express.grocery.pickup",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFFFFF,
        targets = listOf(AppTarget(version = "26.9.11 (580)")),
    )
}
