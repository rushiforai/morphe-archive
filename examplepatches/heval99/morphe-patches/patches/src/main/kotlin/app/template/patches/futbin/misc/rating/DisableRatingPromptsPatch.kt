package app.template.patches.futbin.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FUTBIN
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val GLOBAL_ACTIVITY = "Lcom/futbin/mvp/activity/GlobalActivity;"

/** Asks Play for the rating sheet when it is due (after 10 starts, then every 30 days). */
internal object RequestReviewFingerprint : Fingerprint(
    definingClass = GLOBAL_ACTIVITY,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = "Lcom/google/android/gms/tasks/Task;", name = "addOnCompleteListener")),
)

// 2026-12-26, 27.20: the only place that asks for a review; the start counter it also keeps is read nowhere else.
@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_FUTBIN)

    execute {
        // Play's review library is renamed, but its classes still name it as their source.
        val asksForReview = RequestReviewFingerprint.method.instructions.any {
            it.opcode == Opcode.INVOKE_STATIC &&
                classDefByOrNull(((it as ReferenceInstruction).reference as MethodReference).definingClass)
                    ?.sourceFile?.startsWith("com.google.android.play:review") == true
        }
        if (!asksForReview) throw PatchException("Disable rating prompts: the method in $GLOBAL_ACTIVITY does not use the Play review library")
        RequestReviewFingerprint.method.returnEarly()
    }
}
