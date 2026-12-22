package com.nth.patches.muvizedge.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object MuvizEdgeConstants {
    val COMPATIBILITY_MUVIZ_EDGE = Compatibility(
        name = "Muviz Edge",
        packageName = "com.sparkine.muvizedge",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x262833
    )
}
