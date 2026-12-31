package app.ayufa.patches.twitch.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val TWITCH_EXTENSION = "extensions/twitch.mpe"
internal const val TWITCH_SETTINGS = "Lapp/ayufa/extension/twitch/TwitchSettings;"
internal const val TWITCH_TURBO_PROXY = "Lapp/ayufa/extension/twitch/TwitchTurboProxy;"
internal const val TWITCH_AD_BLOCKER = "Lapp/ayufa/extension/twitch/TwitchAdBlocker;"
internal const val TWITCH_FEATURES = "Lapp/ayufa/extension/twitch/TwitchFeatures;"
internal const val TWITCH_DROPS = "Lapp/ayufa/extension/twitch/TwitchDrops;"
internal const val TWITCH_I18N = "Lapp/ayufa/extension/twitch/TwitchI18n;"
internal const val TWITCH_HOLD_SPEED = "Lapp/ayufa/extension/twitch/TwitchHoldSpeed;"
internal const val TWITCH_RELOAD_BUTTON = "Lapp/ayufa/extension/twitch/TwitchReloadButton;"
internal const val TWITCH_STREAM_UI = "Lapp/ayufa/extension/twitch/TwitchStreamUi;"
internal const val TWITCH_CHAT_ROOM_STATE = "Lapp/ayufa/extension/twitch/TwitchChatRoomState;"
internal const val TWITCH_CHAT_HEADER_BAND = "Lapp/ayufa/extension/twitch/TwitchChatHeaderBand;"
internal const val TWITCH_SEVEN_TV = "Lapp/ayufa/extension/twitch/SevenTvEmotes;"
internal const val TWITCH_LANDING_ACTIVITY = "Ltv/twitch/android/feature/viewer/landing/ViewerLandingActivity;"

object Constants {
    val COMPATIBILITY_TWITCH = Compatibility(
        name = "Twitch",
        packageName = "tv.twitch.android.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x9146FF,
        signatures = setOf("1338f9b049893cc70b78432a177582f90bd4bc6296ea4ed35bcc7df59687ac53"),
        targets = listOf(
            AppTarget(
                version = "32.5.0",
                minSdk = 32,
            ),
        ),
    )
}
