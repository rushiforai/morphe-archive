// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The login WebView's callback takes the navigation to the redirect URI: Reddit's answer to the login, carrying its
// state and a code or an error. These edits make it ignore, by returning true (the WebView stays where it is), a
// navigation to the redirect URI that isn't Reddit's answer, and an error whose state isn't the login's.

/** Inserting before an instruction a branch lands on would leave the branch skipping the insert. */
internal fun MutableMethod.checkNoBranchTo(index: Int) {
    if (getInstruction<BuilderInstruction>(index).location.labels.isNotEmpty()) throw PatchException("A branch lands on instruction $index of $name")
}

/** The index of the one `move-result` right after a call [isCall] accepts, else a [PatchException] naming [what]. */
internal fun MutableMethod.resultOfOneCall(
    what: String,
    isCall: (Instruction, MethodReference) -> Boolean,
): Int {
    val calls =
        instructions.withIndex().filter { (_, instruction) ->
            instruction.getReference<MethodReference>()?.let { isCall(instruction, it) } == true
        }
    val call = calls.singleOrNull()?.index ?: throw PatchException("Expected one $what in $name, found ${calls.size}")
    if (getInstruction<Instruction>(call + 1).opcode != Opcode.MOVE_RESULT) throw PatchException("$name doesn't read the result of its $what")
    return call + 1
}

/**
 * The index of the `move-result-object` that reads query parameter [parameter] from the `Uri` in the method, and the
 * call's `Uri` register.
 */
internal fun MutableMethod.queryParameterRead(parameter: String): Pair<Int, Int> {
    val reads =
        instructions.withIndex().filter { (index, instruction) ->
            val reference = instruction.getReference<MethodReference>()
            instruction.opcode == Opcode.INVOKE_VIRTUAL && reference?.definingClass == "Landroid/net/Uri;" &&
                reference.name == "getQueryParameter" && index > 0 &&
                getInstruction<Instruction>(index - 1).let {
                    it.string == parameter && (it as OneRegisterInstruction).registerA == (instruction as FiveRegisterInstruction).registerD
                }
        }
    val read = reads.singleOrNull()?.index ?: throw PatchException("Expected one read of $parameter in $name, found ${reads.size}")
    if (getInstruction<Instruction>(read + 1).opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$name doesn't keep its $parameter")
    return read + 1 to getInstruction<FiveRegisterInstruction>(read).registerC
}

/** Throws unless no instruction in [range] writes [register]: an inserted read of it there sees the value before. */
internal fun MutableMethod.checkKeeps(
    register: Int,
    range: IntRange,
) {
    for (index in range) {
        val instruction = getInstruction<Instruction>(index)
        if (!instruction.opcode.setsRegister()) continue
        val written = (instruction as OneRegisterInstruction).registerA
        if (written == register || (instruction.opcode.setsWideRegister() && written + 1 == register)) {
            throw PatchException("Instruction $index of $name overwrites v$register")
        }
    }
}

/**
 * Makes the method return true, keeping the page, when the endpoint check whose boolean `move-result` is at
 * [resultIndex] matched but [validResponse] (a static `(String)Z` method) refuses the URL in [url]. Inserts right
 * after the `move-result`, and leaves its register as it was on every other path.
 */
internal fun MutableMethod.ignoreInvalidResponses(
    resultIndex: Int,
    url: Int,
    validResponse: String,
): Edit {
    val atEndpoint = getInstruction<OneRegisterInstruction>(resultIndex).registerA
    if (atEndpoint > 15) throw PatchException("$name keeps its endpoint check above v15")
    if (atEndpoint == url) throw PatchException("$name keeps its endpoint check in the URL's register")
    val at = resultIndex + 1
    checkNoBranchTo(at)
    return Edit(1) {
        addInstructionsWithLabels(
            at,
            """
                if-eqz v$atEndpoint, :stock
                invoke-static/range { v$url .. v$url }, $validResponse
                move-result v$atEndpoint
                if-nez v$atEndpoint, :stock
                const/4 v$atEndpoint, 0x1
                return v$atEndpoint
            """,
            ExternalLabel("stock", getInstruction(at)),
        )
    }
}
