package app.sjshb57.patches.baidumap

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.Reference

private const val PREFIX = "Lcom/baidu/baidumaps/"

internal fun baiduMapMethod(owner: String, signature: String): MutableMethod =
    mutableClassDefBy("$PREFIX$owner;").methods.single {
        "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == signature
    }

internal fun MutableMethod.referenceIndex(opcode: Opcode, reference: String): Int {
    val instructions = checkNotNull((this as Method).instructionsOrNull)
    return instructions.withIndex().single { (_, instruction) ->
        instruction.opcode == opcode && instruction.getReference<Reference>()?.toString() == reference
    }.index
}

internal fun Method.references(reference: String): Boolean = instructionsOrNull?.any {
    it.getReference<Reference>()?.toString() == reference
} == true

internal fun List<Instruction>.referenceAt(index: Int): Reference? =
    getOrNull(index)?.getReference<Reference>()

internal fun List<BuilderInstruction>.hasBranchTargetIn(range: IntRange): Boolean = any { instruction ->
    when (instruction) {
        is BuilderOffsetInstruction -> instruction.target.location.index in range
        is BuilderSwitchPayload -> instruction.switchElements.any { it.target.location.index in range }
        else -> false
    }
}
