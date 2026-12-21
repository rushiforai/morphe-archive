package app.template.patches.tv2nyheder.misc.video

import app.morphe.patcher.Fingerprint

// PlayerConfiguration is a Kotlin data class (R8-renamed, 2026.12.1: Lho9;). Its toString prefix and
// labels are stable; the labels give the field order of the primary constructor:
// (articleUrl, isMuted, isAutoPlay, isFullScreen, isMuteOnly, isFullScreenOnly).
internal const val PLAYER_CONFIGURATION_PREFIX = "PlayerConfiguration(articleUrl="
internal val PLAYER_CONFIGURATION_LABELS =
    listOf(", isMuted=", ", isAutoPlay=", ", isFullScreen=")

internal val PlayerConfigurationClass = Fingerprint(
    strings = listOf(PLAYER_CONFIGURATION_PREFIX),
)

/** The primary constructor; the `$default` constructor and the static default instance both call it. */
internal val PlayerConfigurationConstructor = Fingerprint(
    classFingerprint = PlayerConfigurationClass,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z", "Z", "Z", "Z", "Z"),
)
