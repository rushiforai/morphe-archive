package app.jofslash.patches.steam.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.valvesoftware.android.steam.community"

    /** SHA-1 of Valve's signing certificate. */
    const val SIGNATURE = "0571306fea7202b10cf6c41b614bf5809211745d"

    val COMPATIBILITY_STEAM = Compatibility(
        name = "Steam",
        packageName = PACKAGE_NAME,
        appIconColor = 0x171A21,
        targets = listOf(
            AppTarget(version = "3.10.14"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
