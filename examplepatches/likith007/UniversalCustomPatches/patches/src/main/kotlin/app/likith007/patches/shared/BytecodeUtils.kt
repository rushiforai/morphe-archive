package app.likith007.patches.shared

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val LOCATION_CLASS = "Landroid/location/Location;"

internal val SETTINGS_CLASSES = setOf(
    "Landroid/provider/Settings\$Global;",
    "Landroid/provider/Settings\$Secure;",
    "Landroid/provider/Settings\$System;",
)

internal fun Instruction.constStringValue(): String? {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return null
    return ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
}

internal fun Instruction.methodReference(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.isInvoke(): Boolean = opcode.name.startsWith("INVOKE_")

internal fun Instruction.isReturn(): Boolean = opcode.name.startsWith("RETURN")

internal fun Instruction.isMockLocationCall(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false

    val method = methodReference() ?: return false
    return method.definingClass == LOCATION_CLASS &&
        method.returnType == "Z" &&
        (method.name == "isFromMockProvider" || method.name == "isMock")
}

internal fun Instruction.resultRegister(): Int = (this as OneRegisterInstruction).registerA

internal fun constantInstruction(register: Int, value: Int): String {
    require(register in 0..255) { "Register v$register cannot hold a move-result value" }

    return if (register <= 15) {
        "const/4 v$register, 0x${value.toString(16)}"
    } else {
        "const/16 v$register, 0x${value.toString(16)}"
    }
}
