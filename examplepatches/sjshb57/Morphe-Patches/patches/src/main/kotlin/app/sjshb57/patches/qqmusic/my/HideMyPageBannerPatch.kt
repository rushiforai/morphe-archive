package app.sjshb57.patches.qqmusic.my

import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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

private object MyPageBannerFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/qqmusiclite/fragment/my/MyAdapter;",
    name = "onCreateViewHolder",
    parameters = listOf("Landroid/view/ViewGroup;", "I"),
    filters = listOf(
        fieldAccess(definingClass = $$"Lcom/tencent/qqmusiclite/R$layout;", name = "my_banner_item", type = "I", opcode = Opcode.SGET),
        methodCall(
            definingClass = "Landroid/view/LayoutInflater;",
            name = "inflate",
            returnType = "Landroid/view/View;",
            parameters = listOf("I", "Landroid/view/ViewGroup;", "Z")
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately())
    )
)

@Suppress("unused")
val hideMyPageBannerPatch = patch(
    name = "Hide My Page Ads",
    description = "Hides the promotional banner on the My page.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("My page")

    execute {
        val target = MyPageBannerFingerprint.matchAll().single()
        val match = target.instructionMatches.last()
        val register = target.method.registerName((target.method.implementation!!.instructions[match.index] as OneRegisterInstruction).registerA)
        target.method.addInstructions(
            match.index + 1,
            $$"""
                const/16 t0, 0x8
                invoke-virtual { $$register, t0 }, Landroid/view/View;->setVisibility(I)V
                new-instance t0, Landroidx/recyclerview/widget/RecyclerView$LayoutParams;
                const/16 t1, 0x0
                invoke-direct { t0, t1, t1 }, Landroidx/recyclerview/widget/RecyclerView$LayoutParams;-><init>(II)V
                invoke-virtual { $$register, t0 }, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V
            """
        )
    }
}
