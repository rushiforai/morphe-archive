/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.audible.startup

import app.fyfix.patches.audible.shared.Constants.COMPATIBILITY_AUDIBLE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val LIBRARY_SWITCH_INDEX = 1

@Suppress("unused")
val openLibraryOnLaunchPatch = patch(
    name = "Open Library on launch",
    description = "Opens the Library tab instead of Home on launch. Applies only while signed in.",
) {
    compatibleWith(COMPATIBILITY_AUDIBLE)

    execute {
        val match = NextActivityRouterFingerprint.match()
        val (lowercaseAction, _, copyUnmatchedAction, libraryAction) = match.instructionMatches

        // Lowercased action copy is used as the switch key.
        val actionRegister = lowercaseAction.getInstruction<FiveRegisterInstruction>().registerC
        val unmatchedActionIndex = copyUnmatchedAction.index
        val switchRegister = copyUnmatchedAction.getInstruction<TwoRegisterInstruction>().registerA
        val scratchRegister = libraryAction.getInstruction<OneRegisterInstruction>().registerA

        match.method.addInstructions(
            unmatchedActionIndex + 1,
            """
                const-string v$scratchRegister, "android.intent.action.MAIN"
                invoke-virtual { v$actionRegister, v$scratchRegister }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v$scratchRegister
                if-eqz v$scratchRegister, :keep_default_destination
                const/4 v$switchRegister, $LIBRARY_SWITCH_INDEX
                :keep_default_destination
                nop
            """,
        )
    }
}
