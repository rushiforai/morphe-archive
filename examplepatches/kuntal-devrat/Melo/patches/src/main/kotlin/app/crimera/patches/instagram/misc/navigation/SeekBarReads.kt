/*
 * Ported verbatim from southstar21-patches (https://github.com/southstar21dev/southstar21-patches)
 * for Melo. See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */
package app.crimera.patches.instagram.misc.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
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

internal const val SS21_SEEK_BAR_CLASS =
    "Lapp/southstar21/extension/instagram/liquidglass/ReelSeekBarConfig;"

internal const val SEEK_MIN_SECONDS_KEY = 0x82088b00291290L
internal const val SEEK_HIDDEN_KEY = 0x81088b001030edL
internal const val SEEK_KEY_LOADS = 4

private val SEEK_ANSWERS = mapOf(
    SEEK_MIN_SECONDS_KEY to ("J" to "$SS21_SEEK_BAR_CLASS->minSeconds(J)J"),
    SEEK_HIDDEN_KEY to ("Z" to "$SS21_SEEK_BAR_CLASS->hidden(Z)Z"),
)

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val MOVE_WIDES = setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16)
private const val READ_WITHIN = 6

internal fun hookSs21SeekBarReads(expected: Int) {
    val hits = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/")) return@classDefForEach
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
        val writes = methodReads.map { read -> read to mutable.getInstruction(read.resultAt + 1) }
        writes.sortedByDescending { it.first.loadAt }.forEach { (read, after) ->
            val moveResult = if (read.wide) "move-result-wide" else "move-result"
            val last = if (read.wide) read.result + 1 else read.result
            val resultRegs = if (read.wide) "v${read.result} .. v$last" else "v${read.result}"
            val steps = read.steps.joinToString("\n")
            mutable.addInstructionsWithLabels(
                read.loadAt + 1,
                """
                    $steps
                    $moveResult v${read.result}
                    invoke-static/range { $resultRegs }, ${read.hook}
                    $moveResult v${read.result}
                    goto/32 :after_read
                """.trimIndent(),
                ExternalLabel("after_read", after),
            )
        }
    }
}

private class SeekRead(
    val loadAt: Int,
    val resultAt: Int,
    val result: Int,
    val wide: Boolean,
    val steps: List<String>,
    val hook: String,
)

private fun Instruction.isSeekKey(): Boolean =
    opcode == Opcode.CONST_WIDE && (this as WideLiteralInstruction).wideLiteral in SEEK_ANSWERS

private fun Method.seekKeyReads(): List<SeekRead> {
    val code = implementation!!.instructions.toList()
    val offsets = IntArray(code.size)
    for (i in 1 until code.size) offsets[i] = offsets[i - 1] + code[i - 1].codeUnits
    val byOffset = offsets.withIndex().associate { (i, o) -> o to i }
    val out = mutableListOf<SeekRead>()
    code.forEachIndexed { loadAt, load ->
        if (!load.isSeekKey()) return@forEachIndexed
        val (returnType, hook) = SEEK_ANSWERS.getValue((load as WideLiteralInstruction).wideLiteral)
        val key = (load as OneRegisterInstruction).registerA
        var at = loadAt + 1
        val regs = mutableListOf(key, key + 1)
        val steps = mutableListOf<String>()
        var hops = 0
        while (hops < READ_WITHIN && at < code.size) {
            val ins = code[at]
            when {
                ins.opcode in GOTOS -> {
                    val target = byOffset[offsets[at] + (ins as OffsetInstruction).codeOffset]
                        ?: throw IllegalStateException("$name jumps off code")
                    at = target
                }
                ins.opcode == Opcode.CHECK_CAST -> {
                    val ref = (ins as ReferenceInstruction).reference.toString()
                    val r = (ins as OneRegisterInstruction).registerA
                    steps += "check-cast v$r, $ref"
                    at++
                }
                ins.opcode in MOVE_WIDES -> {
                    val move = ins as TwoRegisterInstruction
                    if (move.registerB == regs[0]) {
                        steps += "move-wide/16 v${move.registerA}, v${move.registerB}"
                        regs[0] = move.registerA
                        regs[1] = move.registerA + 1
                    }
                    at++
                }
                ins.opcode == Opcode.INVOKE_INTERFACE || ins.opcode == Opcode.INVOKE_VIRTUAL -> {
                    val call = ins as ReferenceInstruction
                    val ref = call.reference as MethodReference
                    if (ref.returnType == returnType && at + 1 < code.size) {
                        val moveRes = code[at + 1]
                        if (moveRes.opcode == Opcode.MOVE_RESULT || moveRes.opcode == Opcode.MOVE_RESULT_WIDE) {
                            val args = when (ins) {
                                is FiveRegisterInstruction -> listOf(
                                    ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG,
                                ).take(ins.registerCount)
                                is RegisterRangeInstruction -> (ins.startRegister until ins.startRegister + ins.registerCount).toList()
                                else -> emptyList()
                            }
                            val invokeName = if (ins.opcode == Opcode.INVOKE_INTERFACE) "invoke-interface/range" else "invoke-virtual/range"
                            if (args.isNotEmpty() && args == (args.first()..args.last()).toList()) {
                                steps += "$invokeName { v${args.first()} .. v${args.last()} }, $ref"
                            } else {
                                val invokeShort = if (ins.opcode == Opcode.INVOKE_INTERFACE) "invoke-interface" else "invoke-virtual"
                                steps += "$invokeShort { ${args.joinToString { "v$it" }} }, $ref"
                            }
                            out += SeekRead(
                                loadAt = loadAt,
                                resultAt = at + 1,
                                result = (moveRes as OneRegisterInstruction).registerA,
                                wide = returnType == "J",
                                steps = steps,
                                hook = hook,
                            )
                            break
                        }
                    }
                    at++
                }
                else -> at++
            }
            hops++
        }
    }
    return out
}
