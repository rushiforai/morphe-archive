package app.jofslash.patches.steamchat.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.valvesoftware.android.steam.friendsui"

    /** SHA-1 of Valve's signing certificate, the same one the Steam app is signed with. */
    const val SIGNATURE = "0571306fea7202b10cf6c41b614bf5809211745d"

    val COMPATIBILITY_STEAM_CHAT = Compatibility(
        name = "Steam Chat",
        packageName = PACKAGE_NAME,
        // Valve ships one APK with every CPU type in it, not a bundle.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1F2127,
        targets = listOf(
            AppTarget(version = "1.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
