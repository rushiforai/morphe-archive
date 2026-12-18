/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.utils.bytecode

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val READ_WITHIN = 4
private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val MOVE_WIDES = setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16)
private val READ_AS = setOf("Z", "J", "F", "D")
private val WIDE = setOf("J", "D")

internal class FlagLoad(
    val flag: Long,
    val type: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
    val answer: String,
    val loadAt: Int,
    val castAt: Int?,
    val callAt: Int,
    val resultAt: Int,
    val register: Int,
    val shared: Boolean,
    val moveAt: Int? = null,
)

internal fun BytecodePatchContext.findFlagLoads(patch: String, flag: Long, answer: String): List<FlagLoad> =
    findFlagLoads(patch, flag, setOf(answer))

internal fun BytecodePatchContext.findFlagLoads(patch: String, flag: Long, answers: Set<String>): List<FlagLoad> {
    require(answers.isNotEmpty() && answers.all { it in READ_AS }) { "a flag is read as one of $READ_AS, not $answers" }
    val loads = mutableListOf<FlagLoad>()
    val loading = classesLoading(flag).mapTo(HashSet()) { it.type }
    classDefForEach { classDef ->
        if (classDef.type !in loading) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.readOnly().implementation?.instructions?.toList() ?: return@forEach
            val at = code.indices.filter {
                code[it].opcode == Opcode.CONST_WIDE && (code[it] as WideLiteralInstruction).wideLiteral == flag
            }
            if (at.isEmpty()) return@forEach
            val flow = ControlFlow.of(method)
            val predecessors = Array(code.size) { mutableSetOf<Int>() }
            code.indices.forEach { from ->
                (flow.normal[from] + flow.exceptional[from]).forEach { to -> predecessors[to] += from }
            }
            at.forEach { loadAt ->
                loads += followLoad(patch, flag, answers, classDef.type, method, code, flow, predecessors, loadAt)
            }
        }
    }
    return loads
}

private fun followLoad(
    patch: String,
    flag: Long,
    answers: Set<String>,
    type: String,
    method: Method,
    code: List<Instruction>,
    flow: ControlFlow,
    predecessors: Array<MutableSet<Int>>,
    loadAt: Int,
): FlagLoad {
    val where = "$type->${method.name} loads ${flag.toString(16)}"
    var id = (code[loadAt] as OneRegisterInstruction).registerA
    val path = mutableListOf(loadAt)
    var at = flow.normal[loadAt].singleOrNull() ?: refuse(patch, "$where and doesn't go on to one instruction")
    var castAt: Int? = null
    var moveAt: Int? = null
    while (code[at].opcode in GOTOS || code[at].opcode == Opcode.CHECK_CAST || code[at].opcode in MOVE_WIDES) {
        if (path.size > READ_WITHIN) refuse(patch, "$where with no read of it in reach")
        if (code[at].opcode == Opcode.CHECK_CAST) {
            if (castAt != null) refuse(patch, "$where and casts twice before reading it")
            val cast = (code[at] as OneRegisterInstruction).registerA
            if (cast == id || cast == id + 1) refuse(patch, "$where and casts the id's register")
            castAt = at
        } else if (code[at].opcode in MOVE_WIDES) {
            if (moveAt != null) refuse(patch, "$where and moves it twice before reading it")
            val move = code[at] as TwoRegisterInstruction
            if (move.registerB != id) refuse(patch, "$where and moves another register before reading it")
            id = move.registerA
            moveAt = at
        }
        path += at
        at = flow.normal[at].singleOrNull() ?: refuse(patch, "$where and branches before reading it")
    }
    val call = code[at].methodReference() ?: refuse(patch, "$where with no call after it")
    if (code[at].arguments().takeLast(2) != listOf(id, id + 1) || call.parameterTypes.lastOrNull()?.toString() != "J") {
        refuse(patch, "$where and then calls ${call.definingClass}->${call.name} without it last")
    }
    val answer = call.returnType
    if (answer !in answers) {
        refuse(patch, "$where for ${call.definingClass}->${call.name}, which answers $answer, not ${answers.joinToString(" or ")}")
    }
    val resultAt = at + 1
    val moveResult = if (answer in WIDE) Opcode.MOVE_RESULT_WIDE else Opcode.MOVE_RESULT
    if (code.getOrNull(resultAt)?.opcode != moveResult) refuse(patch, "$where and drops the answer")
    path += at
    path += resultAt
    val shared = path.zipWithNext().any { (from, to) -> predecessors[to] != setOf(from) }
    return FlagLoad(
        flag, type, method.name, method.parameterTypes.map(CharSequence::toString), method.returnType, answer,
        loadAt, castAt, at, resultAt, (code[resultAt] as OneRegisterInstruction).registerA, shared, moveAt,
    )
}

internal fun BytecodePatchContext.answerFlagLoads(answers: List<Pair<FlagLoad, String>>) {
    answers.groupBy { (load, _) -> Triple(load.type, load.name, load.parameters) }.forEach { (_, inMethod) ->
        val first = inMethod.first().first
        val method = mutableClassDefBy(first.type).methods.single {
            it.name == first.name && it.returnType == first.returnType &&
                it.parameterTypes.map(CharSequence::toString) == first.parameters
        }
        val code = method.implementation!!.instructions.toList()
        class Write(val at: Int, val smali: String, val after: ExternalLabel?)
        val writes = inMethod.map { (load, hook) ->
            val wide = load.answer in WIDE
            val register = load.register
            val moveResult = if (wide) "move-result-wide" else "move-result"
            val answered = """
                invoke-static/range { v$register .. v${if (wide) register + 1 else register} }, $hook
                $moveResult v$register
            """
            if (!load.shared) {
                Write(load.resultAt + 1, answered, null)
            } else {
                val ownRead = listOfNotNull(load.castAt, load.moveAt, load.callAt).sorted().joinToString("\n") { code[it].toSmali() }
                Write(
                    load.loadAt + 1,
                    """
                        $ownRead
                        $moveResult v$register
                        $answered
                        goto/32 :after_read
                    """,
                    ExternalLabel("after_read", code[load.resultAt + 1]),
                )
            }
        }
        writes.sortedByDescending { it.at }.forEach { write ->
            if (write.after == null) method.addInstructions(write.at, write.smali)
            else method.addInstructions(write.at, write.smali, write.after)
        }
    }
}

private fun Instruction.toSmali(): String {
    if (opcode in MOVE_WIDES) {
        val move = this as TwoRegisterInstruction
        return "${opcode.name} v${move.registerA}, v${move.registerB}"
    }
    val reference = (this as ReferenceInstruction).reference.toString()
    return when (this) {
        is OneRegisterInstruction -> "${opcode.name} v$registerA, $reference"
        is RegisterRangeInstruction -> "${opcode.name} { v$startRegister .. v${startRegister + registerCount - 1} }, $reference"
        is FiveRegisterInstruction -> "${opcode.name} { ${arguments().joinToString { "v$it" }} }, $reference"
        else -> throw PatchException("can't copy ${opcode.name}")
    }
}

private fun Instruction.methodReference(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.arguments(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun refuse(patch: String, detail: String): Nothing = throw PatchException("$patch: $detail")
