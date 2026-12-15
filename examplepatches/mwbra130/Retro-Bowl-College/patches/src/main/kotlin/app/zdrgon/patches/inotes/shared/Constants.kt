package app.zdrgon.patches.inotes.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {

    val COMPATIBILITY_INOTES = Compatibility(
        name = "iNotes",
        packageName = "com.inotes.simplenotes",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFFC400,
        targets = listOf(
            AppTarget(version = "3.8.8")
        )
    )
}
