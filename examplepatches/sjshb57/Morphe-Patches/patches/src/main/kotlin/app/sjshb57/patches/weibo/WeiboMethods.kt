package app.sjshb57.patches.weibo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.InlineSmaliCompiler
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val PREFIX = "Lcom/weico/international/"

internal fun weiboMethod(owner: String, signature: String): MutableMethod =
    mutableClassDefBy("$PREFIX$owner;").methods.single {
        "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == signature
    }

internal fun MutableMethod.referenceIndex(opcode: Opcode, reference: String): Int =
    implementation!!.instructions.indices.single {
        val instruction = implementation!!.instructions[it]
        instruction.opcode == opcode && (instruction as? ReferenceInstruction)?.reference.toString() == reference
    }

internal fun MutableMethod.referenceIndices(opcode: Opcode, reference: String): List<Int> =
    implementation!!.instructions.indices.filter {
        val instruction = implementation!!.instructions[it]
        instruction.opcode == opcode && (instruction as? ReferenceInstruction)?.reference.toString() == reference
    }

internal fun MutableMethod.requireReference(index: Int, opcode: Opcode, reference: String) {
    val instruction = implementation!!.instructions[index]
    check(instruction.opcode == opcode && (instruction as? ReferenceInstruction)?.reference.toString() == reference) {
        "Unexpected instruction in $definingClass->$name at $index"
    }
}

internal fun MutableMethod.replaceStringCall(index: Int, value: String) {
    val instruction = implementation!!.instructions[index + 1]
    check(instruction.opcode == Opcode.MOVE_RESULT_OBJECT)
    val register = (instruction as OneRegisterInstruction).registerA
    replaceInstruction(index, "const-string v$register, \"$value\"")
    removeInstruction(index + 1)
}

internal fun MutableMethod.forceGone(index: Int) {
    requireReference(index, Opcode.INVOKE_VIRTUAL, "Landroid/view/View;->setVisibility(I)V")
    val call = implementation!!.instructions[index] as FiveRegisterInstruction
    val view = call.registerC
    val visibility = call.registerD
    replaceInstruction(index, "const/16 v$visibility, 0x8")
    addInstruction(index + 1, "invoke-virtual {v$view, v$visibility}, Landroid/view/View;->setVisibility(I)V")
}

internal fun replaceWeiboBody(owner: String, signature: String, registers: Int, code: String) {
    val clazz = mutableClassDefBy("$PREFIX$owner;")
    val method = weiboMethod(owner, signature)
    check(method.implementation!!.tryBlocks.isEmpty())
    val instructions = InlineSmaliCompiler.compile(
        code,
        method.parameterTypes.joinToString(""),
        registers,
        AccessFlags.STATIC.isSet(method.accessFlags)
    )
    val replacement = MutableMethod(
        ImmutableMethod(
            method.definingClass, method.name, method.parameters, method.returnType,
            method.accessFlags, method.annotations, method.hiddenApiRestrictions,
            ImmutableMethodImplementation(registers, instructions, emptyList(), emptyList())
        )
    )
    check(clazz.methods.remove(method))
    check(clazz.methods.add(replacement))
}
