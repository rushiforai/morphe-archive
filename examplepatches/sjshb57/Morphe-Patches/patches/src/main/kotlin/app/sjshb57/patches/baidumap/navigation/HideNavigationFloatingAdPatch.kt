package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideNavigationFloatingAdPatch = patch(
    name = "Hide Navigation Floating Ad",
    description = "Hides floating promotions on the driving route result page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Navigation")

    execute {
        val component = "Lcom/baidu/navisdk/result/ui/component/operate/OperateComponent;"
        val button = "Lcom/baidu/navisdk/ui/widget/dragbtn/DraggingButton;"
        val visibility = "Lcom/baidu/navisdk/ui/widget/BNFrameLayout;->setVisible(Z)V"
        val init = classDefBy(component).methods.single {
            it.name == "init" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val controller = checkNotNull(init.instructionsOrNull)
            .asSequence()
            .filter { it.opcode == Opcode.INVOKE_DIRECT }
            .mapNotNull { it.getReference<MethodReference>() }
            .filter { it.name == "<init>" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            .map { it.definingClass }.distinct().single()

        val view = classDefBy(controller).methods.asSequence()
            .flatMap { it.instructionsOrNull?.asSequence() ?: emptySequence() }
            .filter { it.opcode == Opcode.INVOKE_DIRECT }
            .mapNotNull { it.getReference<MethodReference>() }
            .filter {
                it.name == "<init>" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", button)
            }.map { it.definingClass }.distinct().single()

        val method = classDefBy(view).methods.single { method ->
            val strings = method.instructionsOrNull?.mapNotNull { it.getReference<StringReference>()?.string }
                ?: return@single false
            method.returnType == "V" && method.parameterTypes.isEmpty() &&
                "OperateView" in strings && " op v show is false, idss not" in strings
        }.getMutableMethod()

        val instructions = checkNotNull(method.implementation).instructions
        val index = instructions.indices.single { i ->
            val field = instructions.getOrNull(i - 3) ?: return@single false
            val nonnull = instructions.getOrNull(i - 2) as? BuilderOffsetInstruction ?: return@single false
            val flag = instructions[i]
            val zero = instructions.getOrNull(i + 1) ?: return@single false
            val branch = instructions.getOrNull(i + 2) as? BuilderOffsetInstruction ?: return@single false
            val fieldRef = field.getReference<FieldReference>()
            val flagRef = flag.getReference<FieldReference>()
            if (field.opcode != Opcode.IGET_OBJECT || fieldRef?.definingClass != view ||
                fieldRef.type != button || nonnull.opcode != Opcode.IF_NEZ ||
                nonnull.registersUsed.single() != field.registersUsed.first() ||
                nonnull.target.location.index != i ||
                instructions[i - 1].opcode != Opcode.RETURN_VOID ||
                flag.opcode != Opcode.IGET_BOOLEAN || flagRef?.definingClass != view || flagRef.type != "Z" ||
                flag.registersUsed.last() != field.registersUsed.last() ||
                zero.opcode != Opcode.CONST_4 || (zero as NarrowLiteralInstruction).narrowLiteral != 0 ||
                branch.opcode != Opcode.IF_EQZ || branch.registersUsed.single() != flag.registersUsed.first()
            ) return@single false

            val receiver = field.registersUsed.first()
            val result = flag.registersUsed.first()
            val hidden = zero.registersUsed.single()
            val target = branch.target.location.index
            val call = instructions.getOrNull(target)
            receiver != result && hidden != receiver && hidden != result &&
                call?.opcode == Opcode.INVOKE_VIRTUAL &&
                call.getReference<MethodReference>()?.toString() == visibility &&
                call.registersUsed == listOf(receiver, hidden) &&
                instructions.getOrNull(target + 1)?.opcode == Opcode.RETURN_VOID
        }
        val register = instructions[index].registersUsed.first()
        method.replaceInstruction(index, "const/4 v$register, 0x0")
    }
}
