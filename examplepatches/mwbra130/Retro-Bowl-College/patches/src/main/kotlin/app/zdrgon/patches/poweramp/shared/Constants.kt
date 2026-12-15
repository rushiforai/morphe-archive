package app.zdrgon.patches.poweramp.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_POWERAMP = Compatibility(
        name = Strings.APP_NAME,
        packageName = "com.maxmpz.audioplayer",
        appIconColor = 0xFF6A00,
        targets = listOf(AppTarget("build-1031-bundle-play")),
    )
}
