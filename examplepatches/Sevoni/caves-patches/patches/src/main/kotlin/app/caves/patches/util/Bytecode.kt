package app.caves.patches.util

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Helpers for the edits these patches need.
 *
 * Two facts about smali that cost a rebuild each on this app:
 *
 * 1. **Prepending a `return` is safe; inserting in front of a *labelled* instruction is not.**
 *    A label stays with the instruction it was attached to, so code inserted before
 *    `:cond_0 return v0` is skipped by every jump to `:cond_0`. Anything placed before a `return`
 *    therefore asserts that the `return` carries no label.
 *
 * 2. **`if-ge a, b, :l` means "a >= b -> :l".** Getting that backwards silently inverted the
 *    first version of the wallet top-up.
 */
internal object Bytecode {

    /** Prepend `return <value>`; the original body becomes unreachable. */
    fun MutableMethod.forceBoolean(value: Boolean): MutableMethod = apply {
        val body = requireBody()
        require(body.registerCount >= 1) {
            "$definingClass->$name$parameterTypes has ${body.registerCount} registers and no " +
                "local register to build a return value in."
        }
        addInstructions(
            0,
            """
                const/4 v0, 0x${if (value) "1" else "0"}
                return v0
            """,
        )
    }

    /** Prepend `return <value>` for an int-returning method. */
    fun MutableMethod.forceInt(value: Int): MutableMethod = apply {
        val body = requireBody()
        require(body.registerCount >= 1) {
            "$definingClass->$name$parameterTypes has ${body.registerCount} registers and no " +
                "local register to build a return value in."
        }
        require(value in Short.MIN_VALUE..Short.MAX_VALUE) { "$value does not fit in lit16" }
        addInstructions(
            0,
            """
                const/16 v0, $value
                return v0
            """,
        )
    }

    /** Prepend `return-void`; the original body becomes unreachable. */
    fun MutableMethod.forceVoid(): MutableMethod = apply {
        requireBody()
        addInstructions(0, "return-void")
    }

    /**
     * Adds [delta] to the value of every `return` in an int-returning method.
     *
     * The method keeps its real logic, so every caller sees the shifted number without any of
     * them being patched. Xrefs still work: this is the only write, and the read side is the
     * method's own callers.
     *
     * Every `return` must be free of labels - otherwise the added instruction would be skipped by
     * a jump and the patch would look applied while changing nothing. That is asserted, not
     * assumed.
     */
    fun MutableMethod.addToEveryIntReturn(delta: Int): MutableMethod = apply {
        requireBody()
        require(delta in Short.MIN_VALUE..Short.MAX_VALUE) { "delta $delta does not fit in lit16" }
        val targets = implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .sortedByDescending { it.index }
            .toList()
        require(targets.isNotEmpty()) { "$definingClass->$name returns no int at all." }
        targets.forEach { (index, instruction) ->
            val labels = instruction.location?.labels.orEmpty()
            require(labels.isEmpty()) {
                "$definingClass->$name: the return at instruction $index is the target of " +
                    "${labels.size} label(s), so anything inserted before it would be skipped. " +
                    "Re-anchor this patch on a method whose returns are not branch targets."
            }
            val register = (instruction as OneRegisterInstruction).registerA
            addInstructions(index, "add-int/lit16 v$register, v$register, $delta")
        }
    }

    private fun MutableMethod.requireBody() = implementation ?: error(
        "$definingClass->$name$parameterTypes has no body: the fingerprint matched an abstract " +
            "or native method, so this APK cannot be patched.",
    )
}
