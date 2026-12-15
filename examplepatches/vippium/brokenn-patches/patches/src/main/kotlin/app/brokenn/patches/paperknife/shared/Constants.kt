package app.brokenn.patches.paperknife.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PAPERKNIFE = Compatibility(
        name = "PaperKnife Plus",
        packageName = "paperknife.plus",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2B6CB0,
        targets = listOf(
            AppTarget(version = "1.4.7")
        )
    )
}
