package app.zdrgon.patches.setgame.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SET = Compatibility(
        name = "SET: Card Game & Brain Puzzle",
        packageName = "com.zigdonliad.Sets",

        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF0188,
        targets = listOf(
            AppTarget(version = "2.19.3"),
        ),
    )
}
