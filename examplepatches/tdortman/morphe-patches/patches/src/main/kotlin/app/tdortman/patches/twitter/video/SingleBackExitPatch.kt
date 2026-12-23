package app.tdortman.patches.twitter.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.tdortman.patches.twitter.COMPATIBILITY_TWITTER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

/**
 * The composable of the video viewer that registers a BackHandler, which is enabled while the
 * viewer is in landscape or its overlay is hidden. That handler only rotates back to portrait and
 * shows the overlay again, so closing the viewer takes a second back gesture.
 */
internal object ViewerOverlayBackHandlerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Landroidx/compose/runtime/Composer;",
        "I",
    ),
    filters = listOf(
        fieldAccess(name = "HORIZONTAL"),
        fieldAccess(name = "VISIBLE"),
        // BackHandler(enabled, onBack), with the Compose compiler parameters.
        methodCall(
            parameters = listOf(
                "I",
                "I",
                "Landroidx/compose/runtime/Composer;",
                "Lkotlin/jvm/functions/Function0;",
                "Z",
            ),
            returnType = "V",
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)

@Suppress("unused")
val singleBackExitPatch = patch(
    name = "Close video viewer with one back gesture",
    description = "Closes the video viewer with a single back gesture, " +
        "also when the video is in landscape or its overlay is hidden.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)

    execute {
        ViewerOverlayBackHandlerFingerprint.let {
            val backHandlerIndex = it.instructionMatches.last().index
            val enabledRegister =
                it.method.getInstruction<FiveRegisterInstruction>(backHandlerIndex).registerG

            // With the handler never enabled, the back gesture reaches the navigation stack.
            it.method.addInstruction(backHandlerIndex, "const/4 v$enabledRegister, 0x0")
        }
    }
}
