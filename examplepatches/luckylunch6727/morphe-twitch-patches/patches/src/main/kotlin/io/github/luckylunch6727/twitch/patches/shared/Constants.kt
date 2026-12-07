package io.github.luckylunch6727.twitch.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Only versions confirmed on a real device are listed here.
     * Add a new [AppTarget] after a version has been verified.
     */
    val COMPATIBILITY_TWITCH = Compatibility(
        name = "Twitch",
        packageName = "tv.twitch.android.app",
        // APKMirror distributes Twitch as an APKM bundle.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x9146FF,
        targets = listOf(
            AppTarget(version = "32.3.0"),
        ),
    )

    /** Package of the extension classes, as a smali type prefix. */
    const val EXTENSION_PACKAGE = "Lio/github/luckylunch6727/twitch/extension"

    const val FEATURES_CLASS = "$EXTENSION_PACKAGE/shared/Features;"
    const val THEATRE_HOOKS_CLASS = "$EXTENSION_PACKAGE/theatre/TheatreHooks;"
    const val SETTINGS_MENU_HOOK_CLASS = "$EXTENSION_PACKAGE/settings/SettingsMenuHook;"
    const val ADBLOCKER_CLASS = "$EXTENSION_PACKAGE/adblock/Adblocker;"
    const val LATENCY_GUARD_CLASS = "$EXTENSION_PACKAGE/latency/LatencyGuard;"

    /** In the package of the video player, see the class for why. */
    const val ADBLOCK_HTTP_CLIENT_CLASS = "Lcom/amazonaws/ivs/net/MorpheAdblockHttpClient;"
}
