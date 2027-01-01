package app.template.patches.callreel

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CALLREEL
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val onboardingStatusFingerprint = Fingerprint(
    returnType = "Lcom/kitsumed/shizucallrecorder/onboarding/OnboardingStatus${'$'}Status;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/kitsumed/shizucallrecorder/data/AppPreferences;"
    ),
    strings = listOf("disclaimer_accepted")
)

@Suppress("unused")
val callReelDisclaimerBypassPatch = patch(
    name = "Bypass CallReel Disclaimer",
    description = "Skips the CallReel disclaimer and countdown screen while keeping the permissions onboarding step.",
    default = true
) {
    compatibleWith(COMPATIBILITY_CALLREEL)

    execute {
        val method = onboardingStatusFingerprint.method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("OnboardingStatus.getStatus has no implementation.")

        val disclaimerKeyIndex = instructions.indexOfFirst { insn ->
            (insn as? ReferenceInstruction)?.reference
                ?.let { it as? StringReference }
                ?.string == "disclaimer_accepted"
        }
        if (disclaimerKeyIndex < 0) {
            throw PatchException("Could not find \"disclaimer_accepted\" string in OnboardingStatus.getStatus.")
        }

        val getBooleanIndex = (disclaimerKeyIndex + 1 until instructions.size).firstOrNull { index ->
            val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/content/SharedPreferences;" && ref.name == "getBoolean"
        } ?: throw PatchException("Could not find SharedPreferences.getBoolean after \"disclaimer_accepted\".")

        val moveResultIndex = getBooleanIndex + 1
        val moveResult = instructions.getOrNull(moveResultIndex)
        if (moveResult == null || moveResult.opcode != Opcode.MOVE_RESULT || moveResult !is OneRegisterInstruction) {
            throw PatchException("Could not find move-result after disclaimer SharedPreferences.getBoolean.")
        }

        val register = moveResult.registerA
        val overrideInsn = if (register <= 15) {
            "const/4 v$register, 0x1"
        } else {
            "const/16 v$register, 0x1"
        }
        method.addInstructions(moveResultIndex + 1, overrideInsn)
    }
}
