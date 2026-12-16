package app.morphe.patches.googlephotos.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.getReference
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

internal fun descriptorToClassName(descriptor: String?): String =
    when {
        descriptor == null -> ""
        descriptor.startsWith("L") && descriptor.endsWith(";") -> descriptor.substring(1, descriptor.length - 1).replace('/', '.')
        else -> descriptor
    }

internal fun Method.stringConstants(): Sequence<String> =
    instructionsOrNull?.asSequence()
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? StringReference }
        ?.map { it.string } ?: emptySequence()

internal fun Method.methodRefs(): Sequence<MethodReference> =
    instructionsOrNull?.asSequence()
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference } ?: emptySequence()

internal fun Method.fieldRefs(): Sequence<FieldReference> =
    instructionsOrNull?.asSequence()
        ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference } ?: emptySequence()

internal fun Method.referencesString(s: String): Boolean = stringConstants().any { it == s }

internal fun MutableClass.bindGetters(
    vararg bindings: Pair<String, String?>,
    strictMissingGetter: Boolean = false,
    logger: Logger? = null,
    warnUnresolved: Boolean = false,
) {
    for ((getter, value) in bindings) {
        if (value.isNullOrEmpty()) {
            if (warnUnresolved) logger?.warning("Unresolved binding for $type->$getter")
            continue
        }
        val target = methods.firstOrNull { it.name == getter }
        if (target == null) {
            if (strictMissingGetter) throw PatchException("$type missing getter: $getter")
            continue
        }
        target.returnEarly(value)
    }
}

internal fun BytecodePatchContext.findEnumField(enumType: String, enumName: String): FieldReference? {
    val insns = classDefByOrNull(enumType)?.methods?.firstOrNull { it.name == "<clinit>" }?.instructionsOrNull?.toList() ?: return null
    val strIdx = insns.indexOfFirst { it.getReference<StringReference>()?.string == enumName }
    if (strIdx == -1) return null
    for (i in strIdx + 1 until minOf(strIdx + 8, insns.size)) {
        if (insns[i].opcode == Opcode.SPUT_OBJECT) {
            val fr = insns[i].getReference<FieldReference>()
            if (fr != null && fr.definingClass == enumType && fr.type == enumType) return fr
        }
    }
    return null
}

internal fun BytecodePatchContext.extractCtorFieldOrder(classType: String, expectedParamCount: Int? = null): String? {
    val ctors = classDefByOrNull(classType)?.methods?.filter { it.name == "<init>" }.orEmpty()
    val ctor = (expectedParamCount?.let { n -> ctors.firstOrNull { it.parameterTypes.size == n } } ?: ctors.maxByOrNull { it.parameterTypes.size }) ?: return null
    val impl = ctor.implementation ?: return null
    val n = ctor.parameterTypes.size
    if (n == 0) return null
    val firstParamReg = impl.registerCount - n
    val thisReg = firstParamReg - 1
    val fields = arrayOfNulls<String>(n)
    for (ins in impl.instructions) {
        if (ins.opcode.name.startsWith("iput") && ins is TwoRegisterInstruction && ins is ReferenceInstruction) {
            val pIdx = ins.registerA - firstParamReg
            if (ins.registerB == thisReg && pIdx in 0 until n) fields[pIdx] = (ins.reference as? FieldReference)?.name
        }
    }
    return if (fields.all { !it.isNullOrEmpty() }) fields.joinToString(",") else null
}

internal fun Method.paramRegisterWords(): Int =
    (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) + parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }

internal fun invokeStaticSingle(reg: Int, methodSig: String): String =
    if (reg > 15) "invoke-static/range { v$reg .. v$reg }, $methodSig" else "invoke-static { v$reg }, $methodSig"

internal fun MutableMethod.replaceBody(smali: String) {
    for (i in (instructionsOrNull?.count() ?: 0) - 1 downTo 0) removeInstruction(i)
    addInstructions(0, smali.trimIndent())
}

internal fun BytecodePatchContext.redirectInvokeVirtual(
    method: MutableMethod,
    index: Int,
    insn: Instruction,
    targetRef: MethodReference,
): Boolean = when (insn) {
    is Instruction35c -> {
        method.replaceInstruction(index, BuilderInstruction35c(Opcode.INVOKE_STATIC, insn.registerCount, insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG, targetRef))
        true
    }
    is Instruction3rc -> {
        method.replaceInstruction(index, BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, insn.startRegister, insn.registerCount, targetRef))
        true
    }
    else -> false
}
