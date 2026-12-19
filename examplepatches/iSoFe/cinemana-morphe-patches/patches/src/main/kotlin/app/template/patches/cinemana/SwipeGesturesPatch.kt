package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/SwipeGestures;"

/** onScroll(MotionEvent, MotionEvent, float, float) of the player view, which the app leaves empty. */
private object PlayerViewOnScrollFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/player/CinemanaPlayerView;",
    name = "onScroll",
)

/** The player constructor asks Android for a new audio session id and stores it. */
private object AudioSessionIdFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/AudioManager;",
            name = "generateAudioSessionId",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val swipeGesturesPatch = patch(
    name = "Swipe gestures",
    description = "Swipe up and down on the right side of the player to change the volume " +
        "(up to 150%) and on the left side to change the brightness (automatic at the bottom).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    extendWith("extensions/extension.mpe")

    execute {
        PlayerViewOnScrollFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2, p3, p4}, $EXTENSION_CLASS->onScroll(Landroid/view/View;Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z
                move-result v0
                return v0
            """
        )

        // Give the extension the audio session id of the player, which volume boost needs.
        AudioSessionIdFingerprint.let {
            val moveResult = it.instructionMatches.last()
            val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

            it.method.addInstruction(
                moveResult.index + 1,
                "invoke-static {v$register}, $EXTENSION_CLASS->onAudioSessionId(I)V"
            )
        }
    }
}
