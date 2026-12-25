package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

/** A helper call at the start of a method. [parameters] are all single-register types. */
internal class MethodHook(
    val owner: String,
    val method: String,
    val parameters: List<String>,
    val returns: String,
    val receiver: String,
    val helper: String,
    val helperMethod: String,
)

internal object MethodHooks {
    const val RUNTIME_PACKAGE = "Lio/github/wunderwungiel/patches/niagara/runtime/"

    /**
     * Starts each hooked method with a static helper call that receives `this` and the original arguments.
     * Several patches may hook the same method, but each helper only once.
     */
    fun apply(hooks: List<MethodHook>, lookup: (String) -> MutableClass) {
        val types = hooks.map { it.owner }.distinct().associateWith(lookup)
        // Check every target before the first edit.
        val bodies = hooks.map { target(types.getValue(it.owner), it) }
        hooks.zip(bodies).forEach { (hook, body) ->
            val count = hook.parameters.size + 1
            val first = body.registerCount - count
            body.addInstruction(0, BuilderInstruction35c(
                Opcode.INVOKE_STATIC, count, first, if (count > 1) first + 1 else 0, 0, 0, 0,
                ImmutableMethodReference(hook.helper, hook.helperMethod, listOf(hook.receiver) + hook.parameters, "V"),
            ))
        }
    }

    private fun target(type: MutableClass, hook: MethodHook): MutableMethodImplementation {
        if (type.type != hook.owner) throw failure(hook)
        val method = type.methods.singleOrNull {
            it.name == hook.method && it.returnType == hook.returns &&
                it.parameterTypes.map { parameter -> parameter.toString() } == hook.parameters
        } ?: throw failure(hook)
        val body = method.implementation as? MutableMethodImplementation ?: throw failure(hook)
        // invoke-static encodes registers in four bits; `this` and the arguments are the last registers.
        if (body.registerCount !in hook.parameters.size + 1..16) throw failure(hook)
        val alreadyHooked = body.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == hook.helper
        }
        if (alreadyHooked) throw PatchException("Niagara is already patched; the input is not the analyzed original.")
        return body
    }

    private fun failure(hook: MethodHook) =
        PatchException("Unexpected Niagara ${hook.owner}->${hook.method}; no hooks were applied.")
}
