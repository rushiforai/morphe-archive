package twitchster.patches.twitch

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val EXTENSION = "extensions/twitch.mpe"
    const val TWEAKS = "Ltwitchster/extension/twitch/Tweaks;"
    const val ORIENTATION = "Ltwitchster/extension/twitch/HomeOrientation;"

    /** Declared in AndroidManifest.xml, so the name is not obfuscated. */
    const val APPLICATION = "Ltv/twitch/android/app/consumer/TwitchApplication;"

    val TWITCH = Compatibility(
        name = "Twitch",
        packageName = "tv.twitch.android.app",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x9146FF,
        targets = listOf(
            AppTarget(version = "32.0.0"),
            AppTarget(version = "31.9.0"),
            AppTarget(version = "30.7.2"),
            // The patches use no obfuscated names, so other versions are expected to work.
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
