/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/ShowRecoveryCodePatch.kt
package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.branchTarget
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.nio.ByteBuffer
import java.nio.ByteOrder

private fun resolveFrscIds(bytes: ByteArray, wanted: Set<String>): Map<String, Set<Int>> {
    if (bytes.size < 16) return emptyMap()
    if (bytes[0] != 'F'.code.toByte() || bytes[1] != 'R'.code.toByte() ||
        bytes[2] != 'S'.code.toByte() || bytes[3] != 'C'.code.toByte()
    ) return emptyMap()
    val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    val numRanges = buf.getInt(4)
    val offTable = buf.getInt(8)
    val out = HashMap<String, MutableSet<Int>>()
    for (i in 0 until numRanges) {
        val base = 12 + i * 6
        if (base + 6 > bytes.size) break
        val startOffset = buf.getShort(base).toInt() and 0xFFFF
        val count = buf.getShort(base + 2).toInt() and 0xFFFF
        val strIdx = buf.getShort(base + 4).toInt() and 0xFFFF
        for (j in 0 until count) {
            val tablePos = offTable + (strIdx + j) * 4
            if (tablePos + 4 > bytes.size) break
            val sOff = buf.getInt(tablePos)
            if (sOff < 0 || sOff + 2 > bytes.size) continue
            val sLen = buf.getShort(sOff).toInt() and 0xFFFF
            if (sOff + 2 + sLen > bytes.size) continue
            val text = String(bytes, sOff + 2, sLen, Charsets.UTF_8)
            if (text in wanted) {
                out.getOrPut(text) { HashSet() }.add(0x7f140000 + startOffset + j)
            }
        }
    }
    return out
}

private val SHARED_ROW_BLOCK = listOf(
    Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.CONST_4, Opcode.MOVE_OBJECT, Opcode.MOVE_FROM16,
    Opcode.MOVE_FROM16, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT,
    Opcode.INVOKE_VIRTUAL,
)

@Suppress("unused")
val showRecoveryCodePatch = patch(
    name = "Show 40-character recovery code",
    description = "Restores the 40-character recovery code row inside end-to-end encrypted Message Storage settings (resolved dynamically from FRSC strings). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SHOW_RECOVERY_CODE)

        val frscFile = resourceFile("assets/strings/default.frsc")
        if (!frscFile.isFile) {
            throw PatchException("Messenger showRecoveryCode: Missing assets/strings/default.frsc")
        }
        val ids = resolveFrscIds(
            frscFile.readBytes(),
            setOf("More options", "Generate 40-character code"),
        )
        val moreOptionsIds = ids["More options"].orEmpty()
        if (moreOptionsIds.isEmpty()) {
            throw PatchException("Messenger showRecoveryCode: Could not resolve 'More options' FRSC ID")
        }
        val recoveryCodeIds = ids["Generate 40-character code"].orEmpty()
        if (recoveryCodeIds.isEmpty()) {
            throw PatchException("Messenger showRecoveryCode: Could not resolve 'Generate 40-character code' FRSC ID")
        }

        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            // 590.0.0.61.199 moved the "[[learn-more-backups]]" string into a separate string-table class, so the
            // class-level string anchor is no longer reliable. The resolved resource-id pair below is the real anchor.
            for (m in cls.methods) {
                if (m.name != "render" || m.parameterTypes.size != 1 || m.implementation == null) continue
                var hasMore = false
                var hasRecovery = false
                for (ins in m.implementation!!.instructions) {
                    if (ins.opcode == Opcode.CONST) {
                        val lit = (ins as NarrowLiteralInstruction).narrowLiteral
                        if (lit in moreOptionsIds) hasMore = true
                        if (lit in recoveryCodeIds) hasRecovery = true
                    }
                }
                if (hasMore && hasRecovery) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger showRecoveryCode: Could not find Message Storage render method")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        var hooked = false
        for (i in code.indices) {
            if (code[i].opcode != Opcode.IF_EQZ) continue
            val elseIdx = code.branchTarget(i)
            if (elseIdx <= i + 4 || elseIdx + 4 >= code.size) continue
            // Validate then-arm loads a "More options" ID and else-arm loads a "Generate 40-character code" ID
            val thenConst = code[i + 1]
            val elseConst = code[elseIdx]
            if (thenConst.opcode != Opcode.CONST || elseConst.opcode != Opcode.CONST) continue
            if ((thenConst as NarrowLiteralInstruction).narrowLiteral !in moreOptionsIds) continue
            val recoveryCodeId = (elseConst as NarrowLiteralInstruction).narrowLiteral
            if (recoveryCodeId !in recoveryCodeIds) continue
            val thenLabelCall = code[i + 2]
            val thenLabelMv = code[i + 3]
            if (thenLabelCall.opcode != Opcode.INVOKE_STATIC || thenLabelMv.opcode != Opcode.MOVE_RESULT_OBJECT) continue
            val labelRef = (thenLabelCall as ReferenceInstruction).reference as MethodReference
            val labelRegs = thenLabelCall.invokeRegisters()
            if (labelRegs.size != 2 || labelRegs.any { it >= 16 }) continue
            val idReg = (thenConst as OneRegisterInstruction).registerA
            val strReg = (thenLabelMv as OneRegisterInstruction).registerA
            val flagReg = (code[i] as OneRegisterInstruction).registerA
            if (idReg >= 16 || strReg >= 16 || flagReg >= 16) continue

            val origThen = m.getInstruction(i + 1)
            val recoveryHex = "0x" + Integer.toHexString(recoveryCodeId)

            // Pattern C (591+): both arms load a label and a lambda case, then share one block that builds and adds the row.
            val join = i + 5
            val shared = (join..join + 9).map { code.getOrNull(it) }
            if (shared.map { it?.opcode } == SHARED_ROW_BLOCK &&
                code.getOrNull(elseIdx + 4)?.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16) &&
                code.branchTarget(elseIdx + 4) == join &&
                code[i + 4] is NarrowLiteralInstruction && code[elseIdx + 3] is NarrowLiteralInstruction
            ) {
                fun reg(n: Int) = "v" + (shared[n] as OneRegisterInstruction).registerA
                fun ref(n: Int) = (shared[n] as ReferenceInstruction).reference.toString()
                fun move(n: Int) = (shared[n] as TwoRegisterInstruction).let { "v${it.registerA}, v${it.registerB}" }
                val caseReg = (code[elseIdx + 3] as OneRegisterInstruction).registerA
                val case = (code[elseIdx + 3] as NarrowLiteralInstruction).narrowLiteral
                val init = shared[1]!!.invokeRegisters().joinToString(", ") { "v$it" }
                val build = shared[7]!!.invokeRegisters()
                val append = shared[9]!!.invokeRegisters().joinToString(", ") { "v$it" }
                // Every register written here is written again by the stock arm and the shared block that follow.
                m.addInstructionsWithLabels(
                    i + 1,
                    """
                        invoke-static {}, $PRIVACY_SAFETY_CLASS->shouldShowRecoveryCodeRow()Z
                        move-result v$flagReg
                        if-eqz v$flagReg, :skip_recovery_row
                        const v$idReg, $recoveryHex
                        invoke-static {v${labelRegs[0]}, v$idReg}, $labelRef
                        move-result-object v$strReg
                        const/16 v$caseReg, $case
                        new-instance ${reg(0)}, ${ref(0)}
                        invoke-direct {$init}, ${ref(1)}
                        const/4 ${reg(2)}, 0x0
                        move-object ${move(3)}
                        move/from16 ${move(4)}
                        move/from16 ${move(5)}
                        move-object/from16 ${move(6)}
                        invoke-static/range {v${build.first()} .. v${build.last()}}, ${ref(7)}
                        move-result-object ${reg(8)}
                        invoke-virtual {$append}, ${ref(9)}
                    """.trimIndent(),
                    ExternalLabel("skip_recovery_row", origThen),
                )
                hooked = true
                break
            }

            // Pattern A (588/589): const rowCode + invoke-static 4-arg addRef
            val thenRowConst = code[i + 4]
            val thenAddCall = code[i + 5]
            val elseRowConst = code.getOrNull(elseIdx + 3)
            if (thenAddCall.opcode == Opcode.INVOKE_STATIC && elseRowConst is NarrowLiteralInstruction) {
                val addRef = (thenAddCall as ReferenceInstruction).reference as MethodReference
                val addRegs = thenAddCall.invokeRegisters()
                val codeReg = (thenRowConst as OneRegisterInstruction).registerA
                if (addRegs.size == 4 && codeReg < 16 && addRegs.all { it < 16 }) {
                    val rowCodeHex = "0x" + Integer.toHexString(elseRowConst.narrowLiteral)
                    m.addInstructionsWithLabels(
                        i + 1,
                        """
                            invoke-static {}, $PRIVACY_SAFETY_CLASS->shouldShowRecoveryCodeRow()Z
                            move-result v$flagReg
                            if-eqz v$flagReg, :skip_recovery_row
                            const v$idReg, $recoveryHex
                            invoke-static {v${labelRegs[0]}, v$idReg}, $labelRef
                            move-result-object v$strReg
                            const v$codeReg, $rowCodeHex
                            invoke-static {v${addRegs[0]}, v${addRegs[1]}, v$strReg, v$codeReg}, $addRef
                        """.trimIndent(),
                        ExternalLabel("skip_recovery_row", origThen),
                    )
                    hooked = true
                    break
                }
            }

            // Pattern B (590+): const lambdaCase + new-instance lambda + invoke-direct(this, case) -> shared const/4 null + buildRow + list.add(row)
            val elseCaseConst = code.getOrNull(elseIdx + 3)
            val elseNewInst = code.getOrNull(elseIdx + 4)
            val elseInitCall = code.getOrNull(elseIdx + 5)
            val thenNewInst = code.getOrNull(i + 5)
            val thenInitCall = code.getOrNull(i + 6)
            val thenNullConst = code.getOrNull(i + 7)
            val thenBuildCall = code.getOrNull(i + 8)
            val thenBuildMv = code.getOrNull(i + 9)
            val thenAppendCall = code.getOrNull(i + 10)
            if (elseCaseConst is NarrowLiteralInstruction &&
                elseNewInst?.opcode == Opcode.NEW_INSTANCE &&
                elseInitCall?.opcode == Opcode.INVOKE_DIRECT &&
                thenNewInst?.opcode == Opcode.NEW_INSTANCE &&
                thenInitCall?.opcode == Opcode.INVOKE_DIRECT &&
                thenNullConst?.opcode == Opcode.CONST_4 &&
                thenBuildCall?.opcode == Opcode.INVOKE_STATIC &&
                thenBuildMv?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                thenAppendCall?.opcode == Opcode.INVOKE_VIRTUAL
            ) {
                val elseLambdaType = (elseNewInst as ReferenceInstruction).reference.toString()
                val elseInitRef = (elseInitCall as ReferenceInstruction).reference as MethodReference
                val elseInitRegs = elseInitCall.invokeRegisters()
                val buildRef = (thenBuildCall as ReferenceInstruction).reference as MethodReference
                val buildRegs = thenBuildCall.invokeRegisters()
                val appendRef = (thenAppendCall as ReferenceInstruction).reference as MethodReference
                val appendRegs = thenAppendCall.invokeRegisters()
                val lambdaReg = (elseNewInst as OneRegisterInstruction).registerA
                val nullReg = (thenNullConst as OneRegisterInstruction).registerA
                val rowReg = (thenBuildMv as OneRegisterInstruction).registerA
                if (elseInitRegs.size == 3 && buildRegs.size == 4 && appendRegs.size == 2 &&
                    lambdaReg < 16 && nullReg < 16 && rowReg < 16 &&
                    elseInitRegs.all { it < 16 } && buildRegs.all { it < 16 } && appendRegs.all { it < 16 } &&
                    elseInitRegs[0] == lambdaReg && buildRegs[0] == strReg && buildRegs[1] == nullReg && buildRegs[2] == lambdaReg
                ) {
                    val caseHex = "0x" + Integer.toHexString(elseCaseConst.narrowLiteral)
                    m.addInstructionsWithLabels(
                        i + 1,
                        """
                            invoke-static {}, $PRIVACY_SAFETY_CLASS->shouldShowRecoveryCodeRow()Z
                            move-result v$flagReg
                            if-eqz v$flagReg, :skip_recovery_row
                            const v$idReg, $recoveryHex
                            invoke-static {v${labelRegs[0]}, v$idReg}, $labelRef
                            move-result-object v$strReg
                            const v$idReg, $caseHex
                            new-instance v$lambdaReg, $elseLambdaType
                            invoke-direct {v$lambdaReg, v${elseInitRegs[1]}, v$idReg}, $elseInitRef
                            const/4 v$nullReg, 0x0
                            invoke-static {v$strReg, v$nullReg, v$lambdaReg, v${buildRegs[3]}}, $buildRef
                            move-result-object v$rowReg
                            invoke-virtual {v${appendRegs[0]}, v$rowReg}, $appendRef
                        """.trimIndent(),
                        ExternalLabel("skip_recovery_row", origThen),
                    )
                    hooked = true
                    break
                }
            }
        }
        if (!hooked) {
            throw PatchException("Messenger showRecoveryCode: Could not match More options / 40-char code branch")
        }
    }
}
