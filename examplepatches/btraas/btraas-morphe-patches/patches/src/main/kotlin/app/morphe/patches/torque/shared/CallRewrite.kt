package app.morphe.patches.torque.shared

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.torque.misc.extension.EXTENSION_PACKAGE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

/**
 * A call of the app that is replaced with a static method of the extension, which takes the
 * receiver first.
 *
 * @param definingClass The class the call names, or null for any class, such as a subclass.
 * @param replacement The static method, as smali writes it.
 * @param inClass Only replaces calls made in this class.
 */
internal class CallRewrite(
    val definingClass: String?,
    val name: String,
    val parameters: String,
    val returnType: String,
    val replacement: String,
    val minimumCalls: Int = 1,
    val inClass: String? = null,
    val isStatic: Boolean = false,
) {
    fun matches(classType: String, instruction: Instruction): Boolean {
        if (inClass != null && classType != inClass) return false
        val opcodes = if (isStatic) STATIC_OPCODES else INSTANCE_OPCODES
        if (instruction.opcode !in opcodes) return false
        return instruction.methodReference()?.let {
            (definingClass == null || it.definingClass == definingClass) && it.name == name &&
                    it.returnType == returnType && it.parameterTypes.joinToString("") == parameters
        } == true
    }

    override fun toString() = "${definingClass ?: "*"}->$name($parameters)$returnType"

    private companion object {
        val INSTANCE_OPCODES = setOf(
            Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
            Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
        )
        val STATIC_OPCODES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
    }
}

/** Replaces the calls everywhere outside the extensions. Returns how many of each it replaced. */
internal fun BytecodePatchContext.rewriteCalls(calls: List<CallRewrite>): Map<CallRewrite, Int> {
    val callers = mutableListOf<Method>()
    classDefForEach { classDef ->
        // Torque Pro's and Torque Lite's extensions.
        if (classDef.type.startsWith("$EXTENSION_PACKAGE/") || classDef.type.startsWith("${EXTENSION_PACKAGE}lite/")) {
            return@classDefForEach
        }
        classDef.methods.filterTo(callers) { method ->
            method.implementation?.instructions?.any { instruction ->
                calls.any { it.matches(classDef.type, instruction) }
            } == true
        }
    }

    val replaced = calls.associateWith { 0 }.toMutableMap()
    callers.forEach { caller ->
        mutableClassDefBy(caller.definingClass).methods.single {
            it.name == caller.name && it.returnType == caller.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == caller.parameterTypes.map(CharSequence::toString)
        }.apply {
            val instructions = implementation!!.instructions
            for (index in instructions.indices.reversed()) {
                val instruction = instructions[index]
                val call = calls.firstOrNull { it.matches(caller.definingClass, instruction) } ?: continue
                replaceInstruction(
                    index,
                    "${instruction.staticInvokeOpcode()} { ${instruction.invokeRegisters()} }, ${call.replacement}"
                )
                replaced[call] = replaced.getValue(call) + 1
            }
        }
    }

    replaced.forEach { (call, count) ->
        check(count >= call.minimumCalls) { "Expected at least ${call.minimumCalls} calls to $call, found $count" }
    }
    return replaced
}
