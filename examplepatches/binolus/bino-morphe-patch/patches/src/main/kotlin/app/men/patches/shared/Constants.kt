package app.men.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MEN = Compatibility(
        name = "Lose Weight App for Men",
        packageName = "menloseweight.loseweightappformen.weightlossformen",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF5722,
        targets = listOf(
            AppTarget(version = "2.4.45"),
        ),
    )
}
