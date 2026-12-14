package app.adrianoowo.patches.creative.earbuds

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
val allowSingleEarbudControlsPatch = patch(
    name = "Allow single-earbud controls",
    description = "Removes Both Earbuds Required restrictions on Equalizer, Super X-Fi, and Mimi so controls work with one earbud or out-of-sync TWS state.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CREATIVE)

    execute {
        // 1. Bypass Equalizer & Mimi both-earbuds click guards in DashboardModuleClickFingerprint (aa/j.invoke).
        // Skip the Noise Control block right after "ambientControlNotAvailable" so this patch stays independent.
        DashboardModuleClickFingerprint.method.apply {
            val insns = instructions
            val ancStringIndex = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as ReferenceInstruction).reference as? StringReference)?.string == "ambientControlNotAvailable"
            }

            val editIndices = mutableListOf<Pair<Int, Int>>()
            for (i in 0 until insns.size - 5) {
                if (ancStringIndex != -1 && i in ancStringIndex..(ancStringIndex + 10)) continue
                if (insns[i].opcode != Opcode.INVOKE_STATIC) continue
                val mref = (insns[i] as ReferenceInstruction).reference as? MethodReference ?: continue
                if (mref.definingClass != "Lpi/h;" || mref.name != "W") continue
                if (insns[i + 1].opcode != Opcode.MOVE_RESULT) continue
                if (insns[i + 2].opcode != Opcode.IF_EQZ) continue
                if (insns[i + 3].opcode != Opcode.IGET_BOOLEAN) continue
                if (insns[i + 4].opcode != Opcode.IF_NEZ) continue
                val fref = (insns[i + 3] as ReferenceInstruction).reference as? FieldReference ?: continue
                if (fref.type != "Z") continue
                val reg = (insns[i + 3] as OneRegisterInstruction).registerA
                editIndices += (i + 3) to reg
            }

            for ((index, reg) in editIndices.sortedByDescending { it.first }) {
                replaceInstruction(index, "const/4 v$reg, 0x1")
            }
        }

        // 2. Bypass Dashboard SXFI toggle both-earbuds dialog (f9/a0.b).
        DashboardSxfiClickFingerprint.method.apply {
            val moveResultIndex = DashboardSxfiClickFingerprint.instructionMatches[1].index
            val ifEqzIndex = DashboardSxfiClickFingerprint.instructionMatches[2].index
            val reg = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
            addInstruction(ifEqzIndex, "const/4 v$reg, 0x0")
        }

        // 3. Always allow SXFIDetailsFragment single-earbud mode.
        SxfiDetailsBothEarbudsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // 4. Keep Equalizer switch enabled in AirohaEqFragment.onCreateOptionsMenu.
        AirohaEqMenuFingerprint.method.apply {
            val ifEqzIndex = AirohaEqMenuFingerprint.instructionMatches[3].index
            val reg = getInstruction<OneRegisterInstruction>(ifEqzIndex).registerA
            addInstruction(ifEqzIndex, "const/4 v$reg, 0x0")
        }

        // 5. Keep Equalizer switch enabled in AirohaEqFragment live observers (fa/c.invoke).
        AirohaEqObserverFingerprint.method.apply {
            val insns = instructions
            val editIndices = mutableListOf<Pair<Int, Int>>()

            // Case 4: four Luh/f0;->i:Z / Luh/f0;->j:Z checks before setEnabled and u(Z).
            val f0Matches = AirohaEqObserverFingerprint.instructionMatches
            for (k in 0..1) {
                val idx = f0Matches[k].index
                val reg = getInstruction<OneRegisterInstruction>(idx).registerA
                editIndices += idx to reg
            }
            // Also find the second pair of Luh/f0; boolean checks right after setEnabled.
            val setEnabledIndex = f0Matches[2].index
            for (i in (setEnabledIndex + 1)..minOf(setEnabledIndex + 15, insns.lastIndex)) {
                if (insns[i].opcode == Opcode.IGET_BOOLEAN) {
                    val fref = (insns[i] as ReferenceInstruction).reference as? FieldReference
                    if (fref?.definingClass == "Luh/f0;") {
                        val reg = (insns[i] as OneRegisterInstruction).registerA
                        editIndices += i to reg
                    }
                }
            }

            // Case 3: Lnh/a;->f:Z check before "[dbg_EQ] IS_TWS_CONNECTED != true".
            val dbgEqIndex = f0Matches[3].index
            for (i in maxOf(0, dbgEqIndex - 8) until dbgEqIndex) {
                if (insns[i].opcode == Opcode.IGET_BOOLEAN) {
                    val fref = (insns[i] as ReferenceInstruction).reference as? FieldReference
                    if (fref?.definingClass == "Lnh/a;") {
                        val reg = (insns[i] as OneRegisterInstruction).registerA
                        editIndices += i to reg
                    }
                }
            }

            for ((index, reg) in editIndices.distinctBy { it.first }.sortedByDescending { it.first }) {
                replaceInstruction(index, "const/4 v$reg, 0x1")
            }
        }

        // 6. Keep EQ Presets enabled in AirohaEqPresetsFragment (fa/g.invoke & AirohaEqPresetsFragment.p).
        AirohaEqPresetsObserverFingerprint.method.apply {
            val secondIget = AirohaEqPresetsObserverFingerprint.instructionMatches[3].index
            val firstIget = AirohaEqPresetsObserverFingerprint.instructionMatches[0].index
            for (idx in listOf(secondIget, firstIget)) {
                val reg = getInstruction<OneRegisterInstruction>(idx).registerA
                replaceInstruction(idx, "const/4 v$reg, 0x1")
            }
        }

        AirohaEqPresetsDeviceCapFingerprint.method.apply {
            val ifEqzIndex = AirohaEqPresetsDeviceCapFingerprint.instructionMatches[2].index
            val reg = getInstruction<OneRegisterInstruction>(ifEqzIndex).registerA
            addInstruction(ifEqzIndex, "const/4 v$reg, 0x0")
        }

        // 7. Keep Equalizer & Mimi cards visually enabled on Dashboard (DashboardFragment.O).
        DashboardDeviceCapObserverFingerprint.method.apply {
            val constZeroIndex = DashboardDeviceCapObserverFingerprint.instructionMatches[8].index
            val reg = getInstruction<OneRegisterInstruction>(constZeroIndex).registerA
            replaceInstruction(constZeroIndex, "const/4 v$reg, 0x1")
        }
    }
}
