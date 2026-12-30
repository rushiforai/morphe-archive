package app.template.patches.scores365.spoiler

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/** A call that turns a number (argument [value]) into text, and the SpoilerScores method with the same arguments. */
internal enum class ScoreText(val stock: String, val masked: String, val value: Int) {
    TEXT(
        "Ljava/lang/String;->valueOf(I)Ljava/lang/String;",
        "$SPOILER_SCORES->scoreText(I)Ljava/lang/String;", 0,
    ),
    BOXED_TEXT(
        "Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;",
        "$SPOILER_SCORES->scoreText(Ljava/lang/Object;)Ljava/lang/String;", 0,
    ),
    APPENDED(
        "Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;",
        "$SPOILER_SCORES->appendScore(Ljava/lang/StringBuilder;I)Ljava/lang/StringBuilder;", 1,
    ),
}

internal const val BOX = "Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;"
private val MOVES = setOf(
    Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
    Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
)
private val PAYLOADS = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)

/** The called method as smali, or null when this is no call. */
internal fun Instruction.callee(): String? =
    methodRef()?.let { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }

/** Whether this reads a score as a number: ScoreObj.getScore(), where -1 is no score. */
internal fun Instruction.readsScore(): Boolean =
    methodRef()?.let { it.definingClass == "Lcom/scores365/entitys/ScoreObj;" && it.name == "getScore" && it.returnType == "I" } == true

/** The registers a call passes. */
internal fun Instruction.callRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/** Whether this instruction writes [register]. */
internal fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val target = (this as? OneRegisterInstruction)?.registerA ?: return false
    return target == register || opcode.setsWideRegister() && target + 1 == register
}

/** Calls the static [callee] instead, with the same registers: same size, same result. */
internal fun MutableMethod.callInstead(index: Int, callee: String) {
    val call = getInstruction(index)
    val registers = when (call) {
        is FiveRegisterInstruction -> "invoke-static { " + call.callRegisters().joinToString { "v$it" } + " }"
        is RegisterRangeInstruction -> "invoke-static/range { v${call.startRegister} .. v${call.startRegister + call.registerCount - 1} }"
        else -> throw PatchException("${where()}: ${call.opcode} at $index is no call to replace with $callee")
    }
    replaceInstruction(index, "$registers, $callee")
}

/**
 * Where [code] writes the answer of ScoreObj.getScore() into a text, by index. Each answer is followed along every
 * path (through moves and boxing) until its register is written again. A text the app only writes after its own check
 * for -1 is in here too: the masked call answers the same there.
 */
internal fun scoreTexts(code: List<Instruction>): Map<Int, ScoreText> {
    val addresses by lazy { code.runningFold(0) { address, insn -> address + insn.codeUnits } }
    fun target(index: Int): Int? {
        val insn = code[index]
        return when {
            insn.opcode in PAYLOADS -> null
            insn is BuilderOffsetInstruction -> insn.target.location.index
            insn is OffsetInstruction -> addresses.indexOf(addresses[index] + insn.codeOffset)
            else -> null
        }
    }

    val texts = sortedMapOf<Int, ScoreText>()
    val seen = mutableSetOf<Pair<Int, Int>>()
    val pending = mutableListOf<Pair<Int, Int>>()
    fun follow(result: Int, opcode: Opcode) {
        val insn = code.getOrNull(result) ?: return
        if (insn.opcode == opcode) pending += result + 1 to (insn as OneRegisterInstruction).registerA
    }
    for ((index, insn) in code.withIndex()) if (insn.readsScore()) follow(index + 1, Opcode.MOVE_RESULT)
    while (pending.isNotEmpty()) {
        val step = pending.removeAt(pending.lastIndex)
        val (index, register) = step
        if (index !in code.indices || !seen.add(step)) continue
        val insn = code[index]
        val callee = insn.callee()
        if (callee != null) {
            ScoreText.entries.find { it.stock == callee && insn.callRegisters()[it.value] == register }?.let { texts[index] = it }
            if (callee == BOX && insn.callRegisters().single() == register) follow(index + 1, Opcode.MOVE_RESULT_OBJECT)
        }
        if (insn.opcode in MOVES && (insn as TwoRegisterInstruction).registerB == register) pending += index + 1 to insn.registerA
        target(index)?.let { pending += it to register }
        if (insn.opcode.canContinue() && !insn.writes(register)) pending += index + 1 to register
    }
    return texts
}
