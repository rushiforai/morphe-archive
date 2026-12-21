package app.stickwarlegacy.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val STICK_WAR_PACKAGE_NAME = "com.maxgames.stickwarlegacy"
    const val STICK_WAR_VERSION_NAME = "2026.1.3480"
    const val STICK_WAR_VERSION_CODE = 2026004480

    val COMPATIBILITY_STICK_WAR = Compatibility(
        name = "Stick War: Legacy",
        packageName = STICK_WAR_PACKAGE_NAME,
        appIconColor = 0x9A6A38,
        targets = listOf(
            AppTarget(version = STICK_WAR_VERSION_NAME)
        )
    )
}
