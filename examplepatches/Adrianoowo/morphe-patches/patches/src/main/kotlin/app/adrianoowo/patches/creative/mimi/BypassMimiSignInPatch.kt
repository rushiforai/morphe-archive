package app.adrianoowo.patches.creative.mimi

import app.adrianoowo.patches.creative.shared.Constants.COMPATIBILITY_CREATIVE
import app.adrianoowo.patches.creative.shared.DashboardModuleClickFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val bypassMimiSignInPatch = patch(
    name = "Bypass Sound Personalization sign-in",
    description = "Allows using Mimi Sound Personalization without signing in to a Creative account by using the built-in anonymous Mimi profile.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CREATIVE)

    execute {
        // 1. Open MimiFragment directly instead of MimiSignInFragment when tapping the Dashboard tile.
        DashboardModuleClickFingerprint.method.apply {
            val insns = instructions
            val matches = mutableListOf<Pair<Int, Int>>()
            for (i in 0 until insns.size - 2) {
                if (insns[i].opcode != Opcode.INVOKE_VIRTUAL) continue
                val mref = (insns[i] as ReferenceInstruction).reference as? MethodReference ?: continue
                if (mref.definingClass != "Lqg/a8;" || mref.name != "e" || mref.returnType != "Z") continue
                if (insns[i + 1].opcode != Opcode.MOVE_RESULT) continue
                if (insns[i + 2].opcode != Opcode.IF_EQZ) continue
                val reg = (insns[i + 1] as OneRegisterInstruction).registerA
                matches += (i + 2) to reg
            }
            check(matches.size == 1) {
                "Expected 1 Mimi sign-in navigation guard in DashboardModuleClickFingerprint, found ${matches.size}"
            }
            val (ifEqzIndex, reg) = matches.single()
            addInstruction(ifEqzIndex, "const/4 v$reg, 0x1")
        }

        // 2. Always activate the Mimi processing session in MimiFragment.onViewCreated.
        MimiFragmentOnViewCreatedFingerprint.method.apply {
            val moveResultIndex = MimiFragmentOnViewCreatedFingerprint.instructionMatches[1].index
            val reg = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
            addInstruction(moveResultIndex + 1, "const/4 v$reg, 0x1")
        }

        // 3. Bypass Creative account login checks in MimiProcessingManager setEnabled & setIntensity.
        for (fingerprint in listOf(MimiSetEnabledFingerprint, MimiSetIntensityFingerprint)) {
            fingerprint.method.apply {
                val moveResultIndex = fingerprint.instructionMatches[1].index
                val ifNezIndex = fingerprint.instructionMatches[2].index
                val reg = getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
                addInstruction(ifNezIndex, "const/4 v$reg, 0x1")
            }
        }

        // 4. Bypass Creative account login checks in Mimi preset applicator (setClearPreset & setPreset).
        MimiPresetApplicatorFingerprint.method.apply {
            val insns = instructions
            val matches = mutableListOf<Pair<Int, Int>>()
            for (i in 0 until insns.size - 2) {
                if (insns[i].opcode != Opcode.INVOKE_VIRTUAL) continue
                val mref = (insns[i] as ReferenceInstruction).reference as? MethodReference ?: continue
                if (mref.definingClass != "Lqg/a8;" || mref.name != "f" || mref.returnType != "Z") continue
                if (insns[i + 1].opcode != Opcode.MOVE_RESULT) continue
                if (insns[i + 2].opcode != Opcode.IF_NEZ) continue
                val reg = (insns[i + 1] as OneRegisterInstruction).registerA
                matches += (i + 2) to reg
            }
            check(matches.size == 2) {
                "Expected 2 Mimi preset login checks in MimiPresetApplicatorFingerprint, found ${matches.size}"
            }
            for ((ifNezIndex, reg) in matches.sortedByDescending { it.first }) {
                addInstruction(ifNezIndex, "const/4 v$reg, 0x1")
            }
        }
    }
}
