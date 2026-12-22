package com.nth.patches.nodemotion.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility

object NodeMotionConstants {
    val COMPATIBILITY_NODEMOTION = Compatibility(
        name = "NodeMotion",
        packageName = "com.shallwaystudio.nodemotion",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x6200EE
    )
}
