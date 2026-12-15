package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideSubstituteDrivingSecurityCenterIconPatch = patch(
    name = "Hide Substitute Driving Security Center Icon",
    description = "Hides the security center shortcut on the designated driving booking map.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")
    extendWith("extensions/baidumap.mpe")

    execute {
        val method = classDefBy("Lcom/baidu/mapframework/api/ComResourceApiImp;").methods.single {
            it.name == "inflate" && it.returnType == "Landroid/view/View;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I", "Landroid/view/ViewGroup;", "Z")
        }.getMutableMethod()
        val index = method.referenceIndex(
            Opcode.INVOKE_VIRTUAL,
            "Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;"
        )
        val instructions = checkNotNull(method.implementation).instructions
        val call = instructions[index].registersUsed
        check(call.size == 4 && instructions[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Unexpected component layout inflation flow"
        }
        val registers = call.joinToString(", ") { "v$it" }
        method.replaceInstruction(
            index,
            "invoke-static {$registers}, Lapp/morphe/extension/baidumap/taxi/SubstituteDrivingLayoutFilter;->inflate(Landroid/view/LayoutInflater;ILandroid/view/ViewGroup;Z)Landroid/view/View;"
        )
    }
}
