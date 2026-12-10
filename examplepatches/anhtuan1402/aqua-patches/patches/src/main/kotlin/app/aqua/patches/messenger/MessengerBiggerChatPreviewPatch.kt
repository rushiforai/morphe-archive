package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object InboxPreviewOnCreateViewFingerprint : Fingerprint(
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
            definingClass = "Landroid/widget/LinearLayout;",
            name = "<init>",
            parameters = listOf("Landroid/content/Context;"),
        ),
        methodCall(
            definingClass = "Landroid/widget/FrameLayout\$LayoutParams;",
            name = "<init>",
            parameters = listOf("I", "I"),
        ),
    ),
)

@Suppress("unused")
val messengerBiggerChatPreviewPatch = patch(
    name = "Bigger chat preview",
    description = "Expands the width and height of the Inbox long-press chat preview window for easier reading. Supports live toggling in Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachBiggerPreview")

        check(InboxPreviewOnCreateViewFingerprint.matchAll(1..1).size == 1)
        val method = InboxPreviewOnCreateViewFingerprint.method
        val insns = method.implementation!!.instructions.toList()

        // Locate LinearLayout.<init>(Context) right before maxHeight & previewHeight iput instructions.
        val linearInitIdx = insns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/widget/LinearLayout;" &&
                ref.name == "<init>" &&
                ref.parameterTypes == listOf("Landroid/content/Context;")
        }
        check(linearInitIdx >= 0 && linearInitIdx + 2 < insns.size) {
            "Could not locate LinearLayout.<init>(Context) in InboxThreadPreviewDialogFragment.onCreateView"
        }

        val ctxReg = (insns[linearInitIdx] as FiveRegisterInstruction).registerD
        val maxHeightInsn = insns[linearInitIdx + 1]
        val previewHeightInsn = insns[linearInitIdx + 2]
        check(maxHeightInsn.opcode == Opcode.IPUT && previewHeightInsn.opcode == Opcode.IPUT) {
            "Unexpected dimension store opcodes after LinearLayout.<init> in InboxThreadPreviewDialogFragment"
        }
        val maxHeightReg = (maxHeightInsn as TwoRegisterInstruction).registerA
        val previewHeightReg = (previewHeightInsn as TwoRegisterInstruction).registerA

        // Locate FrameLayout$LayoutParams.<init>(width, WRAP_CONTENT) to read width register.
        val lpInitIdx = insns.indexOfFirst { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/widget/FrameLayout\$LayoutParams;" &&
                ref.name == "<init>" &&
                ref.parameterTypes == listOf("I", "I")
        }
        check(lpInitIdx >= 0) {
            "Could not locate FrameLayout\$LayoutParams.<init>(II) in InboxThreadPreviewDialogFragment"
        }
        val widthReg = (insns[lpInitIdx] as FiveRegisterInstruction).registerD

        check(ctxReg < 16 && widthReg < 16 && previewHeightReg < 16 && maxHeightReg < 16) {
            "Register index >= 16 in InboxThreadPreviewDialogFragment.onCreateView"
        }

        // Insert right after LinearLayout.<init>(Context) (guaranteed non-branch-target, right before
        // maxHeight & previewHeight are stored and before width is passed to LayoutParams).
        method.addInstructions(
            linearInitIdx + 1,
            """
                invoke-static {v$ctxReg, v$widthReg}, $MESSENGER_CHAT_PREVIEW->adjustWidth(Landroid/content/Context;I)I
                move-result v$widthReg
                invoke-static {v$ctxReg, v$previewHeightReg}, $MESSENGER_CHAT_PREVIEW->adjustPreviewHeight(Landroid/content/Context;I)I
                move-result v$previewHeightReg
                invoke-static {v$ctxReg, v$maxHeightReg}, $MESSENGER_CHAT_PREVIEW->adjustMaxHeight(Landroid/content/Context;I)I
                move-result v$maxHeightReg
            """.trimIndent(),
        )
    }
}
