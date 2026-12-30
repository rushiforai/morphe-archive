package app.southstar21.patches.youtubemusic.misc.playback

import app.morphe.patcher.Fingerprint

/** YouTube Music's playback service, by the name its logs give it. */
internal object PlaybackServiceFingerprint : Fingerprint(
    strings = listOf("com/google/android/libraries/youtube/player/service/PlaybackService"),
)

/** Playback's checks of a video's player response, its first parameter, whose video id it reads first. */
internal object PlayerResponseFingerprint : Fingerprint(
    strings = listOf("Null initialPlayabilityStatus"),
    custom = { method, _ -> method.parameterTypes.size == 2 && method.parameterTypes[1] == "Ljava/lang/String;" },
)
