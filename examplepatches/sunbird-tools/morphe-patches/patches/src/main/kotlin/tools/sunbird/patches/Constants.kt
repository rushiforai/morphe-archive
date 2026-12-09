package tools.sunbird.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_DISCORD = Compatibility(
        name = "Discord",
        packageName = "com.discord",
        // Discord ships as split APKs, so the loader's host library arrives only in a bundle.
        // APKMirror serves these as .apkm.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x5865F2,
        targets = listOf(
            AppTarget(version = "356.7"),
        ),
    )
}
