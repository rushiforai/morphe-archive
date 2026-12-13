/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/HideDeliveryReceiptsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Drop outbound /t_dr_batch delivery receipts after holder drain

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val DELIVERY_ANCHORS = setOf(
    "send_delivery_receipt_batch",
    "DefaultSendDeliveryReceiptManager",
    "/t_dr_batch",
)

private data class DeliveryHookSite(val insertAt: Int, val scratchReg: Int)

private fun Instruction.writesReg(reg: Int): Boolean =
    opcode.setsRegister() && this is OneRegisterInstruction &&
        (registerA == reg || (opcode.setsWideRegister() && registerA + 1 == reg))

private fun Instruction.readsReg(reg: Int): Boolean {
    val name = opcode.toString()
    fun matches(r: Int) = r == reg || (("WIDE" in name || "LONG" in name || "DOUBLE" in name) && r + 1 == reg)
    return when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).any(::matches)
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).any(::matches)
        is ThreeRegisterInstruction -> matches(registerB) || matches(registerC) || (!opcode.setsRegister() && matches(registerA))
        is TwoRegisterInstruction -> matches(registerB) || ((!opcode.setsRegister() || "2ADDR" in name) && matches(registerA))
        is OneRegisterInstruction -> (!opcode.setsRegister() || opcode == Opcode.CHECK_CAST) && matches(registerA)
        else -> false
    }
}

private fun Method.findMonitorSafeDeliverySite(): DeliveryHookSite? {
    val impl = implementation ?: return null
    val code = impl.instructions.toList()
    if (code.isEmpty()) return null

    // Compute instruction code-unit offsets to verify try-blocks, CFG liveness & branch target safety
    val offsets = IntArray(code.size + 1)
    for (i in code.indices) offsets[i + 1] = offsets[i] + code[i].codeUnits
    val indexAt = HashMap<Int, Int>(code.size * 2)
    for (i in code.indices) indexAt[offsets[i]] = i

    val jumpTargets = HashSet<Int>()
    for (i in code.indices) {
        val ins = code[i]
        if (ins is OffsetInstruction && ins.opcode != Opcode.FILL_ARRAY_DATA) {
            indexAt[offsets[i] + ins.codeOffset]?.let(jumpTargets::add)
        }
    }

    val tries = impl.tryBlocks
    fun isProtected(idx: Int): Boolean {
        val addr = offsets[idx]
        return tries.any { addr in it.startCodeAddress until (it.startCodeAddress + it.codeUnitCount) }
    }

    fun isDeadAt(start: Int, reg: Int): Boolean {
        val pending = ArrayDeque<Int>().apply { add(start) }
        val seen = HashSet<Int>()
        while (pending.isNotEmpty()) {
            val i = pending.removeFirst()
            if (!seen.add(i)) continue
            val ins = code[i]
            if (ins.readsReg(reg)) return false
            if (ins.opcode.canThrow()) {
                val addr = offsets[i]
                for (tb in tries) {
                    if (addr in tb.startCodeAddress until (tb.startCodeAddress + tb.codeUnitCount)) {
                        for (h in tb.exceptionHandlers) {
                            val target = indexAt[h.handlerCodeAddress] ?: return false
                            pending.add(target)
                        }
                    }
                }
            }
            if (!ins.writesReg(reg)) {
                if (ins is OffsetInstruction && ins.opcode != Opcode.FILL_ARRAY_DATA) {
                    val landing = indexAt[offsets[i] + ins.codeOffset] ?: return false
                    if (ins.opcode == Opcode.PACKED_SWITCH || ins.opcode == Opcode.SPARSE_SWITCH) {
                        val payload = code[landing] as? SwitchPayload ?: return false
                        for (el in payload.switchElements) {
                            val t = indexAt[offsets[i] + el.offset] ?: return false
                            pending.add(t)
                        }
                    } else {
                        pending.add(landing)
                    }
                }
                if (ins.opcode.canContinue()) {
                    if (i + 1 >= code.size) return false
                    pending.add(i + 1)
                }
            }
        }
        return true
    }

    val maxLocal = minOf(localRegisterCount(), 16)
    val candidates = mutableListOf<DeliveryHookSite>()
    for (i in code.indices) {
        val ins = code[i]
        if (ins.opcode != Opcode.INVOKE_STATIC) continue
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        val held = ref.returnType
        if (!held.startsWith("L") || ref.parameterTypes.map { it.toString() } != listOf(held, held)) continue

        val moved = code.getOrNull(i + 1) ?: continue
        if (moved.opcode != Opcode.MOVE_RESULT_OBJECT) continue
        val batchReg = (moved as OneRegisterInstruction).registerA
        if (batchReg > 15) continue

        // Find the holder-clearing IPUT_OBJECT followed immediately by MONITOR_EXIT and IF_EQZ vBatch
        for (j in (i + 2) until minOf(code.size - 2, i + 14)) {
            val store = code[j]
            if (store.opcode != Opcode.IPUT_OBJECT) continue
            if (((store as? ReferenceInstruction)?.reference as? FieldReference)?.type != held) continue
            if (code[j + 1].opcode != Opcode.MONITOR_EXIT) continue
            val gate = j + 2
            val branch = code[gate]
            if (branch.opcode != Opcode.IF_EQZ || (branch as OneRegisterInstruction).registerA != batchReg) continue
            val insertAt = gate + 1
            if (insertAt >= code.size) continue
            if (isProtected(gate) || isProtected(insertAt)) continue
            if (insertAt in jumpTargets) continue
            val targetIdx = indexAt[offsets[gate] + (branch as OffsetInstruction).codeOffset]
            if (targetIdx == null || code[targetIdx].opcode != Opcode.RETURN_VOID) continue
            val deadReg = (0 until maxLocal).firstOrNull { r -> r != batchReg && isDeadAt(insertAt, r) } ?: continue
            candidates.add(DeliveryHookSite(insertAt, deadReg))
            break
        }
    }
    return candidates.singleOrNull()
}

@Suppress("unused")
val hideDeliveryReceiptsPatch = bytecodePatch(
    name = "Silent delivery receipt blocker",
    description = "Prevents Messenger from publishing /t_dr_batch delivery receipts after draining the batch safely (no queue pile-up). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_DELIVERY_RECEIPTS)

        val targets = mutableListOf<Triple<String, String, DeliveryHookSite>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (method in cls.methods) {
                if (AccessFlags.STATIC.isSet(method.accessFlags) ||
                    method.returnType != "V" ||
                    method.parameterTypes.size != 4 ||
                    method.parameterTypes[0].toString() != FB_USER_SESSION ||
                    method.implementation == null
                ) continue
                val strings = method.implementation!!.instructions.mapNotNull {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                }.toSet()
                if (!strings.containsAll(DELIVERY_ANCHORS)) continue
                val site = method.findMonitorSafeDeliverySite() ?: continue
                targets.add(Triple(cls.type, method.hookId(), site))
            }
        }

        if (targets.isEmpty()) {
            throw PatchException("Messenger hideDeliveryReceipts: Could not locate monitor-safe dead-register seam in DefaultSendDeliveryReceiptManager")
        }

        for ((clsType, methodId, site) in targets) {
            val mutable = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val r = site.scratchReg
            mutable.addInstructionsWithLabels(
                site.insertAt,
                """
                    invoke-static {}, $RUNTIME_CLASS->shouldHideDeliveryReceipts()Z
                    move-result v$r
                    if-eqz v$r, :stock_delivery
                    return-void
                """.trimIndent(),
                ExternalLabel("stock_delivery", mutable.getInstruction(site.insertAt)),
            )
        }
    }
}
