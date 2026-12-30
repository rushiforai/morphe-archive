package app.template.patches.aiscore.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_AISCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Disable nags"
internal const val RATE_EVENT = "rate_app"
internal const val UPDATE_CHECK = " checkForUpdate ..... needCheck "
internal const val UPDATE_TRY = " tryCheckForUpdate...."

// Asks Google Play for the rating dialog (fla.b); the callers only count that they asked.
internal object RequestReviewFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("requestInAppReview (%s)", RATE_EVENT),
)

// The update check (mk5.a): runs when the server's update type is 2 (required) or the last one is a day old.
internal object UpdateCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf(UPDATE_CHECK, UPDATE_TRY),
)

@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = PATCH,
    description = "Removes the rating prompt and optional update prompts.",
) {
    compatibleWith(COMPATIBILITY_AISCORE)

    execute {
        RequestReviewFingerprint.method.returnEarly()

        // "The last check is a day old" reads false, so only a required update is still looked for.
        UpdateCheckFingerprint.method.apply {
            val code = implementation!!.instructions.toList()
            val attempt = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == UPDATE_TRY }
            val due = attempt - 2
            if (due < 1 || code[due].opcode != Opcode.IF_NEZ || code[due - 1].opcode != Opcode.IF_EQ || code[due + 1].opcode != Opcode.RETURN_VOID) {
                throw PatchException("$PATCH: the check in front of the update request changed in $definingClass->$name")
            }
            requireNoBranchTargetAt(due, "$PATCH (update check)")
            addInstructionsChecked(due, "const/4 v${(code[due] as OneRegisterInstruction).registerA}, 0x0")
        }
    }
}
