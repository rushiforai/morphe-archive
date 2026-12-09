package app.sjshb57.patches.qqmusic.promotions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val HEADPHONE_DIALOG = "Lcom/tencent/qqmusiclite/business/bluetooth/headphone/ExcellentHeadPhoneDialog;"

private object HeadphoneDialogViewFingerprint : Fingerprint(
    definingClass = HEADPHONE_DIALOG,
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;"
    )
)

private object HeadphoneDialogStartFingerprint : Fingerprint(
    definingClass = HEADPHONE_DIALOG,
    name = "onStart",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/fragment/app/DialogFragment;",
            name = "onStart",
            returnType = "V",
            parameters = emptyList()
        )
    )
)

@Suppress("unused")
val hideHeadphonePromotionDialogPatch = patch(
    name = "Hide Headphone Promotion Dialog",
    description = "Suppresses the Bluetooth headphone promotion dialog.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Promotions")

    execute {
        HeadphoneDialogViewFingerprint.method.returnEarly(null)

        val superCall = HeadphoneDialogStartFingerprint.instructionMatches.first()
        HeadphoneDialogStartFingerprint.method.addInstructions(
            superCall.index + 1,
            """
                invoke-virtual/range { p0 .. p0 }, $HEADPHONE_DIALOG->dismiss()V
                return-void
            """
        )
    }
}
