package twitchster.patches.twitch

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val EXTENSION = "extensions/twitch.mpe"
    const val TWEAKS = "Ltwitchster/extension/twitch/Tweaks;"
    const val ORIENTATION = "Ltwitchster/extension/twitch/HomeOrientation;"
    const val HOME_LAYOUT = "Ltwitchster/extension/twitch/HomeLayout;"
    const val ADS = "Ltwitchster/extension/twitch/Ads;"

    /** Declared in AndroidManifest.xml, so the name is not obfuscated. */
    const val APPLICATION = "Ltv/twitch/android/app/consumer/TwitchApplication;"

    private const val UNCONFIRMED = "The patches use no version-specific code. Not yet confirmed on a device."

    val TWITCH = Compatibility(
        name = "Twitch",
        packageName = "tv.twitch.android.app",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x9146FF,
        targets = listOf(
            AppTarget(version = "32.5.0", description = UNCONFIRMED),
            AppTarget(version = "32.4.0", description = UNCONFIRMED),
            AppTarget(version = "32.0.0", description = "Confirmed on a Pixel with Android 17."),
            AppTarget(version = "31.9.0", description = UNCONFIRMED),
            AppTarget(version = "30.7.2", description = UNCONFIRMED),
            // The patches use no obfuscated names, so other versions are expected to work.
            AppTarget(version = null, isExperimental = true),
        ),
    )

    /** For patches that look for Twitch code by its shape, which was only checked on this version. */
    val TWITCH_CHECKED = Compatibility(
        name = "Twitch",
        packageName = "tv.twitch.android.app",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x9146FF,
        targets = listOf(
            AppTarget(version = "32.5.0", description = "Checked against the app's code. Other versions may fail to patch."),
            AppTarget(version = null, isExperimental = true),
        ),
    )

    /**
     * PurpleTV, a modified Twitch 18.2.0 under its own package name. Only the patches that work on
     * the player screen are offered for it: its home screen is built differently.
     */
    val PURPLETV = Compatibility(
        name = "PurpleTV",
        packageName = "tv.orange",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x9146FF,
        targets = listOf(
            AppTarget(version = "18.2.0", description = "PurpleTV 2.4_r2. Not yet confirmed on a device."),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
