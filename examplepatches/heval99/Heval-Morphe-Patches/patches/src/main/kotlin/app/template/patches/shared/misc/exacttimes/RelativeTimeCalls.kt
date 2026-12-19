package app.template.patches.shared.misc.exacttimes

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

const val EXACT_TIMES_EXTENSION = "extensions/exacttimes.mpe"
const val EXACT_TIMES = "Lapp/template/extension/exacttimes/ExactTimes;"
private const val DATE_UTILS = "Landroid/text/format/DateUtils;"
private const val EXTENSION_PREFIX = "Lapp/template/extension/"
private const val RELATIVE = "getRelativeTimeSpanString"

/** The DateUtils.getRelativeTimeSpanString overloads that ExactTimes has a same-descriptor twin for. */
val RELATIVE_TIME_OVERLOADS = listOf(
    listOf("J"),
    listOf("Landroid/content/Context;", "J"),
    listOf("J", "J", "J", "I"),
)

fun Instruction.relativeTimeCall(owner: String = DATE_UTILS): MethodReference? {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return null
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (call.definingClass != owner || call.name != RELATIVE || call.returnType != "Ljava/lang/CharSequence;") return null
    return call.takeIf { it.parameterTypes.map(CharSequence::toString) in RELATIVE_TIME_OVERLOADS }
}

/**
 * Points every call to a covered DateUtils.getRelativeTimeSpanString overload in classes whose type
 * starts with one of [prefixes] at the ExactTimes method with the same descriptor. Registers and the
 * following move-result stay as they are. Returns the number of calls per overload (parameter list).
 */
fun BytecodePatchContext.redirectRelativeTimeCalls(prefixes: List<String>): Map<String, Int> {
    // Collect first: mutable classes cannot be mutated while they are being iterated.
    val owners = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (prefixes.none { classDef.type.startsWith(it) }) return@classDefForEach
        // Never the merged extensions: ExactTimes falls back to the real DateUtils calls, and
        // redirecting those to itself would recurse forever.
        if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (classDef.methods.any { method -> method.implementation?.instructions?.any { it.relativeTimeCall() != null } == true }) {
            owners += classDef.type
        }
    }
    val counts = sortedMapOf<String, Int>()
    for (owner in owners) {
        for (method in mutableClassDefBy(owner).methods) {
            if (method.implementation == null) continue
            for ((index, insn) in method.instructions.toList().withIndex()) {
                val call = insn.relativeTimeCall() ?: continue
                val descriptor = "$EXACT_TIMES->$RELATIVE(${call.parameterTypes.joinToString("")})Ljava/lang/CharSequence;"
                val smali = when (insn) {
                    is RegisterRangeInstruction ->
                        "invoke-static/range {v${insn.startRegister} .. v${insn.startRegister + insn.registerCount - 1}}, $descriptor"
                    is FiveRegisterInstruction -> {
                        val registers = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                            .take(insn.registerCount)
                        "invoke-static {${registers.joinToString(", ") { "v$it" }}}, $descriptor"
                    }
                    else -> throw PatchException("$owner->${method.name}[$index]: unexpected call form ${insn.opcode}")
                }
                method.replaceInstruction(index, smali)
                val key = call.parameterTypes.joinToString(",")
                counts[key] = (counts[key] ?: 0) + 1
            }
        }
    }
    return counts
}
