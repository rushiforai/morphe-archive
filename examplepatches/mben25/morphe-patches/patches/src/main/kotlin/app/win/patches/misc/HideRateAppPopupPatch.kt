package app.win.patches.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.win.patches.shared.Constants.COMPATIBILITY_WIN

// Every "Do you like the win app ?" entry point (launch counter, order and coupon screens) goes
// through RateAppManager.showRateDialog, which builds and shows the AlertDialog.
private object ShowRateDialogFingerprint : Fingerprint(
    definingClass = "Lma/inwi/noor/util/RateAppManager;",
    name = "showRateDialog",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lma/inwi/noor/domain/entity/remoteConfig/PopinNotation;"),
)

@Suppress("unused")
val hideRateAppPopupPatch = bytecodePatch(
    name = "Hide Rate App Popup",
    description = "Stops the \"Do you like the win app?\" rating pop-up from showing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WIN)

    execute {
        ShowRateDialogFingerprint.method.addInstruction(0, "return-void")
    }
}
