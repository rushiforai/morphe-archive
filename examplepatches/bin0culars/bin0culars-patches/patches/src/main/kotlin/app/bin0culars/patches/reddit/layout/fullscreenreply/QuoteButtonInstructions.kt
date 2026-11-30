package app.bin0culars.patches.reddit.layout.fullscreenreply

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun MethodReference.toSmali(): String =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun FieldReference.toSmali(): String =
    "$definingClass->$name:$type"

internal fun Instruction.invokeRefOrNull(op: Opcode, rangeOp: Opcode): MethodReference? {
    if (opcode != op && opcode != rangeOp) return null
    return (this as? ReferenceInstruction)?.reference as? MethodReference
}

internal fun matchesSignature(params: List<String>, expected: List<String?>): Boolean =
    params.size == expected.size &&
        expected.indices.all { i ->
            val exp = expected[i]
            if (exp == null) params[i].startsWith("L") else params[i] == exp
        }
