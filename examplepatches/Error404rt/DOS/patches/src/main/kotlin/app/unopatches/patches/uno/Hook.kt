package app.unopatches.patches.uno

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode

/**
 * Hooks a fingerprint, without failing the patch when the fingerprint does not match.
 *
 * The game changes its ad code between versions, so every hook is optional.
 * A patch only fails when none of its hooks matched.
 *
 * @param label Name of the hook, used for the log output.
 * @param fingerprint Fingerprint of the method to hook.
 * @param block Code that patches the matched method.
 *
 * @return One when the method was hooked, zero otherwise.
 */
internal fun hook(label: String, fingerprint: Fingerprint, block: (MutableMethod) -> Unit): Int =
    try {
        val match = fingerprint.matchOrNull() ?: return 0

        block(match.method)
        1
    } catch (throwable: Throwable) {
        println("[UNO patches] Skipped $label: ${throwable.message}")
        0
    }

/**
 * The index at which a call can be injected into the method.
 *
 * The call of the super constructor has to stay the first instruction of the method, so the
 * injection goes right after it. A method without a super call is injected at the beginning.
 *
 * The index is looked up in the method itself and not hardcoded, so the patch keeps working when
 * the app changes the order of the instructions.
 */
internal fun injectionIndex(method: MutableMethod): Int {
    val instructions = method.implementation?.instructions ?: return 0

    for (index in instructions.indices) {
        if (instructions[index].opcode == Opcode.INVOKE_SUPER) return index + 1
    }

    return 0
}

/**
 * The index at which a call can be injected into the end of the method.
 *
 * The last instruction of a method is the return, so the injection goes right before it.
 */
internal fun endIndex(method: MutableMethod): Int {
    val instructions = method.implementation?.instructions ?: return 0

    return instructions.size - 1
}

/**
 * Makes a method return a constant number.
 *
 * The method returns the given value instead of the value it returned before. The code of the
 * method is kept, it is not reachable any more, so the method keeps its signature and the app
 * does not break when the value is read by another version of the ad SDK.
 *
 * @param method The method to change.
 * @param value The value the method returns from now on.
 */
internal fun forceIntResult(method: MutableMethod, value: Int) {
    method.addInstructions(
        0,
        """
            const/4 v0, 0x${Integer.toHexString(value)}
            return v0
        """.trimIndent()
    )
}
