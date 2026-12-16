package app.untappd.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal object DexKit {
    /** Finds a method by name and parameter count. Fails loudly when the anchor is missing. */
    fun method(
        className: String,
        methodName: String,
        parameterCount: Int? = null,
    ): MutableMethod {
        val descriptor = "L${className.replace('.', '/')};"
        val clazz = mutableClassDefByOrNull(descriptor)
            ?: throw PatchException("$className was not found")
        val candidates = clazz.methods.filter {
            it.name == methodName && (parameterCount == null || it.parameterTypes.size == parameterCount)
        }
        if (candidates.size != 1) {
            throw PatchException(
                "$className.$methodName expected 1 match" +
                    (parameterCount?.let { " with $it parameters" } ?: "") +
                    ", found ${candidates.size}",
            )
        }
        return candidates.single()
    }

    /**
     * Replaces a method body with [smali]. Any existing try blocks are detached first so
     * the old labels can be removed together with the old instructions.
     */
    fun replaceBody(method: MutableMethod, smali: String) {
        val implementation = method.implementation
            ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")
        clearTryBlocks(implementation)
        repeat(implementation.instructions.size) {
            implementation.removeInstruction(0)
        }
        method.addInstructions(0, smali)
    }

    /** Inserts [smali] immediately before the first const-string whose value is [value]. */
    fun insertBeforeConstString(method: MutableMethod, value: String, smali: String) {
        val implementation = method.implementation
            ?: throw PatchException("${method.definingClass}->${method.name} has no implementation")
        val index = implementation.instructions.indexOfFirst { instruction ->
            instruction.opcode.name == "CONST_STRING" &&
                (instruction as? ReferenceInstruction)?.reference?.let {
                    it is StringReference && it.string == value
                } == true
        }
        if (index < 0) {
            throw PatchException("${method.definingClass}->${method.name} has no const-string \"$value\"")
        }
        method.addInstructions(index, smali)
    }

    private fun clearTryBlocks(implementation: Any) {
        val clazz = implementation.javaClass
        var current: Class<*>? = clazz
        while (current != null) {
            val field = current.declaredFields.firstOrNull { it.name == "tryBlocks" }
            if (field != null) {
                field.isAccessible = true
                @Suppress("UNCHECKED_CAST")
                val blocks = field.get(implementation) as java.util.ArrayList<Any?>
                blocks.clear()
                return
            }
            current = current.superclass
        }
        val fields = generateSequence(clazz) { it.superclass }
            .flatMap { it.declaredFields.asSequence() }
            .joinToString { "${it.declaringClass.simpleName}.${it.name}" }
        throw PatchException("tryBlocks field not found on ${clazz.name}; fields: $fields")
    }
}
