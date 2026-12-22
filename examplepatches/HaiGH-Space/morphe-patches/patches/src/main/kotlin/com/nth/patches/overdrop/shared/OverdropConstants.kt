package com.nth.patches.overdrop.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object OverdropConstants {
    val COMPATIBILITY_OVERDROP = Compatibility(
        name = "Overdrop - Weather & Widgets",
        packageName = "widget.dd.com.overdrop.free",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2196F3
    )
}
