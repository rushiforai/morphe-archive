package io.github.luckylunch6727.twitch.patches.chat.spoiler

import app.morphe.patcher.Fingerprint

/**
 * `MediaPlayer.Builder.build()` of the video player library (Amazon IVS).
 * Every video player of the app is created here. The library is not obfuscated.
 */
internal object MediaPlayerBuildFingerprint : Fingerprint(
    definingClass = "Lcom/amazonaws/ivs/player/MediaPlayer\$Builder;",
    name = "build",
    returnType = "Lcom/amazonaws/ivs/player/MediaPlayer;",
    parameters = listOf(),
)
