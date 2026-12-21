package app.pyflat.util

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

fun findEnumStaticField(enumString: String, enumType: String): String? {
    val clinitFingerprint = Fingerprint(
        name = "<clinit>",
        definingClass = enumType,
        strings = listOf(enumString),
    )
    val clinit = clinitFingerprint.method

    val stringIndex = clinit.indexOfFirstInstructionOrNull { instruction ->
        val ref = (instruction as? ReferenceInstruction)?.getReference()
        (ref as? StringReference)?.string == enumString
    } ?: return null

    return clinit.enumFieldDescriptorAfter(stringIndex)
}

fun injectEnumReturnByString(
    targetMethod: MutableMethod,
    enumString: String,
    enumType: String? = null
) {
    val resolvedEnumType = enumType ?: targetMethod.returnType

    val fieldRef = findEnumStaticField(enumString, resolvedEnumType)
        ?: throw PatchException("Static field for constant '$enumString' in enum '$resolvedEnumType' not found")

    targetMethod.injectEnumFieldReturn(fieldRef)
}

fun injectEnumReturnByConstants(
    classType: String,
    returnConstant: String,
    vararg enumConstants: String,
) {
    val (enumType, fieldRef) = findEnumConstant(returnConstant, enumConstants.toList())

    val targetFingerprint = Fingerprint(
        definingClass = classType,
        returnType = enumType,
    )
    val targetMethod = targetFingerprint.method

    targetMethod.injectEnumFieldReturn(fieldRef)
}

fun injectEnumFieldStoreByConstants(
    classType: String,
    storeConstant: String,
    vararg enumConstants: String,
) {
    val (enumType, fieldRef) = findEnumConstant(storeConstant, enumConstants.toList())

    val constructor = Fingerprint(
        definingClass = classType,
        name = "<init>",
        custom = { method, _ -> method.indexOfFieldStoreOrNull(enumType) != null },
    ).method

    val storeIndex = constructor.indexOfFieldStoreOrNull(enumType)!!
    val valueRegister = constructor.getInstruction<TwoRegisterInstruction>(storeIndex).registerA

    constructor.addInstruction(storeIndex, "sget-object v$valueRegister, $fieldRef")
}

private fun findEnumConstant(constant: String, enumConstants: List<String>): Pair<String, String> {
    val clinit = Fingerprint(
        name = "<clinit>",
        strings = enumConstants,
    ).method
    val enumType = clinit.definingClass

    val constStringIndex = clinit.indexOfFirstInstructionOrNull { instruction ->
        val ref = (instruction as? ReferenceInstruction)?.getReference()
        (ref as? StringReference)?.string == constant
    } ?: throw PatchException("Enum '$enumType' does not declare constant: $constant")

    val fieldRef = clinit.enumFieldDescriptorAfter(constStringIndex)
        ?: throw PatchException("Could not resolve static field for constant: $constant")

    return enumType to fieldRef
}

private fun Method.indexOfFieldStoreOrNull(fieldType: String): Int? =
    indexOfFirstInstructionOrNull { instruction ->
        instruction.opcode == Opcode.IPUT_OBJECT &&
            ((instruction as ReferenceInstruction).reference as FieldReference).type == fieldType
    }

private inline fun Method.indexOfFirstInstructionOrNull(
    startIndex: Int = 0,
    predicate: (Instruction) -> Boolean
): Int? {
    val instructions = implementation?.instructions?.toList() ?: return null
    for (i in startIndex until instructions.size) {
        if (predicate(instructions[i])) return i
    }
    return null
}

private fun Method.indexOfFirstOpcodeOrNull(startIndex: Int, opcode: Opcode): Int? =
    indexOfFirstInstructionOrNull(startIndex) { it.opcode == opcode }

private fun MutableMethod.enumFieldDescriptorAfter(constStringIndex: Int): String? {
    val sputIndex = indexOfFirstOpcodeOrNull(constStringIndex, Opcode.SPUT_OBJECT) ?: return null

    val referenceInstruction = getInstruction<ReferenceInstruction>(sputIndex)
    val field = referenceInstruction.getReference() as? FieldReference ?: return null

    return "${field.definingClass}->${field.name}:${field.type}"
}

private fun MutableMethod.injectEnumFieldReturn(fieldDescriptor: String) =
    addInstructions(
        0,
        """
            sget-object v0, $fieldDescriptor
            return-object v0
        """
    )