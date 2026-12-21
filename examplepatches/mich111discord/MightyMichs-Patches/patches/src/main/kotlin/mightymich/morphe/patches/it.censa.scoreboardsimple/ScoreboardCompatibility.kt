package mightymich.morphe.patches.it.censa.scoreboardsimple

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object ScoreboardCompatibility {
    val SCOREBOARD = Compatibility(
        name = "Scoreboard - Track Score",
        packageName = "it.censa.scoreboardsimple",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "2.15.0"),
        ),
        appIconColor = 0x2196F3,
    )
}
