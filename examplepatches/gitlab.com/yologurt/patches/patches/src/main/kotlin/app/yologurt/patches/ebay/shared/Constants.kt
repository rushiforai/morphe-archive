package app.yologurt.patches.ebay.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_EBAY = Compatibility(
        name = "eBay",
        packageName = "com.ebay.mobile",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0064D2,
        targets = listOf(
            AppTarget(version = "6.244.0.1"),
        )
    )
}
