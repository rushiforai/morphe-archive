package app.laftel.patches.shared.misc.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/** First-party Expo view of the episode player (not obfuscated). */
internal const val LAFTEL_PLAYER_VIEW = "Lnet/laftel/player/LaftelPlayerView;"

/** `LaftelPlayerView(Context, AppContext)`: the view's only constructor. */
internal object LaftelPlayerViewConstructorFingerprint : Fingerprint(
    definingClass = LAFTEL_PLAYER_VIEW,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lexpo/modules/kotlin/AppContext;"),
)

/**
 * `LaftelPlayerView.seekTo(positionMs: Double)`: the seek that JS `ref.seekTo(ms)` reaches.
 * Kotlin `internal`, hence the module suffix in the name.
 */
internal object LaftelPlayerViewSeekToFingerprint : Fingerprint(
    definingClass = LAFTEL_PLAYER_VIEW,
    name = "seekTo\$laftel_team_laftel_player_release",
    returnType = "V",
    parameters = listOf("D"),
)

/**
 * `LaftelPlayerView.emitProgress()`: sends `{position, duration, buffered}` to JS.
 *
 * ```
 * long duration = ((ExoPlayerImpl) player).getDuration();
 * ...
 * long position = Math.max(0, ((ExoPlayerImpl) player).<getCurrentPosition>());
 * ```
 * The Media3 player classes and most of their methods are obfuscated, so the patch copies the
 * player field read, the cast and the two calls from here instead of naming them.
 */
internal object LaftelPlayerViewEmitProgressFingerprint : Fingerprint(
    definingClass = LAFTEL_PLAYER_VIEW,
    name = "emitProgress",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        // 0: duration (the name survives R8 in this build).
        methodCall(name = "getDuration", returnType = "J", parameters = listOf()),
        // 1..5: player field, cast, current position, Math.max(0, position).
        fieldAccess(
            definingClass = LAFTEL_PLAYER_VIEW,
            name = "player",
            type = "Landroidx/media3/exoplayer/ExoPlayer;",
            opcode = Opcode.IGET_OBJECT,
        ),
        opcode(Opcode.CHECK_CAST, location = MatchAfterImmediately()),
        methodCall(returnType = "J", parameters = listOf(), location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_WIDE, location = MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/lang/Math;", name = "max", location = MatchAfterImmediately()),
    ),
)

/** First-party playback settings that JS passes to the player (not obfuscated). */
internal const val PLAYBACK_CONFIG = "Lnet/laftel/player/PlaybackConfig;"

/**
 * `LaftelPlayerView.setPlaybackConfig(next)`: `this.playbackConfig = next`, then the rate goes to
 * the player through `next.getPlaybackRate()`. Gives the field and the getter.
 */
internal object LaftelPlayerViewSetPlaybackConfigFingerprint : Fingerprint(
    definingClass = LAFTEL_PLAYER_VIEW,
    name = "setPlaybackConfig\$laftel_team_laftel_player_release",
    returnType = "V",
    parameters = listOf(PLAYBACK_CONFIG),
    filters = listOf(
        fieldAccess(
            definingClass = LAFTEL_PLAYER_VIEW,
            name = "playbackConfig",
            type = PLAYBACK_CONFIG,
            opcode = Opcode.IPUT_OBJECT,
        ),
        methodCall(definingClass = PLAYBACK_CONFIG, name = "getPlaybackRate", returnType = "D", parameters = listOf()),
    ),
)

/**
 * `PlaybackConfig.getOsMediaControls()`: the Kotlin property getter. JS sends `osMediaControls: false`
 * only for the premiere (같이보기) and live TV players; VOD episodes never send it, so the native
 * default `true` applies. Evidence: docs/analysis/findings/2026-12-19-premiere-player.md §4.
 */
internal object PlaybackConfigGetOsMediaControlsFingerprint : Fingerprint(
    definingClass = PLAYBACK_CONFIG,
    name = "getOsMediaControls",
    returnType = "Z",
    parameters = listOf(),
)

/**
 * `PlaybackConfig.getPipEnabled()`: the Kotlin property getter. Of the two players that send
 * `osMediaControls: false`, live TV sends `pipEnabled: true` and the premiere `false`.
 * Evidence: docs/analysis/findings/2026-12-30-live-quality-button.md.
 */
internal object PlaybackConfigGetPipEnabledFingerprint : Fingerprint(
    definingClass = PLAYBACK_CONFIG,
    name = "getPipEnabled",
    returnType = "Z",
    parameters = listOf(),
)

/** `PlaybackConfig.getQuality()`: the Kotlin property getter ("auto" or a height label). */
internal object PlaybackConfigGetQualityFingerprint : Fingerprint(
    definingClass = PLAYBACK_CONFIG,
    name = "getQuality",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
