package app.zdrgon.patches.bookmyshow.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BOOK_MY_SHOW = Compatibility(
        name = Strings.APP_NAME,
        packageName = "com.bt.bms",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE7384D,
        targets = listOf(AppTarget("18.3.3")),
    )

    val COMPATIBILITY_BOOK_MY_SHOW_EXPERIMENTAL = Compatibility(
        name = Strings.APP_NAME,
        packageName = "com.bt.bms",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE7384D,
        targets = listOf(AppTarget(version = "18.3.3", isExperimental = true)),
    )
}
