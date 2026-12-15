package app.zdrgon.patches.twoplayergames.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {

    val COMPATIBILITY_TWO_PLAYER_GAMES = Compatibility(
        name = "2 Player Games",
        packageName = "com.JindoBlu.TwoPlayerGamesChallenge",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x607D8B,
        targets = listOf(AppTarget("7.21.3")),
    )
}
