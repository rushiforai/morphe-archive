@file:Suppress("KotlinConstantConditions")

package app.focusguard.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.FreeRegisterProvider
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

/*
 * Helpers that derive smali register numbers from the methods the fingerprints match,
 * so that the patches never hard-code details of a specific Firefox build.
 *
 * Register conventions used by all helpers:
 * - A method occupies registers 0 until registerCount - 1.
 * - The last numberOfParameterRegisters registers are the parameters (p0 is `this` for
 *   instance methods). Smali refers to them by p alias, but instructions reference absolute
 *   register numbers.
 * - addFreeRegisters() clones a method with more registers and prepends instructions that
 *   copy the parameters back to the register numbers the original code uses. Register numbers
 *   computed from the *original* method therefore stay valid for reading and writing
 *   parameters, no matter how often the method is cloned afterwards.
 */

/**
 * The `p` register number (0 for `this` on instance methods) of the parameter at [parameterIndex].
 */
fun Method.parameterPRegister(parameterIndex: Int): Int {
    if (parameterIndex < 0 || parameterIndex >= parameters.size) {
        throw PatchException("$smaliReference has no parameter at index $parameterIndex")
    }

    var register = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

    parameters.forEachIndexed { index, parameter ->
        if (index == parameterIndex) return register

        register += if (parameter.type == "J" || parameter.type == "D") 2 else 1
    }

    throw PatchException("Parameter walk of $smaliReference skipped index $parameterIndex")
}

/**
 * The absolute register number the original code of [method] uses for the parameter at
 * [parameterIndex].
 *
 * This number stays valid when the method is later cloned with additional registers, because
 * the clone copies the parameter values back to these registers before the original code runs.
 */
fun Method.parameterVRegister(parameterIndex: Int): Int {
    val implementation =
        implementation ?: throw PatchException("$smaliReference has no implementation")

    return implementation.registerCount - numberOfParameterRegisters +
        parameterPRegister(parameterIndex)
}

/** The absolute register numbers of all parameters of [method] (including `this`), in order. */
fun Method.parameterVRegisters(): IntArray {
    val implementation =
        implementation ?: throw PatchException("$smaliReference has no implementation")

    val first = implementation.registerCount - numberOfParameterRegisters

    return IntArray(numberOfParameterRegisters) { first + it }
}

/** The smali method reference of [method], e.g. `Lcom/example/Example;->doSomething(I)V`. */
val Method.smaliReference: String
    get() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/**
 * Verifies that [register] fits into the 8-bit register field of instructions such as
 * `move-result`, `if-eqz`, `const-string/jumbo` and `move-result-object`, and throws a
 * [PatchException] naming [what] if it does not.
 *
 * Methods with more than 256 registers exist in theory, so this is checked instead of assumed.
 */
fun check8BitRegister(register: Int, what: String) {
    if (register !in 0..255) {
        throw PatchException("Register v$register used by $what does not fit an 8-bit register field")
    }
}

/**
 * A `const` instruction loading [value] into `v[register]`, using the narrowest opcode that can
 * address the register.
 */
fun constIntInstruction(register: Int, value: Int): String {
    if (register < 16 && value in -8..7) {
        return "const/4 v$register, $value"
    }

    check8BitRegister(register, "const/16")

    return "const/16 v$register, $value"
}

/**
 * A `const-string/jumbo` instruction loading [value] into `v[register]`.
 *
 * The jumbo opcode addresses a 32-bit string index, so it stays valid no matter how large the
 * string pool of the patched class is; its register field is 8-bit, which [check8BitRegister]
 * verifies.
 */
fun constStringInstruction(register: Int, value: String): String {
    check8BitRegister(register, "const-string/jumbo")

    return "const-string/jumbo v$register, \"$value\""
}

/**
 * A single-register `invoke-static/range` call of [methodReference] with the argument already in
 * `v[register]`.
 *
 * The range form addresses a 16-bit register, so it stays valid for methods of any size, unlike
 * the non-range invoke whose argument registers must be 4-bit.
 */
fun invokeStaticRangeInstruction(register: Int, methodReference: String): String =
    "invoke-static/range {v$register .. v$register}, $methodReference"

/**
 * Scratch registers planned for code inserted at the entry of a method.
 *
 * @property method The method the code must be added to. This is a clone with additional
 * registers whenever the original method did not have enough free ones, and it replaces the
 * original in its class. The original method object must not be modified afterwards.
 * @property insertIndex The index the code must be inserted at. This is greater than zero only
 * for cloned methods, to insert after the instructions that copy the parameters back in place.
 * @property registers The planned register numbers, safe to clobber from [insertIndex] onwards.
 * May contain fewer registers than requested, see [planEntryScratch].
 */
class EntryScratch(
    val method: MutableMethod,
    val insertIndex: Int,
    val registers: List<Int>,
)

/**
 * Plans [requested] scratch registers for code inserted at the entry of [method].
 *
 * At a method entry every local register is dead, because the verifier forbids reading a local
 * register before it is written to, so the method's own local registers are used when possible.
 * If that is not enough, the method is cloned with [requested] additional registers using
 * [addFreeRegisters], and the added registers are used instead.
 *
 * @param fourBitOnly Whether every planned register must be usable by 4-bit instructions such as
 * `invoke-direct` and `invoke-interface` (v0 to v15). Planned registers are guaranteed to be
 * clobber-safe, but their width is only guaranteed when this is true.
 * @param excluded The register numbers the inserted code and the original code still need, which
 * must never be handed out as scratch registers. For a method that was not cloned yet this is
 * [parameterVRegisters] of that method. The same list must be passed again when re-planning on
 * an [EntryScratch.method] that is already a clone: a clone's live parameter registers stay at
 * the numbers computed from the original method, while the clone's own p aliases are dead once
 * its parameter copy instructions have run.
 * @return An [EntryScratch]. Its [EntryScratch.registers] contain fewer than [requested] entries
 * only when [fourBitOnly] is true and not enough 4-bit registers exist even after cloning,
 * because the registers added to a clone start at the original register count and may exceed
 * v15. Callers are expected to degrade gracefully in that case, never to guess register widths.
 * @throws PatchException If not even one register can be planned. The registers added by
 * [addFreeRegisters] are free by construction, so this is not expected to happen.
 */
fun planEntryScratch(
    method: MutableMethod,
    requested: Int,
    fourBitOnly: Boolean,
    excluded: IntArray,
): EntryScratch {
    if (requested < 1) {
        throw PatchException("At least one scratch register must be requested for ${method.smaliReference}")
    }

    var currentMethod = method
    var insertIndex = 0
    var cloned = false

    while (true) {
        val provider =
            try {
                currentMethod.getFreeRegisterProvider(insertIndex, requested, *excluded)
            } catch (_: IllegalArgumentException) {
                // Fewer than `requested` registers are free at the entry of this method.
                null
            }

        if (provider != null) {
            val planned = mutableListOf<Int>()

            try {
                repeat(requested) {
                    planned +=
                        if (fourBitOnly) {
                            provider.getFreeRegister4Bit()
                        } else {
                            provider.getFreeRegister()
                        }
                }
            } catch (_: IllegalStateException) {
                // Fewer 4-bit registers are free than requested. After cloning, degrade to the
                // registers that were planned; without cloning, cloning can still help.
                if (cloned) {
                    return EntryScratch(currentMethod, insertIndex, planned)
                }
            }

            if (planned.size == requested) {
                return EntryScratch(currentMethod, insertIndex, planned)
            }
        }

        if (cloned) {
            throw PatchException(
                "Could not plan $requested scratch registers at the entry of ${method.smaliReference}"
            )
        }

        // Clone the method with additional registers and try again. addFreeRegisters replaces
        // the method in its class, so only the returned clone may be modified from now on.
        val (clonedMethod, addedInstructions) = currentMethod.addFreeRegisters(requested)

        currentMethod = clonedMethod
        insertIndex = addedInstructions
        cloned = true
    }
}

/**
 * Matches every [fingerprint] to exactly one method each, or fails with one combined
 * [PatchException] that names every fingerprint that did not match or matched ambiguously.
 *
 * Resolving everything before modifying anything, and reporting all problems at once, means a
 * Firefox update can never leave the app half patched or hide a second failure behind a first.
 */
fun matchEachOrThrow(vararg fingerprints: Fingerprint): List<MutableMethod> {
    val methods = mutableListOf<MutableMethod>()
    val failures = mutableListOf<String>()

    fingerprints.forEach { fingerprint ->
        try {
            methods += fingerprint.matchSingle().method
        } catch (exception: PatchException) {
            failures += exception.message.toString()
        }
    }

    if (failures.isNotEmpty()) {
        throw PatchException(
            "Firefox does not match the layout Focus Guard expects, or matches it ambiguously. " +
                "Nothing was patched. Please report this with your exact Firefox version: " +
                failures.joinToString("; ")
        )
    }

    return methods
}
