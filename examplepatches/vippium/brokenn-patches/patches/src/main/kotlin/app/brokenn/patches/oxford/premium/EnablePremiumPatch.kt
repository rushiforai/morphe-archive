package app.brokenn.patches.oxford.premium

import app.brokenn.patches.oxford.shared.Constants.COMPATIBILITY_OXFORD
import app.brokenn.patches.shared.referenceText
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION = "Lapp/brokenn/extension/oxford"
private const val PREMIUM_INJECT = "$EXTENSION/PremiumInject;"

@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks the premium dictionary content and removes the subscription paywall.",
) {
    compatibleWith(COMPATIBILITY_OXFORD)

    extendWith("extensions/oxford.mpe")

    execute {

        val boot = BootPreferencesFingerprint.method
        val instructions = boot.implementation!!.instructions.toList()

        val keyIndex = instructions.indexOfFirst { instruction ->
            (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.let { (it.reference as? StringReference)?.string == "KEY_IN_APP_PURCHASED" } == true
        }
        check(keyIndex >= 0) { "Enable Premium: purchase flag read not found" }

        val getBooleanIndex = (keyIndex until instructions.size).first { index ->
            instructions[index].opcode == Opcode.INVOKE_INTERFACE &&
                instructions[index].referenceText()?.contains("->getBoolean(") == true
        }
        val resultIndex = getBooleanIndex + 1
        check(instructions[resultIndex].opcode == Opcode.MOVE_RESULT) {
            "Enable Premium: purchase flag result not stored"
        }
        val purchasedRegister = boot.getInstruction<OneRegisterInstruction>(resultIndex).registerA
        check(purchasedRegister <= 15) {
            "Enable Premium: purchase flag register v$purchasedRegister needs a wide const/4"
        }

        boot.addInstructions(resultIndex + 1, "const/4 v$purchasedRegister, 0x1")

        runCatching {
            val callback = EntitlementsCallbackFingerprint.method
            val callbackInstructions = callback.implementation!!.instructions.toList()

            val convertIndex = callbackInstructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.referenceText()?.endsWith("(Ljava/util/Map;)Ljava/util/LinkedHashMap;") == true
            }
            check(convertIndex >= 0) { "Enable Premium: entitlement converter not found" }

            val mapResultIndex = convertIndex + 1
            check(callbackInstructions[mapResultIndex].opcode == Opcode.MOVE_RESULT_OBJECT) {
                "Enable Premium: converter result not stored"
            }
            val mapRegister = callback.getInstruction<OneRegisterInstruction>(mapResultIndex).registerA

            callback.addInstructions(
                mapResultIndex + 1,
                "invoke-static {v$mapRegister}, $PREMIUM_INJECT->forcePremium(Ljava/util/Map;)V",
            )
        }
    }
}
