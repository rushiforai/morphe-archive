package app.sjshb57.patches.qqmusic.my

import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode

private object VipPaymentPromptFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/qqmusiclite/ui/MyAssetsView;",
    name = "<init>",
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = $$"Lcom/tencent/qqmusiclite/R$id;", name = "dunning_container", type = "I", opcode = Opcode.SGET),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "findViewById",
            returnType = "Landroid/view/View;",
            parameters = listOf("I")
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        fieldAccess(
            definingClass = "Lcom/tencent/qqmusiclite/ui/MyAssetsView;",
            name = "mDunningViewContainer",
            type = "Landroid/widget/FrameLayout;",
            opcode = Opcode.IPUT_OBJECT
        )
    )
)

@Suppress("unused")
val hideVipPaymentPromptPatch = patch(
    name = "Hide Subscription Promotions",
    description = "Hides membership subscription and renewal prompts on the My page.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("My page")

    execute {
        val target = VipPaymentPromptFingerprint.matchAll().single()
        val match = target.instructionMatches.last()
        val register = target.method.registerName((target.method.implementation!!.instructions[match.index] as TwoRegisterInstruction).registerA)
        target.method.addInstructions(
            match.index + 1,
            """
                const/16 t0, 0x8
                invoke-virtual { $register, t0 }, Landroid/widget/FrameLayout;->setVisibility(I)V
            """
        )
    }
}
