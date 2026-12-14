package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_FREENOTES = Compatibility(
        name = "Freenotes",
        packageName = "ai.note.notepad.memo.journal.freenote",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFFFFFF,
        targets = listOf(
            AppTarget(
                version = "3.32.2"
            )
        )
    )
}
