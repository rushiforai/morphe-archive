package app.zdrgon.patches.structured.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_STRUCTURED = Compatibility(
        name = "Structured",
        packageName = "io.unorderly.structured",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xF6B1AC,
        targets = listOf(
            AppTarget(version = "4.1.0")
        )
    )
}
