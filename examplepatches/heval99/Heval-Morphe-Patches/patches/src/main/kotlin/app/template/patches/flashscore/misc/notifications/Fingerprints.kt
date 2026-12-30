package app.template.patches.flashscore.misc.notifications

import app.morphe.patcher.Fingerprint

/** The app's match channel for spoken alerts; its other channels are not named in the voice check. */
internal const val VOICE_CHANNEL = "livesport-sport-channel-id-tts"

// The one method that shows the app's own alerts (R8-renamed, t9.s in 26.12.2): (Context, alert data)V, checks the
// notification permission and starts the work. The seven other methods with the permission's name have other signatures.
internal object PostAlertFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L"),
    strings = listOf("android.permission.POST_NOTIFICATIONS"),
)

// Whether an alert may be spoken (R8-renamed, l4i.a in 26.12.2): (push time, spoken text)Z, looks at the voice channel.
// Its callers only use the answer to pick the voice or the normal channel.
internal object VoiceAlertFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("J", "Ljava/lang/String;"),
    strings = listOf(VOICE_CHANNEL),
)
