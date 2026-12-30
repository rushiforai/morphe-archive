package app.template.patches.prolauncher.search

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_PRO_LAUNCHER
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.Opcode

private const val LIST = "Ljava/util/List;"

/**
 * What the app search does by itself once its results are in: with none left it tells the screen so and
 * returns, with one left it opens that app. Match indices: 2 = the return of the first part, 3 = the start
 * of the second.
 */
internal object SearchResultsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "I", "Z", "Z", LIST),
    filters = listOf(
        string("LAUNCH"),
        methodCall(definingClass = LIST, name = "isEmpty"),
        opcode(Opcode.RETURN_VOID),
        opcode(Opcode.IF_NE, location = MatchAfterImmediately()),
        methodCall(definingClass = LIST, name = "size", location = MatchAfterImmediately()),
    ),
)

/** The part for one result is never reached. Enter and a tap open an app through another method. */
@Suppress("unused")
val disableSearchAutoLaunchPatch = bytecodePatch(
    name = "Disable search auto-launch",
    description = "Search no longer opens the last app left by itself. Tap it or press Enter to open it.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PRO_LAUNCHER)

    execute {
        val oneResult = SearchResultsFingerprint.instructionMatches[3].index
        SearchResultsFingerprint.method.addInstructionsAtControlFlowLabelChecked(oneResult, "return-void")
    }
}
