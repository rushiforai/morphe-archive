package semicoloncolonel.mobilestream.patches.bumble.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import semicoloncolonel.mobilestream.patches.bumble.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Bumble 5.495.0 and Bumble For Friends 5.439.0 ask Google Play for the review
// sheet from the swipe screen. R8 renames Play's launchReviewFlow (Bumble:
// review/b.b(Activity, ReviewInfo); Bumble For Friends narrows the first
// parameter to its own activity class), so the shared "Hide rating prompt"
// has no call to match. Instead, Play's own implementation is changed: the one
// method in Play's review package that takes a ReviewInfo, returns a Task and
// starts PlayCoreDialogWrapperActivity now returns an already finished task, as
// Play does when it decides not to show the sheet. Every caller is covered.
//
// Off by default like every Bumble patch: the re-signed app carries the ban
// risk described in Constants.

private const val REVIEW_PACKAGE = "Lcom/google/android/play/core/review/"
private const val REVIEW_INFO = "${REVIEW_PACKAGE}ReviewInfo;"
private const val GMS_TASK = "Lcom/google/android/gms/tasks/Task;"
private const val DIALOG_ACTIVITY = "Lcom/google/android/play/core/common/PlayCoreDialogWrapperActivity;"

private fun Method.isLaunchReviewFlowImpl(): Boolean =
    returnType == GMS_TASK &&
        parameterTypes.lastOrNull()?.toString() == REVIEW_INFO &&
        implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == DIALOG_ACTIVITY
        } == true

@Suppress("unused")
val hideRatingPromptPatch = bytecodePatch(
    name = "Hide rating prompt",
    description = "Stops Google Play's rate-this-app sheet.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY, Constants.BFF_COMPATIBILITY)

    execute {
        val changed = forEachMatchingMethod(
            classFilter = { it.type.startsWith(REVIEW_PACKAGE) },
            methodFilter = { it.isLaunchReviewFlowImpl() },
        ) { method ->
            method.returnEarly(
                """
                    const/4 v0, 0x0
                    invoke-static { v0 }, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)$GMS_TASK
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }
        if (changed == 0) throw PatchException("Google Play's review sheet code was not found.")
    }
}
