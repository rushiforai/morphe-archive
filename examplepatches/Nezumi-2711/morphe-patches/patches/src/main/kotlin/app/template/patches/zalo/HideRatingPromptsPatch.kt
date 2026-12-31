package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Hide rating prompts (issue 130). Both prompts are skipped through a branch Zalo already has, so their callers
// finish as usual.

/** Opens the Google Play review popup, unless the server switch is off: then the listener gets a "not enabled" result. */
private object InAppReviewFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("platform.inapp_review.enable")),
)

/** Runs after the stars of a call's rating message are tapped: opens RatingCallView or shows a thank-you toast. */
private object CallRatingFingerprint : Fingerprint(
    name = "invokeSuspend",
    filters = listOf(string("message_id"), string("ratingJsonType")),
)

@Suppress("unused")
val hideRatingPromptsPatch = patch(
    name = "Hide rating prompts",
    description = "Hides Zalo's app review popup and the rating screen after a call, with a switch in Nezumi's Settings.",
    default = true,
) {
    category("Ads & clutter")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.HIDE_RATING_PROMPTS)

        check(InAppReviewFingerprint.matchAll(1..1).size == 1)
        val review = InAppReviewFingerprint.method
        review.filterResultAfter(InAppReviewFingerprint.instructionMatches.first().index, "$RATING_PROMPTS->inAppReview(I)I")

        // The branch that picks the screen (action == 1) or the toast is the last one before the screen's arguments.
        check(CallRatingFingerprint.matchAll(1..1).size == 1)
        val callRating = CallRatingFingerprint.method
        val argumentIndex = CallRatingFingerprint.instructionMatches.first().index
        val branchIndex = callRating.implementation!!.instructions.take(argumentIndex).indexOfLast { it.opcode == Opcode.IF_NE }
        check(branchIndex > 0 && argumentIndex - branchIndex < 12) { "Hide rating prompts: call rating branch not found" }
        val action = callRating.getInstruction<TwoRegisterInstruction>(branchIndex).registerA
        callRating.addInstructions(branchIndex, """
            invoke-static {v$action}, $RATING_PROMPTS->callRatingAction(I)I
            move-result v$action
        """.trimIndent())

        registerHooks(PatchId.HIDE_RATING_PROMPTS, review, callRating)
        attachNezumiSettings("attachHideRatingPrompts")
    }
}
