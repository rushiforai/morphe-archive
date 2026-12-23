package app.tdortman.patches.twitter.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchBeforeAnywhere
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.tdortman.patches.twitter.COMPATIBILITY_TWITTER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Constructor of the app wide sound state of videos that play inline, such as in the timeline.
 * It starts muted. The video viewer keeps its own sound state.
 */
internal object InlineSoundStateConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(definingClass = "Ljava/lang/Boolean;", name = "TRUE"),
        fieldAccess(definingClass = "Ljava/lang/Boolean;", name = "FALSE"),
        fieldAccess(name = "NotHeld"),
    ),
)

/**
 * The only method that unmutes the inline sound state. The speaker button of inline videos
 * and the volume up key call it.
 */
internal object InlineSoundStateUnmuteFingerprint : Fingerprint(
    classFingerprint = InlineSoundStateConstructorFingerprint,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "valueOf"),
    ),
)

/**
 * The composable that shows the speaker button of inline videos while its visibility state is true.
 */
internal object InlineSpeakerButtonHostFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "I",
        "Landroidx/compose/runtime/Composer;",
        "Landroidx/compose/ui/Modifier;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;",
    ),
    filters = listOf(
        // The speaker button.
        methodCall(
            parameters = listOf(
                "Lkotlin/jvm/functions/Function0;",
                "Lkotlin/jvm/functions/Function1;",
                "Landroidx/compose/runtime/Composer;",
                "I",
            ),
            returnType = "V",
        ),
        // The visibility state that decides if the button is composed.
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue",
            location = MatchBeforeAnywhere(),
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

@Suppress("unused")
val muteTimelineVideosPatch = patch(
    name = "Mute timeline videos",
    description = "Keeps videos that play inline, such as in the timeline, always muted. " +
        "Videos opened in the video viewer still play with sound.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)

    execute {
        InlineSoundStateUnmuteFingerprint.method.returnEarly()

        // The speaker button of inline videos can no longer unmute, so it is hidden.
        InlineSpeakerButtonHostFingerprint.let {
            val isVisibleMatch = it.instructionMatches.last()
            val isVisibleRegister = isVisibleMatch.getInstruction<OneRegisterInstruction>().registerA

            it.method.addInstruction(isVisibleMatch.index + 1, "const/16 v$isVisibleRegister, 0x0")
        }
    }
}
