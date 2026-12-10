package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// InboxThreadPreviewDialogFragment.onCreateView — applies matching subtle hairline rim to preview card.
private object PreviewCardOnCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/threadlist/threaditemmenu/preview/InboxThreadPreviewDialogFragment;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setClipToOutline",
            parameters = listOf("Z"),
        ),
    ),
)

@Suppress("unused")
val messengerLiquidGlassNavBarPatch = patch(
    name = "Liquid Glass navigation bar",
    description = "Replaces Messenger's bottom tab bar with a real-time GPU Liquid Glass floating bar (AGSL refraction, color-adapting edge light, spring capsule, magnifying press droplet). Supports live toggling in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachLiquidGlass")

        // 1. Hook Messenger's MainActivity creation to attach the real-time GPU Liquid Glass bar.
        check(MessengerMainActivityOnCreateFingerprint.matchAll(1..1).size == 1)
        val mainOnCreate = MessengerMainActivityOnCreateFingerprint.method
        val glassCall = "$MESSENGER_LIQUID_GLASS->onMainActivityCreate(Landroid/app/Activity;)V"
        if (mainOnCreate.implementation!!.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == glassCall
            }
        ) {
            val retIndices = mainOnCreate.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            check(retIndices.isNotEmpty()) { "No return-void in Messenger MainActivity onCreate" }
            retIndices.asReversed().forEach { idx ->
                mainOnCreate.addInstructions(
                    idx,
                    "invoke-static/range { p0 .. p0 }, $glassCall",
                )
            }
        }

        // 2. Hook InboxThreadPreviewDialogFragment.onCreateView right after storing the preview FrameLayout.
        check(PreviewCardOnCreateViewFingerprint.matchAll(1..1).size == 1)
        val previewCreateView = PreviewCardOnCreateViewFingerprint.method
        val insns = previewCreateView.implementation!!.instructions.toList()
        val storeIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.IPUT_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type ==
                "Landroid/widget/FrameLayout;"
        }
        if (storeIdx >= 0) {
            val frameReg = (insns[storeIdx] as TwoRegisterInstruction).registerA
            val call = if (frameReg < 16) {
                "invoke-static {v$frameReg}, $MESSENGER_LIQUID_GLASS->stylePreviewCard(Landroid/view/View;)V"
            } else {
                "invoke-static/range {v$frameReg .. v$frameReg}, $MESSENGER_LIQUID_GLASS->stylePreviewCard(Landroid/view/View;)V"
            }
            previewCreateView.addInstructions(storeIdx + 1, call)
        }
    }
}
