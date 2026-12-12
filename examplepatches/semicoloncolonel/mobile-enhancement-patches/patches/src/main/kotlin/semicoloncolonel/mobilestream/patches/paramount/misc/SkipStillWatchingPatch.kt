package semicoloncolonel.mobilestream.patches.paramount.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.paramount.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Paramount+ asks "Are you still watching?" after a stretch with no touch.
// The app config sets two timeouts, which the app stores as
// prefs_vod_stream_timeout_value and playback_live_tv_timeout.
//
// On demand, VideoPlayerActivity restarts a timer on each touch. The timer
// reads prefs_vod_stream_timeout_value and, when it fires, marks the session
// as timed out, so the prompt is shown instead of the next episode. The patch
// returns from that method once the old timer is cancelled and the flag is
// cleared, so no new timer is posted.
//
// On live TV, the player's timeout handler (R8-renamed, a2o in 17.5.0) logs
// "startLiveVodTimeOut" and schedules the prompt after
// playback_live_tv_timeout. The same method schedules the exit that follows
// an unanswered prompt. It now returns at once, so neither is scheduled.

internal object VodTimeoutTimerFingerprint : Fingerprint(
    definingClass = "Lcom/paramount/android/pplus/player/mobile/integration/ui/VideoPlayerActivity;",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("prefs_vod_stream_timeout_value"),
)

internal object LiveTimeoutTimerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("startLiveVodTimeOut"),
)

@Suppress("unused")
val skipStillWatchingPatch = bytecodePatch(
    name = "Skip Are you still watching (experimental)",
    description = "Stops Paramount+ from asking whether you are still watching. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY, Constants.INTERNATIONAL_COMPATIBILITY)

    execute {
        VodTimeoutTimerFingerprint.method.apply {
            // The method cancels the old timer, clears the timed-out flag
            // (an iput-boolean), then reads the timeout and posts the timer
            // on two branches. Returning right after the flag is cleared
            // skips both.
            val instructions = implementation!!.instructions
            val clearFlag = instructions.indexOfFirst { it.opcode == Opcode.IPUT_BOOLEAN }
            val post = instructions.indexOfFirst { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Landroid/os/Handler;" && reference.name == "postDelayed"
            }
            if (clearFlag < 0 || post < 0 || clearFlag > post) {
                throw PatchException("VOD timeout timer has an unexpected shape")
            }
            addInstruction(clearFlag + 1, "return-void")
        }

        LiveTimeoutTimerFingerprint.method.returnEarly("return-void")
    }
}
