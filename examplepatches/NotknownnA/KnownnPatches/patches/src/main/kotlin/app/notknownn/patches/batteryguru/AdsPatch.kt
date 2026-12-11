package app.notknownn.patches.batteryguru

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.batteryguru.Constants.COMPATIBILITY_BATTERY_GURU
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val adsPatch = patch(
    name = "Disable ads",
    description = "Disables banner and interstitial ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTERY_GURU)

    execute {
        val matches = AdsGateFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru ads gate (g(String, Boolean)).")
        if (matches.size != 1) {
            throw PatchException("Expected exactly one Battery Guru ads gate, found ${matches.size}.")
        }
        val gate = matches.single().method
        val instructions = gate.implementation?.instructions
            ?: throw PatchException("The Battery Guru ads gate has no body.")

        val writesStateFlow = instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null && reference.name == "m" && reference.parameterTypes.size == 2
        }
        val destroysAds = instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null && reference.name == "b" && reference.parameterTypes.isEmpty() &&
                reference.returnType.toString() == "V"
        }
        if (!writesStateFlow || !destroysAds) {
            throw PatchException(
                "The matched ads gate does not have the expected StateFlow write/destroy shape."
            )
        }

        // p2 is the boolean "enabled" parameter. Forcing 0 keeps the ads state FALSE;
        // a genuine true->false transition still destroys loaded ads.
        gate.addInstructions(0, "const/4 p2, 0x0")
    }
}
