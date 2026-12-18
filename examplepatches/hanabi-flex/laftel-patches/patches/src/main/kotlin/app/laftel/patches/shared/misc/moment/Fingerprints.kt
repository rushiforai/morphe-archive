package app.laftel.patches.shared.misc.moment

import app.morphe.patcher.Fingerprint

/** First-party Expo view of short clips (moment editor preview, feed, loop). Not obfuscated. */
internal const val LAFTEL_CLIP_VIEW = "Lnet/laftel/player/LaftelClipView;"

/** `LaftelClipView(Context, AppContext)`: the view's only constructor. */
internal object LaftelClipViewConstructorFingerprint : Fingerprint(
    definingClass = LAFTEL_CLIP_VIEW,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lexpo/modules/kotlin/AppContext;"),
)

/**
 * `LaftelClipView.seekTo(ms: Double)`: the seek that JS `ref.seekTo(ms)` reaches (Expo view
 * function). Kotlin `internal`, hence the module suffix in the name.
 */
internal object LaftelClipViewSeekToFingerprint : Fingerprint(
    definingClass = LAFTEL_CLIP_VIEW,
    name = "seekTo\$laftel_team_laftel_player_release",
    returnType = "V",
    parameters = listOf("D"),
)

/**
 * `LaftelClipView.setPaused(value: Boolean)`: the `paused` prop. The moment editor sets it from
 * its playback state (`status.type !== "playing"`), so false after a seek means JS's seek settled.
 */
internal object LaftelClipViewSetPausedFingerprint : Fingerprint(
    definingClass = LAFTEL_CLIP_VIEW,
    name = "setPaused\$laftel_team_laftel_player_release",
    returnType = "V",
    parameters = listOf("Z"),
)
