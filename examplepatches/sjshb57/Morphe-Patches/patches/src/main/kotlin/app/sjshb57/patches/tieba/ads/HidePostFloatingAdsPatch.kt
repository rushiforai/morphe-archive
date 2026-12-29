package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.calls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hidePostFloatingAdsPatch = patch(
    name = "Hide Post Floating Ads",
    description = "Hides post page floating ads from both page responses and cached data.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val view = "Lcom/baidu/tbadk/widget/RightFloatLayerView;"
        val renderers = classDefByStrings("ad_common").flatMap { it.methods }.filter {
            it.returnType == "V" && it.parameterTypes.size == 2 &&
                it.calls("Lcom/baidu/tbadk/widget/RightFloatLayerLottieView;") && it.calls(view)
        }
        check(renderers.map { it.definingClass }.distinct().size == 2 && renderers.size == 2) {
            "Expected two distinct post floating ad renderers"
        }
        renderers.forEach { method ->
            val render = method.getMutableMethod()
            val instructions = checkNotNull(render.implementation).instructions
            val index = instructions.indices.single { i ->
                val call = instructions[i].getReference<MethodReference>()
                call?.definingClass == view && call.returnType == "Z" && call.parameterTypes.isEmpty()
            }
            check(instructions[index].opcode == Opcode.INVOKE_STATIC &&
                instructions[index + 1].opcode == Opcode.MOVE_RESULT &&
                instructions[index + 2].opcode == Opcode.IF_NEZ &&
                instructions[index + 3].getReference<MethodReference>()?.definingClass == method.definingClass &&
                instructions[index + 4].opcode == Opcode.RETURN_VOID)
            render.removeInstructions(index, 3)
        }
    }
}
