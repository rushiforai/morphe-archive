package app.laftel.patches.interaction.bookmark

import app.laftel.patches.shared.misc.player.LAFTEL_PLAYER_VIEW
import app.morphe.patcher.Fingerprint

/** First-party record that JS passes to the player for each episode load (not obfuscated). */
internal const val PLAYBACK_SOURCE = "Lnet/laftel/player/PlaybackSource;"

/**
 * `LaftelPlayerView.setSource(next: PlaybackSource?)`: JS sets the episode to play; null clears it.
 * Kotlin `internal`, hence the module suffix in the name.
 */
internal object LaftelPlayerViewSetSourceFingerprint : Fingerprint(
    definingClass = LAFTEL_PLAYER_VIEW,
    name = "setSource\$laftel_team_laftel_player_release",
    returnType = "V",
    parameters = listOf(PLAYBACK_SOURCE),
)

/** `PlaybackSource.getItemId()`: the Kotlin property getter (the id of the item JS loads). */
internal object PlaybackSourceGetItemIdFingerprint : Fingerprint(
    definingClass = PLAYBACK_SOURCE,
    name = "getItemId",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/** `PlaybackSource.getContentId()`: the Kotlin property getter (nullable). */
internal object PlaybackSourceGetContentIdFingerprint : Fingerprint(
    definingClass = PLAYBACK_SOURCE,
    name = "getContentId",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
