package app.mrcool.patches.smartlauncher.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal fun Instruction.references(descriptor: String): Boolean =
    (this as? ReferenceInstruction)?.reference?.toString() == descriptor

internal fun MutableClass.addBridge(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    instructions: String,
    isStatic: Boolean = false,
) {
    val flags = AccessFlags.PUBLIC.value or if (isStatic) AccessFlags.STATIC.value else 0
    val bridge = MutableMethod(ImmutableMethod(
        type, name, parameters.map { ImmutableMethodParameter(it, emptySet(), null) }, returnType,
        flags, emptySet(), emptySet(),
        ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
    ))
    bridge.addInstructions(0, instructions)
    methods.add(bridge)
}
