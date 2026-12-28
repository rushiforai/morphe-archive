/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Shared internal Locket patches.

package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.builder.BuilderTryBlock
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31t
import com.android.tools.smali.dexlib2.iface.ExceptionHandler
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val LAYOUT_KEYS = "Lme/toidicakhia/extension/locket/ui/LocketLayoutKeys;"
private const val CAMERA_CONTROLS =
    "Lme/toidicakhia/extension/locket/camera/LocketCameraControls;"

internal fun requireLocalRegisters(method: Method, minLocals: Int, label: String): Int {
    val implementation = method.implementation
        ?: throw PatchException("$label has no mutable implementation.")
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val paramRegisters = (if (isStatic) 0 else 1) + method.parameters.sumOf {
        if (it.type == "J" || it.type == "D") 2 else 1
    }
    val localRegisters = implementation.registerCount - paramRegisters
    if (localRegisters < minLocals) {
        throw PatchException(
            "Expected at least $minLocals local registers in $label, found $localRegisters.",
        )
    }
    return localRegisters
}

internal fun extractArgRegister(instruction: Instruction, argSlot: Int, label: String): Int = when (instruction) {
    is FiveRegisterInstruction -> {
        if (argSlot < 0 || argSlot >= instruction.registerCount) {
            throw PatchException(
                "Invalid argument slot $argSlot for 35c invoke in $label (registerCount=${instruction.registerCount}).",
            )
        }
        when (argSlot) {
            0 -> instruction.registerC
            1 -> instruction.registerD
            2 -> instruction.registerE
            3 -> instruction.registerF
            4 -> instruction.registerG
            else -> throw PatchException("Invalid argument slot $argSlot for 35c invoke in $label.")
        }
    }
    is RegisterRangeInstruction -> {
        if (argSlot < 0 || argSlot >= instruction.registerCount) {
            throw PatchException(
                "Invalid argument slot $argSlot for 3rc invoke in $label (registerCount=${instruction.registerCount}).",
            )
        }
        instruction.startRegister + argSlot
    }
    else -> throw PatchException(
        "Unexpected instruction type ${instruction.javaClass.simpleName} (${instruction.opcode}) in $label.",
    )
}

internal fun lastReturnVoidIndex(method: MutableMethod, label: String): Int {
    val implementation = method.implementation
        ?: throw PatchException("$label has no mutable implementation.")
    val returnIndex = implementation.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIndex < 0) {
        throw PatchException("$label has no return-void.")
    }
    return returnIndex
}

internal fun isRegisterClobbered(instructions: List<Instruction>, startIndex: Int,
    endExclusive: Int, targetReg: Int): Boolean = (startIndex until endExclusive).any { idx ->
    val insn = instructions[idx]
    val regA = (insn as? OneRegisterInstruction)?.registerA
    (insn.opcode.setsRegister() && regA == targetReg) ||
        (insn.opcode.setsWideRegister() && regA == targetReg - 1)
}

private val BOOLEAN_SETTING_OPCODES = setOf(Opcode.IGET_BOOLEAN, Opcode.SGET_BOOLEAN, Opcode.AGET_BOOLEAN, Opcode.MOVE,
    Opcode.MOVE_FROM16, Opcode.MOVE_16, Opcode.MOVE_RESULT, Opcode.XOR_INT, Opcode.XOR_INT_2ADDR, Opcode.XOR_INT_LIT8,
    Opcode.XOR_INT_LIT16, Opcode.OR_INT, Opcode.OR_INT_2ADDR, Opcode.OR_INT_LIT8, Opcode.OR_INT_LIT16, Opcode.AND_INT,
    Opcode.AND_INT_2ADDR, Opcode.AND_INT_LIT8, Opcode.AND_INT_LIT16, Opcode.INSTANCE_OF, Opcode.CMPL_FLOAT,
    Opcode.CMPG_FLOAT, Opcode.CMPL_DOUBLE, Opcode.CMPG_DOUBLE, Opcode.CMP_LONG)

internal fun isBooleanSettingWrite(instruction: Instruction, targetReg: Int): Boolean {
    if ((instruction as? OneRegisterInstruction)?.registerA != targetReg) return false
    return when (instruction.opcode) {
        Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST ->
            (instruction as? NarrowLiteralInstruction)?.narrowLiteral.let { it == 0 || it == 1 }
        in BOOLEAN_SETTING_OPCODES -> true
        else -> false
    }
}

private fun localRegisterCount(method: Method): Int? {
    val implementation = method.implementation ?: return null
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val paramRegisters = (if (isStatic) 0 else 1) + method.parameters.sumOf {
        if (it.type == "J" || it.type == "D") 2 else 1
    }
    return implementation.registerCount - paramRegisters
}

private fun isWideOperandOpcode(opcode: Opcode): Boolean {
    val name = opcode.name
    return name.contains("wide") || name.contains("long") || name.contains("double")
}

private fun readsRegisterConservative(insn: Instruction, reg: Int): Boolean {
    val opcode = insn.opcode
    val isTwoAddr = opcode.name.endsWith("/2addr")
    val isWide = isWideOperandOpcode(opcode)
    fun matches(srcReg: Int): Boolean = srcReg == reg || (isWide && srcReg == reg - 1)

    if ((!opcode.setsRegister() || isTwoAddr) && insn is OneRegisterInstruction && matches(insn.registerA)) {
        return true
    }
    return when {
        insn is TwoRegisterInstruction && matches(insn.registerB) -> true
        insn is ThreeRegisterInstruction && matches(insn.registerC) -> true
        insn is FiveRegisterInstruction -> {
            val regs = intArrayOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            (0 until insn.registerCount).any { regs[it] == reg }
        }
        insn is RegisterRangeInstruction ->
            reg in insn.startRegister until (insn.startRegister + insn.registerCount)
        else -> false
    }
}

private fun overwritesRegister(insn: Instruction, reg: Int): Boolean {
    if (insn.opcode.name.endsWith("/2addr")) return false
    val regA = (insn as? OneRegisterInstruction)?.registerA ?: return false
    return if (insn.opcode.setsWideRegister()) {
        regA == reg || regA == reg - 1
    } else {
        insn.opcode.setsRegister() && regA == reg
    }
}

private val RETURN_OR_THROW_OPCODES = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE,
    Opcode.RETURN_OBJECT, Opcode.THROW)

private val CONDITIONAL_BRANCH_OPCODES = setOf(Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT,
    Opcode.IF_LE, Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ)

internal fun isLocalRegisterDeadAfter(method: Method, instructions: List<Instruction>,
    startIndex: Int, candidateReg: Int): Boolean {
    val locals = localRegisterCount(method) ?: return false
    if (candidateReg !in 0 until locals || startIndex !in instructions.indices) return false
    val implementation = method.implementation ?: return false

    val offsets = IntArray(instructions.size)
    val offsetToIndex = HashMap<Int, Int>(instructions.size)
    var offset = 0
    for (i in instructions.indices) {
        offsets[i] = offset
        offsetToIndex[offset] = i
        offset += instructions[i].codeUnits
    }

    fun resolveBranchTarget(idx: Int, insn: OffsetInstruction): Int? = if (insn is BuilderOffsetInstruction) {
        insn.target.location.index.takeIf { it in instructions.indices }
    } else {
        offsetToIndex[offsets[idx] + insn.codeOffset]
    }

    fun resolveTryHandlers(tryBlock: TryBlock<out ExceptionHandler>, idx: Int): List<Int>? {
        if (tryBlock is BuilderTryBlock) {
            val start = tryBlock.start.location.index
            val end = tryBlock.end.location.index
            if (idx !in start until end) return emptyList()
            val handlerIdx = tryBlock.exceptionHandler.handler.location.index
            return if (handlerIdx in instructions.indices) listOf(handlerIdx) else null
        }
        val start = tryBlock.startCodeAddress
        val end = start + tryBlock.codeUnitCount
        if (offsets[idx] !in start until end) return emptyList()
        return buildList {
            for (handler in tryBlock.exceptionHandlers) {
                add(offsetToIndex[handler.handlerCodeAddress] ?: return null)
            }
        }
    }

    val tryBlocks = implementation.tryBlocks
    val visited = BooleanArray(instructions.size)
    val worklist = ArrayDeque<Int>()
    worklist.add(startIndex)

    while (worklist.isNotEmpty()) {
        val idx = worklist.removeLast()
        if (idx !in instructions.indices) return false
        if (visited[idx]) continue
        visited[idx] = true

        val insn = instructions[idx]
        if (readsRegisterConservative(insn, candidateReg)) return false
        if (overwritesRegister(insn, candidateReg)) continue

        val opcode = insn.opcode
        if (opcode.canThrow()) {
            for (tryBlock in tryBlocks) {
                val handlers = resolveTryHandlers(tryBlock, idx) ?: return false
                for (handlerIdx in handlers) {
                    if (!visited[handlerIdx]) worklist.add(handlerIdx)
                }
            }
        }

        if (opcode in RETURN_OR_THROW_OPCODES) continue

        when (opcode) {
            Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32 -> {
                val target = (insn as? OffsetInstruction)?.let { resolveBranchTarget(idx, it) } ?: return false
                worklist.add(target)
            }
            Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH -> {
                val switchInsn = insn as? OffsetInstruction ?: return false
                val payloadIdx = resolveBranchTarget(idx, switchInsn) ?: return false
                val payload = instructions[payloadIdx]
                if (payload !is SwitchPayload) return false
                if (switchInsn is BuilderInstruction31t && payload is BuilderSwitchPayload) {
                    for (element in payload.switchElements) {
                        val target = element.target.location.index
                        if (target !in instructions.indices) return false
                        worklist.add(target)
                    }
                } else {
                    for (element in payload.switchElements) {
                        val target = offsetToIndex[offsets[idx] + element.offset] ?: return false
                        worklist.add(target)
                    }
                }
                if (idx + 1 < instructions.size) worklist.add(idx + 1)
            }
            else -> {
                if (insn is OffsetInstruction && opcode in CONDITIONAL_BRANCH_OPCODES) {
                    val target = resolveBranchTarget(idx, insn) ?: return false
                    worklist.add(target)
                }
                if (idx + 1 >= instructions.size) return false
                worklist.add(idx + 1)
            }
        }
    }
    return true
}

internal fun findDeadLowLocalRegister(method: Method, instructions: List<Instruction>, startIndex: Int,
    preferred: Int = 2, excluded: Set<Int> = emptySet()): Int? {
    val locals = localRegisterCount(method) ?: return null
    val candidates = (listOf(preferred) + (0 until minOf(16, locals))).distinct()
    return candidates.firstOrNull { reg ->
        reg in 0 until minOf(16, locals) &&
            reg !in excluded &&
            isLocalRegisterDeadAfter(method, instructions, startIndex, reg)
    }
}

// Unnamed, so it is applied with the settings and never listed.
private val locketLayoutKeysPatch = patch(
    description = "Prepares the layout keys when LocketApplication starts.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(0, "invoke-static {}, $LAYOUT_KEYS->prepare()V")
    }
}

internal val locketSettingsInitPatch = patch(
    description = "Initializes LocketSettings when LocketApplication starts.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketLayoutKeysPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static/range {p0 .. p0}, $SETTINGS->init(Landroid/content/Context;)V")
        }
    }
}

internal val locketCameraControlsPatch = patch(
    description = "Forwards camera control visibility updates to LocketCameraControls.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LocketCameraControlVisibilityFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 2, "Lo12;->a")
            addInstructions(
                0,
                """
                    move/from16 v0, p0
                    move-object/from16 v1, p3
                    invoke-static {v0, v1}, $CAMERA_CONTROLS->onCameraControlVisibility(ZLjava/lang/Object;)V
                """.trimIndent(),
            )
        }
    }
}
