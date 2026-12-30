package app.template.patches.camscanner.nags

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.camscanner.AddMainDialogFingerprint
import app.template.patches.camscanner.CheckRatingDialogFingerprint
import app.template.patches.camscanner.misc.signature.resignedBuildPatch
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt

private const val DIALOGS = "Lcom/intsig/camscanner/mainmenu/common/newdialogs/mainpage"

/**
 * The start-up dialogs that are left out, by class. Everything else stays, also a dialog this list does not know: privacy
 * and GDPR consent, security, frozen account, storage and notification permission, failed subscription, the login guide,
 * and the two gifts that are claimed for a purchase the user made (GpFirstPremiumGiftControl, GpWebPurchaseGiftControl).
 */
internal val NAG_DIALOGS = listOf(
    "CheckNpsControl", // survey
    "EduBenefitControl", // education offer
    "EduGroupControl", // education group
    "PdfDefGuideControl", // "make CamScanner the default PDF app"
    "CheckShowDiscountPurchaseV2Control", // discount
    "CheckExpiredVipActivityControl", // offer after Premium ended
    "CancelRenewRecallControl", // offer after a cancelled renewal
).map { "$DIALOGS/dialogcontrols/$it;" }

// The main screen hands each start-up dialog to one method, which puts it in a queue or, when it does not apply now,
// leaves it out; the queue then shows what is in it one by one. The listed dialogs are left out the same way, before they
// are asked anything, so the ones behind them still get their turn. The rating dialog has its own check, asked after
// sharing and from a "rate us" link; its "not now" answer lets both go on as they do most of the time.
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Hides start-up surveys, offers and tips, and the rating prompt.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    dependsOn(resignedBuildPatch)

    execute {
        // 1. Every listed dialog still exists and is a start-up dialog.
        NAG_DIALOGS.forEach { type ->
            val parent = classDefBy(type).superclass
            if (parent != "$DIALOGS/AbsMainDialogControl;") throw PatchException("$type is no start-up dialog any more ($parent)")
        }

        // 2. The queue: p1 is the dialog. v0 is set by the first stock instruction, so it is free here.
        val add = AddMainDialogFingerprint.method
        add.requireNoBranchTargetAt(0, "Disable nags")
        add.addInstructionsWithLabelsChecked(
            0,
            NAG_DIALOGS.joinToString("\n") { "instance-of v0, p1, $it\nif-nez v0, :heval_leave_out" } +
                "\ngoto :heval_stock\n:heval_leave_out\nreturn-void",
            ExternalLabel("heval_stock", add.getInstruction(0)),
        )

        // 3. The rating dialog.
        CheckRatingDialogFingerprint.method.returnEarly(false)
    }
}
