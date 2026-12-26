package app.noam.patches.chesscom.puzzles

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.noam.patches.chesscom.misc.settings.settingsPatch
import app.noam.patches.chesscom.shared.Constants
import app.noam.patches.chesscom.shared.indexOfFirstOrThrow
import app.noam.patches.chesscom.shared.indexOfLast
import app.noam.patches.chesscom.shared.instructionList
import app.noam.patches.chesscom.shared.markFeaturePatched
import app.noam.patches.chesscom.shared.methodReference
import app.noam.patches.chesscom.shared.printing
import app.noam.patches.chesscom.shared.returnString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val NEXT_PUZZLE = "${Constants.EXTENSION_PACKAGE}/puzzles/NextPuzzle;"
private const val PUZZLE_SCREEN = "Lcom/chess/features/puzzles/rated/RatedPuzzlesGameActivity;"
private const val NEXT_CLICKED = "onNextClicked()V"

/** Draws the puzzle screen's buttons, Next among them. */
internal object PuzzleButtonsFingerprint : Fingerprint(strings = listOf(NEXT_CLICKED))

@Suppress("unused")
val nextPuzzlePatch = bytecodePatch(
    name = "Jump to next puzzle",
    description = "After you solve a puzzle, chess.com's or Lichess's, the next one can come by itself, as on " +
        "Lichess. Touching the screen first keeps the solved one. Switch it on in Noam's Patches.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("nextPuzzlePatched")

        // The screen's own word for a finished puzzle, solved or not: the sound it plays then.
        mutableClassDefBy(printing("PuzzleFinishedSound(isCorrect=").originalClassDef).methods
            .single { it.name == "<init>" && it.parameterTypes.joinToString("") == "Z" }
            .addInstructions(0, "invoke-static { p1 }, $NEXT_PUZZLE->onFinished(Z)V")

        // The Next button's action, which the screen itself has: the call in the reference the button gets.
        val buttons = PuzzleButtonsFingerprint.method
        val next = buttons.indexOfFirstOrThrow(description = "the Next button") {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == NEXT_CLICKED
        }
        val made = buttons.instructionList()[buttons.indexOfLast(next) { it.opcode == Opcode.NEW_INSTANCE }]
        val action = classDefBy(((made as ReferenceInstruction).reference as TypeReference).type).methods
            .single { it.name == "invoke" }.instructionList()
            .firstNotNullOfOrNull { call -> call.methodReference?.takeIf { call.opcode == Opcode.INVOKE_INTERFACE } }
            ?: throw PatchException("The Next button's action was not found")
        mutableClassDefBy(NEXT_PUZZLE).methods.first { it.name == "nextAction" }.returnString(action.name)

        mutableClassDefBy(PUZZLE_SCREEN).apply {
            methods.add(
                ImmutableMethod(
                    type, "onUserInteraction", emptyList(), "V", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(1),
                ).toMutable().apply {
                    addInstructions(
                        0,
                        """
                            invoke-super { p0 }, $superclass->onUserInteraction()V
                            invoke-static { }, $NEXT_PUZZLE->stay()V
                            return-void
                        """,
                    )
                },
            )
        }
    }
}
