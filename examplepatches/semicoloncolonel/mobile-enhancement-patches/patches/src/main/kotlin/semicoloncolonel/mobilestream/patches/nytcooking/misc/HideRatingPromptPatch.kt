package semicoloncolonel.mobilestream.patches.nytcooking.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import semicoloncolonel.mobilestream.patches.nytcooking.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnUnitSmali

// NYT Cooking 2.144.0 renames Google Play's review classes, so the shared
// "Hide rating prompt" has no call to match here. The app's review prompt
// manager starts Play's review flow from one suspend method. The method is
// found by its coroutine class, which keeps its name, and returns at once.
internal object LaunchPlayReviewFlowFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.parameterTypes.firstOrNull()?.toString() == "Landroid/app/Activity;" &&
            method.implementation?.instructions?.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
                    "Lcom/nytimes/cooking/features/reviewprompt/impl/RealReviewPromptManager\$launchPlayReviewFlow\$1;"
            } == true
    },
)

@Suppress("unused")
val hideRatingPromptPatch = bytecodePatch(
    name = "Hide rating prompt",
    description = "Stops Google Play's rate-this-app sheet.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        LaunchPlayReviewFlowFingerprint.method.addInstructions(0, returnUnitSmali())
    }
}
