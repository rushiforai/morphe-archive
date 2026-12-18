package app.laftel.patches.interaction.speed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * `PlaybackConfig.getPlaybackRate()`: first-party player record (JS prop `playbackConfig`).
 * Its only caller is `LaftelPlayerView.setPlaybackConfig`, which sets the player speed from it
 * (clamped to 0.25..4). Kotlin also generates `component3()` with the same body, hence the name.
 */
internal object PlaybackConfigGetPlaybackRateFingerprint : Fingerprint(
    definingClass = "Lnet/laftel/player/PlaybackConfig;",
    name = "getPlaybackRate",
    returnType = "D",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            definingClass = "Lnet/laftel/player/PlaybackConfig;",
            name = "playbackRate",
            type = "D",
            opcode = Opcode.IGET_WIDE,
        ),
        opcode(Opcode.RETURN_WIDE, location = MatchAfterImmediately()),
    ),
)

/**
 * React Native Gesture Handler: the handler factory's `setConfig(handler, config)` for
 * `LongPressGestureHandler` (one `when` branch of a shared factory method, R8 merged). Stores the
 * JS `minDuration` in the handler's long field:
 * `const-string "minDurationMs"; hasKey; … getInt; move-result; int-to-long; iput-wide`.
 * Only this branch reads "minDurationMs" (dexsearch strxref, 3.124.0). The handler reads the field
 * on each touch down, so a changed value applies from the next press.
 */
internal object LongPressGestureSetConfigFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Lcom/facebook/react/bridge/ReadableMap;"),
    filters = listOf(
        string("minDurationMs"),
        methodCall(definingClass = "Lcom/facebook/react/bridge/ReadableMap;", name = "getInt"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.INT_TO_LONG, location = MatchAfterImmediately()),
        opcode(Opcode.IPUT_WIDE, location = MatchAfterImmediately()),
    ),
)
