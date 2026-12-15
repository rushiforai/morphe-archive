package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideStartNavigationTagPatch = patch(
    name = "Hide Start Navigation Tag",
    description = "Hides promotional tags above the start navigation button.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Navigation")

    execute {
        val owner = "Lcom/baidu/navisdk/result/ui/framework/business/navbar/B4NavBottomBar;"
        val pager = "Lcom/baidu/navisdk/ui/navtag/BNAutoScrollViewPager;"
        val methods = classDefBy(owner).methods
        val cancel = "$pager->cancelAutoScroll()V"
        val hide = methods.single {
            it.name == "hideNavTag" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val hideCalls = checkNotNull(hide.instructionsOrNull)
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .mapNotNull { it.getReference<MethodReference>() }
        check(hideCalls.any { it.toString() == cancel }) { "Unexpected navigation tag cancel method" }
        val controller = hideCalls.single {
            it.definingClass == owner && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        }
        val method = methods.single {
            it.name == controller.name && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        }.getMutableMethod()
        val instructions = checkNotNull(method.implementation).instructions
        val index = instructions.indices.single { i ->
            val field = instructions[i]
            val reference = field.getReference<FieldReference>()
            val branch = instructions.getOrNull(i + 1)
            val literal = instructions.getOrNull(i + 2)
            val call = instructions.getOrNull(i + 3)
            field.opcode == Opcode.IGET_OBJECT && reference?.definingClass == owner &&
                reference.type == pager && branch?.opcode == Opcode.IF_EQZ &&
                branch.registersUsed.single() == field.registersUsed.first() &&
                literal?.opcode == Opcode.CONST_4 &&
                (literal as NarrowLiteralInstruction).narrowLiteral == 0 &&
                call?.opcode == Opcode.INVOKE_VIRTUAL &&
                call.getReference<MethodReference>()?.toString() == "Landroid/view/View;->setVisibility(I)V" &&
                call.registersUsed == listOf(field.registersUsed.first(), literal.registersUsed.single())
        }
        val pagerField = instructions[index].getReference<FieldReference>()
        val update = methods.single {
            it.name == "updateNavTagData" && it.parameterTypes.size == 1 && it.returnType == "V"
        }.getMutableMethod()
        val scrollIndex = update.referenceIndex(Opcode.INVOKE_VIRTUAL, "$pager->startAutoScroll()V")
        val updateInstructions = checkNotNull(update.implementation).instructions
        val read = updateInstructions.getOrNull(scrollIndex - 1)
        val scrollReceiver = updateInstructions[scrollIndex].registersUsed.single()
        check(read?.opcode == Opcode.IGET_OBJECT &&
            read.getReference<FieldReference>() == pagerField &&
            read.registersUsed.first() == scrollReceiver &&
            updateInstructions.getOrNull(scrollIndex + 1)?.opcode == Opcode.RETURN_VOID) {
            "Unexpected navigation tag scrolling flow"
        }

        val register = instructions[index + 2].registersUsed.single()
        method.replaceInstruction(index + 2, "const/16 v$register, 0x8")
        update.replaceInstruction(scrollIndex, "invoke-virtual {v$scrollReceiver}, $cancel")
    }
}
