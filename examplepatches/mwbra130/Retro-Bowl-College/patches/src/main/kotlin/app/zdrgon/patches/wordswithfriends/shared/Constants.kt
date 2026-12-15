package app.zdrgon.patches.wordswithfriends.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_WORDS_WITH_FRIENDS = Compatibility(
        name = "Words With Friends 2",
        packageName = "com.zynga.words3",

        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x2D9CDB,
        targets = listOf(
            AppTarget(version = "64.00.02"),
        ),
    )
}
