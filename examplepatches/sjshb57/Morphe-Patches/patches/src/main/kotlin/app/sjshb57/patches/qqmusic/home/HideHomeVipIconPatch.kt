package app.sjshb57.patches.qqmusic.home

import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName

private object HomeVipIconFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/qqmusiclite/fragment/home/BaseHomeFragment;",
    name = "onCreateView",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;"
    ),
    filters = listOf(opcode(Opcode.RETURN_OBJECT))
)

@Suppress("unused")
val hideHomeVipIconPatch = patch(
    name = "Hide Home Membership Entry",
    description = "Hides the green membership entry icon on the home page.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("Home")

    execute {
        val method = HomeVipIconFingerprint.method
        val returnIndex = method.implementation!!.instructions.indexOfLast {
            it.opcode == Opcode.RETURN_OBJECT
        }
        check(returnIndex >= 0) { "Missing onCreateView return" }
        val register = method.registerName(
            (method.implementation!!.instructions[returnIndex] as OneRegisterInstruction).registerA
        )
        method.addInstructions(
            returnIndex,
            $$"""
                sget t0, Lcom/tencent/qqmusiclite/R$id;->iv_green_vip:I
                invoke-virtual { $$register, t0 }, Landroid/view/View;->findViewById(I)Landroid/view/View;
                move-result-object t0
                if-eqz t0, :skip_home_vip_icon
                const/16 t1, 0x8
                invoke-virtual { t0, t1 }, Landroid/view/View;->setVisibility(I)V
                :skip_home_vip_icon
            """
        )
    }
}
