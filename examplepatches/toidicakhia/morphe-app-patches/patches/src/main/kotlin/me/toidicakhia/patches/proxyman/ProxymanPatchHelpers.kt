package me.toidicakhia.patches.proxyman

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val PROXYMAN_RUNTIME = "Lme/toidicakhia/extension/proxyman/ProxymanRuntime;"

internal fun MutableMethod.instructionList() =
    implementation?.instructions?.toList()
        ?: throw PatchException("${definingClass}->$name has no implementation")

internal fun MutableMethod.indexOfMethodCall(owner: String, name: String): Int =
    instructionList().indexOfFirst { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == owner && reference.name == name
    }

internal fun MutableMethod.requireMethodCall(owner: String, name: String): Int {
    val index = indexOfMethodCall(owner, name)
    if (index < 0) {
        throw PatchException("${definingClass}->$name: call to $owner->$name not found")
    }
    return index
}

internal fun MutableMethod.indexOfStringConstant(value: String): Int =
    instructionList().indexOfFirst { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? StringReference
        reference != null && reference.string == value
    }

internal fun MutableMethod.findMethodCallAfter(startIndex: Int, owner: String, name: String): Int {
    val instructions = implementation?.instructions ?: return -1
    for (index in startIndex until instructions.size) {
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        if (reference != null && reference.definingClass == owner && reference.name == name) {
            return index
        }
    }
    return -1
}

internal fun MutableMethod.requireMoveResultAfter(invokeIndex: Int): Int {
    val instructions = implementation?.instructions ?: return -1
    val next = invokeIndex + 1
    if (next >= instructions.size) {
        throw PatchException("${definingClass}->$name: missing move-result after invoke at $invokeIndex")
    }
    val opcode = instructions[next].opcode.name.uppercase().replace('-', '_')
    if (!opcode.startsWith("MOVE_RESULT")) {
        throw PatchException("${definingClass}->$name: expected move-result at ${next + 1} but found $opcode")
    }
    return next
}
