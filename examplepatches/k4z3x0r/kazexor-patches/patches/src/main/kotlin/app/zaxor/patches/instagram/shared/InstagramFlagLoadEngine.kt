// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramFlagLoadEngine.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Shared MobileConfig FlagLoad engine for Instagram 450–457+
// Adapted from SysAdminDoc/HushGram (GPL-3.0) with zero hardcoded Redex class names.

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.threads.util.ControlFlow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val IG_FLAG_READ_WITHIN = 4
private val IG_GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val IG_MOVE_WIDES = setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16)
private val IG_WIDE_TYPES = setOf("J", "D")

internal class IgFlagLoad(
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
    val copiedSteps: List<Int> = emptyList(),
)

internal fun igFindFlagLoads(patch: String, flag: Long, answer: String = "Z"): List<IgFlagLoad> =
    igFindFlagLoads(patch, flag, setOf(answer), strict = true)

internal fun igFindFlagLoads(
    patch: String,
    flag: Long,
    expectedAnswers: Set<String>,
    strict: Boolean = true,
): List<IgFlagLoad> {
    val loads = mutableListOf<IgFlagLoad>()
    classDefForEach { cd ->
        if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (method in cd.methods) {
            val code = method.implementation?.instructions?.toList() ?: continue
            val atList = code.indices.filter {
                code[it].opcode == Opcode.CONST_WIDE && (code[it] as WideLiteralInstruction).wideLiteral == flag
            }
            if (atList.isEmpty()) continue
            val flow = ControlFlow.of(method)
            val predecessors = Array(code.size) { mutableSetOf<Int>() }
            code.indices.forEach { from ->
                (flow.normal[from] + flow.exceptional[from]).forEach { to -> predecessors[to] += from }
            }
            for (loadAt in atList) {
                if (strict) {
                    loads += followIgFlagLoad(patch, flag, expectedAnswers, cd.type, method, code, flow, predecessors, loadAt)
                } else {
                    try {
                        loads += followIgFlagLoad(patch, flag, expectedAnswers, cd.type, method, code, flow, predecessors, loadAt)
                    } catch (_: PatchException) {
                        // Skip non-read wide constant uses (e.g. switch/map key or logging helpers) when non-strict.
                    }
                }
            }
        }
    }
    return loads
}

private fun followIgFlagLoad(
    patch: String,
    flag: Long,
    expectedAnswers: Set<String>,
    type: String,
    method: Method,
    code: List<Instruction>,
    flow: ControlFlow,
    predecessors: Array<MutableSet<Int>>,
    loadAt: Int,
): IgFlagLoad {
    val where = "$type->${method.name} loads ${flag.toString(16)}"
    var id = (code[loadAt] as OneRegisterInstruction).registerA
    val path = mutableListOf(loadAt)
    var at = flow.normal[loadAt].singleOrNull()
        ?: throw PatchException("$patch: $where and doesn't advance to one instruction.")
    var castAt: Int? = null
    var moveAt: Int? = null
    val copiedSteps = mutableListOf<Int>()
    while (code[at].opcode in IG_GOTOS || code[at].opcode == Opcode.CHECK_CAST || code[at].opcode in IG_MOVE_WIDES) {
        if (path.size > IG_FLAG_READ_WITHIN) throw PatchException("$patch: $where with no read in reach.")
        if (code[at].opcode == Opcode.CHECK_CAST) {
            if (castAt != null) throw PatchException("$patch: $where casts twice before read.")
            val cast = (code[at] as OneRegisterInstruction).registerA
            if (cast == id || cast == id + 1) throw PatchException("$patch: $where casts flag register.")
            castAt = at
            copiedSteps += at
        } else if (code[at].opcode in IG_MOVE_WIDES) {
            if (moveAt != null) throw PatchException("$patch: $where moves twice before read.")
            val move = code[at] as TwoRegisterInstruction
            if (move.registerB != id) throw PatchException("$patch: $where moves unrelated register.")
            id = move.registerA
            moveAt = at
            copiedSteps += at
        }
        path += at
        at = flow.normal[at].singleOrNull()
            ?: throw PatchException("$patch: $where branches before read.")
    }
    val call = code[at].igMethodRef()
        ?: throw PatchException("$patch: $where with no method call after it.")
    if (code[at].igArgRegs().takeLast(2) != listOf(id, id + 1) || call.parameterTypes.lastOrNull()?.toString() != "J") {
        throw PatchException("$patch: $where calls ${call.definingClass}->${call.name} without flag last.")
    }
    if (call.returnType !in expectedAnswers) {
        throw PatchException("$patch: $where returns ${call.returnType}, expected $expectedAnswers.")
    }
    val actualAnswer = call.returnType
    val resultAt = at + 1
    val moveResultOp = when {
        actualAnswer in IG_WIDE_TYPES -> Opcode.MOVE_RESULT_WIDE
        actualAnswer.startsWith("L") || actualAnswer.startsWith("[") -> Opcode.MOVE_RESULT_OBJECT
        else -> Opcode.MOVE_RESULT
    }
    if (code.getOrNull(resultAt)?.opcode != moveResultOp) {
        throw PatchException("$patch: $where drops flag result.")
    }
    copiedSteps += at
    path += at
    path += resultAt
    val shared = path.zipWithNext().any { (from, to) -> predecessors[to] != setOf(from) }
    return IgFlagLoad(
        flag = flag,
        type = type,
        name = method.name,
        parameters = method.parameterTypes.map(CharSequence::toString),
        returnType = method.returnType,
        answer = actualAnswer,
        loadAt = loadAt,
        castAt = castAt,
        callAt = at,
        resultAt = resultAt,
        register = (code[resultAt] as OneRegisterInstruction).registerA,
        shared = shared,
        moveAt = moveAt,
        copiedSteps = copiedSteps,
    )
}

internal fun igAnswerFlagLoads(answers: List<Pair<IgFlagLoad, String>>) {
    answers.groupBy { (load, _) -> listOf(load.type, load.name, load.returnType, load.parameters) }.forEach { (_, inMethod) ->
        val first = inMethod.first().first
        val method = mutableClassDefBy(first.type).methods.single {
            it.name == first.name && it.returnType == first.returnType &&
                it.parameterTypes.map(CharSequence::toString) == first.parameters
        }
        val code = method.implementation!!.instructions.toList()
        class Write(val at: Int, val smali: String, val after: ExternalLabel?)
        val writes = inMethod.map { (load, hook) ->
            val wide = load.answer in IG_WIDE_TYPES
            val isObj = load.answer.startsWith("L") || load.answer.startsWith("[")
            val reg = load.register
            val moveRes = when {
                wide -> "move-result-wide"
                isObj -> "move-result-object"
                else -> "move-result"
            }
            val answered = """
                invoke-static/range { v$reg .. v${if (wide) reg + 1 else reg} }, $hook
                $moveRes v$reg
            """.trimIndent()
            if (!load.shared) {
                Write(load.resultAt + 1, answered, null)
            } else {
                // Preserve CFG execution order (never sort by instruction index across backward gotos).
                val orderedSteps = if (load.copiedSteps.isNotEmpty()) load.copiedSteps else listOfNotNull(load.castAt, load.moveAt, load.callAt)
                val ownRead = orderedSteps.joinToString("\n") { code[it].igCopyToSmali() }
                Write(
                    load.loadAt + 1,
                    """
                        $ownRead
                        $moveRes v$reg
                        $answered
                        goto/32 :zaxor_after_flag
                    """.trimIndent(),
                    ExternalLabel("zaxor_after_flag", code[load.resultAt + 1]),
                )
            }
        }
        writes.sortedByDescending { it.at }.forEach { w ->
            if (w.after == null) method.addInstructions(w.at, w.smali)
            else method.addInstructionsWithLabels(w.at, w.smali, w.after)
        }
    }
}

private fun Instruction.igCopyToSmali(): String {
    if (opcode in IG_MOVE_WIDES) {
        val m = this as TwoRegisterInstruction
        return "${opcode.name} v${m.registerA}, v${m.registerB}"
    }
    val ref = (this as ReferenceInstruction).reference.toString()
    return when (this) {
        is OneRegisterInstruction -> "${opcode.name} v$registerA, $ref"
        is RegisterRangeInstruction -> "${opcode.name} { v$startRegister .. v${startRegister + registerCount - 1} }, $ref"
        is FiveRegisterInstruction -> "${opcode.name} { ${igArgRegs().joinToString { "v$it" }} }, $ref"
        else -> throw PatchException("Instagram FlagLoad: Cannot copy instruction ${opcode.name}")
    }
}
