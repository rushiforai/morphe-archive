package app.kaveet.patches.ring.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_RING = Compatibility(
        name = "Ring",
        packageName = "com.ringapp",
        // APKMirror ships Ring as an APKM bundle.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1898D4,
        targets = listOf(
            // Version the patches are developed and tested against.
            AppTarget(version = "3.120.0")
        )
    )
}
