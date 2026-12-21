package app.southstar21.patches.instagram.layout.liquidglass

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import app.southstar21.patches.instagram.shared.isOwnCode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val SEEK_BAR_CLASS =
    "Lapp/southstar21/extension/instagram/liquidglass/ReelSeekBarConfig;"

/**
 * The server setting (ig_android_iv_video_scrubber) behind the seek bar under a reel, on 459: the
 * shortest ordinary reel that gets one, in seconds, loaded three times (whether a reel gets the bar,
 * whether its bar is the kind hidden until a hold, and the Reels progress controller's limits),
 * and whether a short reel's bar is that hidden kind, loaded once. Two of the loads share one read
 * call with other settings (the ads' own values), picked in a branch before it.
 */
internal const val SEEK_MIN_SECONDS_KEY = 0x82088b00291290L
internal const val SEEK_HIDDEN_KEY = 0x81088b001030edL
internal const val SEEK_KEY_LOADS = 4

/** What each key's read answers, and the extension method its value goes through. */
private val SEEK_ANSWERS = mapOf(
    SEEK_MIN_SECONDS_KEY to ("J" to "$SEEK_BAR_CLASS->minSeconds(J)J"),
    SEEK_HIDDEN_KEY to ("Z" to "$SEEK_BAR_CLASS->hidden(Z)Z"),
)

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val MOVE_WIDES = setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16)

/** How many gotos, casts and moves may stand between a key's load and its read. */
private const val READ_WITHIN = 6

/**
 * Hands the value of every read of the seek bar settings to the extension.
 *
 * Each load of a key gets a read of its own, put straight after the load: a copy of the steps
 * that took the key to its read (the cast, a move of the key, the call), then the extension with
 * the value, then a jump past the original read. The original read stays as it was for every
 * other way into it (the ads' values, loaded in a branch and read in the same place), and nothing
 * comes between a key's load and its read but what Instagram had there. Other patch bundles
 * (HushGram's Keep a seek bar on Reels) look for exactly that shape from the same loads: a call
 * of ours in between made them refuse to patch.
 *
 * Nothing is changed unless exactly [expected] loads are found, each with its read in reach.
 */
internal fun BytecodePatchContext.hookSeekBarReads(expected: Int) {
    val hits = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (isOwnCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.implementation?.instructions?.any { it.isSeekKey() } == true) hits += classDef to method
        }
    }
    val reads = hits.map { (classDef, method) -> Triple(classDef, method, method.seekKeyReads()) }
    val found = reads.sumOf { it.third.size }
    check(found == expected) { "$found of $expected seek bar setting loads found" }
    for ((classDef, method, methodReads) in reads) {
        val mutable = mutableClassDefBy(classDef).methods.first {
            it.name == method.name && it.returnType == method.returnType &&
                it.parameterTypes.map { p -> p.toString() } == method.parameterTypes.map { p -> p.toString() }
        }
        // Worked out on the method as found, then written last first, so no write moves another's
        // place. The instruction after each read is taken before anything is written.
        val writes = methodReads.map { read -> read to mutable.getInstruction(read.resultAt + 1) }
        writes.sortedByDescending { it.first.loadAt }.forEach { (read, after) ->
            val moveResult = if (read.wide) "move-result-wide" else "move-result"
            val last = if (read.wide) read.result + 1 else read.result
            mutable.addInstructionsWithLabels(
                read.loadAt + 1,
                """
                    ${read.steps.joinToString("\n")}
                    $moveResult v${read.result}
                    invoke-static/range { v${read.result} .. v$last }, ${read.hook}
                    $moveResult v${read.result}
                    goto/32 :after_seek_read
                """,
                ExternalLabel("after_seek_read", after),
            )
        }
    }
}

private fun Instruction.isSeekKey() = opcode == Opcode.CONST_WIDE && (this as WideLiteralInstruction).wideLiteral in SEEK_ANSWERS

/**
 * A key's load and the read it feeds: the steps that take the key there (as smali, to be copied),
 * the read's move-result, the register it fills, whether that's a long, and the extension method
 * for the value.
 */
private class SeekKeyRead(
    val loadAt: Int,
    val steps: List<String>,
    val resultAt: Int,
    val result: Int,
    val wide: Boolean,
    val hook: String,
)

private fun Method.seekKeyReads(): List<SeekKeyRead> {
    val code = implementation!!.instructions.toList()
    val addresses = IntArray(code.size + 1)
    code.forEachIndexed { i, ins -> addresses[i + 1] = addresses[i] + ins.codeUnits }
    return code.indices.filter { code[it].isSeekKey() }.map { loadAt -> seekKeyRead(code, addresses, loadAt) }
}

private fun Method.seekKeyRead(code: List<Instruction>, addresses: IntArray, loadAt: Int): SeekKeyRead {
    val key = (code[loadAt] as WideLiteralInstruction).wideLiteral
    val (answer, hook) = SEEK_ANSWERS.getValue(key)
    val where = "$definingClass->$name loads ${key.toString(16)}"
    var register = (code[loadAt] as OneRegisterInstruction).registerA
    val steps = mutableListOf<String>()
    var at = loadAt + 1
    var walked = 0
    while (true) {
        check(++walked <= READ_WITHIN) { "$where with no read of it in reach" }
        val ins = code.getOrNull(at) ?: error("$where and runs off the method")
        when (ins.opcode) {
            in GOTOS -> {
                val target = addresses[at] + (ins as OffsetInstruction).codeOffset
                at = addresses.indexOf(target)
                check(at in code.indices) { "$where and jumps out of the method" }
                continue
            }

            Opcode.CHECK_CAST -> {
                val cast = (ins as OneRegisterInstruction).registerA
                check(cast != register && cast != register + 1) { "$where and casts the key's register" }
                steps += "check-cast v$cast, ${(ins as ReferenceInstruction).reference}"
            }

            in MOVE_WIDES -> {
                val move = ins as TwoRegisterInstruction
                check(move.registerB == register) { "$where and moves another register before reading it" }
                steps += "${smaliName(ins.opcode)} v${move.registerA}, v${move.registerB}"
                register = move.registerA
            }

            else -> break
        }
        at++
    }
    val call = code[at]
    val ref = (call as? ReferenceInstruction)?.reference as? MethodReference ?: error("$where with no call after it")
    val arguments = when (call) {
        is RegisterRangeInstruction -> (call.startRegister until call.startRegister + call.registerCount).toList()

        is FiveRegisterInstruction -> listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)
            .take(call.registerCount)

        else -> emptyList()
    }
    check(arguments.takeLast(2) == listOf(register, register + 1) && ref.parameterTypes.lastOrNull()?.toString() == "J") {
        "$where and then calls ${ref.definingClass}->${ref.name} without it last"
    }
    check(ref.returnType == answer) { "$where for ${ref.name}, which answers ${ref.returnType}, not $answer" }
    steps += when (call) {
        is RegisterRangeInstruction -> "${smaliName(call.opcode)} { v${arguments.first()} .. v${arguments.last()} }, $ref"
        else -> "${smaliName(call.opcode)} { ${arguments.joinToString { "v$it" }} }, $ref"
    }
    val wide = answer == "J"
    val resultAt = at + 1
    val moveResult = code.getOrNull(resultAt)
    check(moveResult?.opcode == (if (wide) Opcode.MOVE_RESULT_WIDE else Opcode.MOVE_RESULT)) { "$where and drops the answer" }
    check(resultAt + 1 < code.size) { "$where and ends right after the read" }
    return SeekKeyRead(loadAt, steps, resultAt, (moveResult as OneRegisterInstruction).registerA, wide, hook)
}

/** The opcode as smali writes it ("invoke-interface/range"), from dexlib's own name for it. */
private fun smaliName(opcode: Opcode): String = opcode.name
