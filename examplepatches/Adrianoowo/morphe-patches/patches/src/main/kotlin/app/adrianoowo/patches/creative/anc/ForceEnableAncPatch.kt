package app.adrianoowo.patches.creative.anc

import app.adrianoowo.patches.creative.shared.Constants.COMPATIBILITY_CREATIVE
import app.adrianoowo.patches.creative.shared.DashboardModuleClickFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val forceEnableAncPatch = patch(
    name = "Force enable ANC controls",
    description = "Bypasses faulty in-ear/TWS checks blocking ANC controls (e.g. Aurvana Ace 3) and always sends ANC mode commands on slider release.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CREATIVE)

    execute {
        // 1. Force EarDetectionInfo.state to 3 (both earbuds in ear) while preserving isOn.
        EarDetectionInfoInitFingerprint.method.apply {
            val statePutIndex = EarDetectionInfoInitFingerprint.instructionMatches.first().index
            addInstruction(statePutIndex, "const/4 p2, 0x3")
        }

        // 2. Never show the coverAmbientControls overlay or popBackStack() inside NoiseControlFragment.
        NoiseControlObserverFingerprint.method.apply {
            val insns = instructions
            val coverFlagIndices = mutableListOf<Pair<Int, Int>>()
            val airohaBoolIndices = mutableListOf<Pair<Int, Int>>()

            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode == Opcode.CONST_STRING) {
                    val str = ((insn as ReferenceInstruction).reference as? StringReference)?.string
                    if (str == "coverAmbientControls") {
                        for (j in (i + 1)..minOf(i + 4, insns.lastIndex)) {
                            if (insns[j].opcode == Opcode.IF_EQZ) {
                                val reg = (insns[j] as OneRegisterInstruction).registerA
                                coverFlagIndices += j to reg
                                break
                            }
                        }
                    }
                } else if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                    val mref = (insn as ReferenceInstruction).reference as? MethodReference
                    if (mref?.name == "popBackStack") {
                        // Check if this popBackStack belongs to the Airoha Lnh/a;->f:Z block (no coverAmbientControls nearby).
                        val hasCoverStringNearby = (maxOf(0, i - 16) until i).any { idx ->
                            insns[idx].opcode == Opcode.CONST_STRING &&
                                ((insns[idx] as ReferenceInstruction).reference as? StringReference)?.string == "coverAmbientControls"
                        }
                        if (!hasCoverStringNearby) {
                            for (j in maxOf(0, i - 18) until i) {
                                val candidate = insns[j]
                                if (candidate.opcode == Opcode.IGET_BOOLEAN) {
                                    val fref = (candidate as ReferenceInstruction).reference as? FieldReference
                                    if (fref?.type == "Z") {
                                        val reg = (candidate as OneRegisterInstruction).registerA
                                        airohaBoolIndices += j to reg
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Apply edits in descending index order so earlier instruction indices stay valid.
            val combinedEdits = (coverFlagIndices.map { Triple(it.first, it.second, false) } +
                airohaBoolIndices.map { Triple(it.first, it.second, true) })
                .distinctBy { it.first }
                .sortedByDescending { it.first }

            for ((index, reg, isReplace) in combinedEdits) {
                if (isReplace) {
                    replaceInstruction(index, "const/4 v$reg, 0x1")
                } else {
                    addInstruction(index, "const/4 v$reg, 0x0")
                }
            }
        }

        // 3a. Keep the Dashboard Noise Control tile enabled when EarDetectionInfo updates (f9/d.invoke).
        DashboardEarDetectionCardFingerprint.method.apply {
            val constZeroIndex = DashboardEarDetectionCardFingerprint.instructionMatches[7].index
            val reg = getInstruction<OneRegisterInstruction>(constZeroIndex).registerA
            replaceInstruction(constZeroIndex, "const/4 v$reg, 0x1")
        }

        // 3b. Keep the Dashboard Noise Control tile enabled when TWS state updates (DashboardFragment.N).
        DashboardNoiseControlTileUpdateFingerprint.method.apply {
            val constZeroIndex = DashboardNoiseControlTileUpdateFingerprint.instructionMatches[3].index
            val reg = getInstruction<OneRegisterInstruction>(constZeroIndex).registerA
            replaceInstruction(constZeroIndex, "const/4 v$reg, 0x1")
        }

        // 3c. Keep the Dashboard Noise Control tile enabled for Airoha devices (DashboardFragment.K).
        DashboardAirohaObserverFingerprint.method.apply {
            val igetIndex = DashboardAirohaObserverFingerprint.instructionMatches[4].index
            val reg = getInstruction<OneRegisterInstruction>(igetIndex).registerA
            replaceInstruction(igetIndex, "const/4 v$reg, 0x1")
        }

        // 4. Always open NoiseControlFragment when tapping the Noise Control card (aa/j.invoke).
        DashboardModuleClickFingerprint.method.apply {
            val insns = instructions
            val editIndices = mutableListOf<Pair<Int, Int>>()

            // First guard: MegapodsP2 check (mVar5.f12368g)
            val megapodCheckIndex = DashboardModuleClickFingerprint.instructionMatches[1].index
            val megapodReg = getInstruction<OneRegisterInstruction>(megapodCheckIndex).registerA
            editIndices += megapodCheckIndex to megapodReg

            // Second guard: generic Noise Control check right after "ambientControlNotAvailable"
            val ancStringIndex = DashboardModuleClickFingerprint.instructionMatches[2].index
            for (i in ancStringIndex until minOf(ancStringIndex + 25, insns.size - 2)) {
                if (insns[i].opcode == Opcode.INVOKE_STATIC) {
                    val mref = (insns[i] as ReferenceInstruction).reference as? MethodReference
                    if (mref?.definingClass == "Lpi/h;" && mref.name == "W") {
                        for (j in (i + 1)..minOf(i + 5, insns.lastIndex)) {
                            if (insns[j].opcode == Opcode.IGET_BOOLEAN) {
                                val reg = (insns[j] as OneRegisterInstruction).registerA
                                editIndices += j to reg
                                break
                            }
                        }
                        break
                    }
                }
            }

            for ((index, reg) in editIndices.distinctBy { it.first }.sortedByDescending { it.first }) {
                replaceInstruction(index, "const/4 v$reg, 0x1")
            }
        }

        // 5. Force-send the selected ANC mode command when releasing the Noise Control slider.
        NoiseControlSeekBarStopFingerprint.method.apply {
            val definingClass = definingClass
            addInstructions(
                0,
                """
                    if-eqz p1, :skip
                    invoke-virtual { p1 }, Landroid/widget/SeekBar;->getProgress()I
                    move-result t0
                    const/4 t1, 0x1
                    invoke-virtual { p0, p1, t0, t1 }, $definingClass->onProgressChanged(Landroid/widget/SeekBar;IZ)V
                    :skip
                    nop
                """,
            )
        }
    }
}
