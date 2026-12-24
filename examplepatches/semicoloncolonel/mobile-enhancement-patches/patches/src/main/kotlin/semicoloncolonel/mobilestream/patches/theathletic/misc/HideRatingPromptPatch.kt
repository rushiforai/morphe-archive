package semicoloncolonel.mobilestream.patches.theathletic.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.shared.misc.returnUnitSmali
import semicoloncolonel.mobilestream.patches.theathletic.shared.Constants

private const val SOLICIT_RATING_LOG = "Attempting to solicit app rating"

// The Athletic 13.160.0 renames Google Play's review classes, so the shared
// "Hide rating prompt" has no call to match here. The main screen asks Play
// for the review sheet from one coroutine step, which logs "Attempting to
// solicit app rating" first. That step returns Unit right after it loads the
// log text, before it asks Play for anything.
//
// R8 merges many of the app's coroutine lambdas into one class with a switch
// on the lambda's id. Up to 13.161.0 the rating step stayed in its own helper
// method, but 13.162.0 inlines it into the merged class's shared
// invokeSuspend. Returning at the top of that method returned Unit from every
// merged lambda, including one whose caller expects the subscription
// library's PrivacyConfiguration, and the app crashed on launch. The return now goes in
// the rating step's own branch, which works for both shapes.
internal object SolicitRatingFingerprint : Fingerprint(
    strings = listOf(SOLICIT_RATING_LOG),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val hideRatingPromptPatch = bytecodePatch(
    name = "Hide rating prompt",
    description = "Stops Google Play's rate-this-app sheet.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val returnUnit = returnUnitSmali()
        SolicitRatingFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val logText = instructions.indexOfFirst {
                (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((it as ReferenceInstruction).reference as StringReference).string == SOLICIT_RATING_LOG
            }
            if (logText < 0) throw PatchException("Rating log text not found")
            addInstructions(logText + 1, returnUnit)
        }
    }
}
