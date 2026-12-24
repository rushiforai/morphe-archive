package com.nth.patches.tiimo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility

object TiimoConstants {
    val COMPATIBILITY_TIIMO = Compatibility(
        name = "Tiimo",
        packageName = "com.tiimo.androidappreactnative",
        apkFileType = ApkFileType.XAPK
    )
}
