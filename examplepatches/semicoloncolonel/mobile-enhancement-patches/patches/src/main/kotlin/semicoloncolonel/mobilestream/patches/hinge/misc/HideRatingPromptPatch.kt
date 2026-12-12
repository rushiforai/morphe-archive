package semicoloncolonel.mobilestream.patches.hinge.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.hinge.shared.Constants

// Hinge 10.15.0 renames Google Play's review classes and inlines
// launchReviewFlow into the listener that receives Play's review request. That
// listener logs "Launching review flow" and then does what Play's own code
// does: if the request says there is nothing to show (ReviewInfo's no-op flag),
// it takes an already finished Tasks.forResult(null); otherwise it starts
// PlayCoreDialogWrapperActivity with the review intent. The branch that skips
// the no-op path is removed, so Hinge always takes it, as when Play decides not
// to show the sheet. Hinge's success listener still runs.
//
// The listener class is shared by several unrelated callbacks (R8 merges
// lambdas and switches on a field), so only that one branch is touched.
internal object LaunchReviewFlowFingerprint : Fingerprint(
    name = "onComplete",
    parameters = listOf("Lcom/google/android/gms/tasks/Task;"),
    returnType = "V",
    strings = listOf("Launching review flow", "confirmation_intent"),
)

private const val TASKS_FOR_RESULT =
    "Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;"

@Suppress("unused")
val hideRatingPromptPatch = bytecodePatch(
    name = "Hide rating prompt",
    description = "Stops Google Play's rate-this-app sheet.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = LaunchReviewFlowFingerprint.method
        val instructions = method.instructions.toList()

        // The no-op path: if-eqz <noOp>, <launch>; const/4 vX, 0; invoke-static Tasks.forResult.
        val forResult = instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == TASKS_FOR_RESULT
        }
        if (forResult < 2 ||
            instructions[forResult - 1].opcode != Opcode.CONST_4 ||
            instructions[forResult - 2].opcode != Opcode.IF_EQZ
        ) {
            throw PatchException("Hinge's review flow no longer has the expected no-op check.")
        }
        method.removeInstruction(forResult - 2)
    }
}
