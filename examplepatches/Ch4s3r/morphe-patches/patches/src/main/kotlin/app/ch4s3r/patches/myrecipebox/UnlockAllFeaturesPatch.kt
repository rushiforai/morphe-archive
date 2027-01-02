package app.ch4s3r.patches.myrecipebox

import app.ch4s3r.patches.shared.Constants.COMPATIBILITY_MY_RECIPE_BOX
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private val premiumStateSetterFingerprint = fingerprint {
    strings(PREMIUM_SETTER_MARKER)
}

private val applicationClinitFingerprint = Fingerprint(
    definingClass = MY_RECIPE_BOX_APPLICATION,
    name = "<clinit>",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val unlockAllFeaturesPatch = bytecodePatch(
    name = "Unlock all features",
    description = "Unlocks every premium feature (unlimited recipes and imports, premium export and the " +
        "ad-free app) by pinning the app's premium state to purchased: the state setter always reports " +
        "premium and the state starts out premium, so every feature gate reads an active licence. " +
        "Client-side only, for testing on your own device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MY_RECIPE_BOX)

    execute {
        val setterMethod = premiumStateSetterFingerprint.match().method
        if (setterMethod.definingClass != PREMIUM_STATE_HOLDER || !isPremiumStateSetter(setterMethod.parameterTypes)) {
            throw PatchException(
                "Premium state setter anchored on \"$PREMIUM_SETTER_MARKER\" is not a static " +
                    "void (String, boolean) method on $PREMIUM_STATE_HOLDER",
            )
        }
        setterMethod.addInstruction(0, FORCE_PREMIUM_PARAMETER_INSTRUCTION)

        val clinitMethod = applicationClinitFingerprint.method
        val instructions = clinitMethod.implementation!!.instructions.map { instruction ->
            ScannedInstruction(
                opcode = instruction.opcode,
                registerA = (instruction as? OneRegisterInstruction)?.registerA ?: -1,
                reference = (instruction as? ReferenceInstruction)?.reference?.toString(),
            )
        }
        val initialStateIndex = findPremiumInitialStateConstIndex(instructions)
            ?: throw PatchException(
                "Premium StateFlow initial value not found in $MY_RECIPE_BOX_APPLICATION-><clinit>",
            )
        val initialRegister = instructions[initialStateIndex].registerA
        clinitMethod.replaceInstructions(
            initialStateIndex,
            FORCE_PREMIUM_INITIAL_VALUE_TEMPLATE.format(initialRegister),
        )
    }
}