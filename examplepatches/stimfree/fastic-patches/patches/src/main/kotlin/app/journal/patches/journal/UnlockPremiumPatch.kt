package app.journal.patches.journal

import app.journal.patches.shared.Constants.COMPATIBILITY_JOURNAL
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val BOOLEAN_FALSE = "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
private const val BOOLEAN_TRUE = "Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"
private const val BOOLEAN_VALUE_OF = "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;"

internal object PremiumStateConstructorFingerprint : Fingerprint(
    definingClass = "Ldf5;",
    name = "<init>",
    returnType = "V",
    parameters = emptyList()
)

internal object PremiumStateUpdaterFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(string("premium"))
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Reports the RevenueCat premium entitlement as active.",
    default = true
) {
    compatibleWith(COMPATIBILITY_JOURNAL)

    execute {
        val constructor = PremiumStateConstructorFingerprint.method
        val instructions = constructor.implementation!!.instructions
        val falseIndex = instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.SGET_OBJECT &&
                (instruction as ReferenceInstruction).reference.toString() == BOOLEAN_FALSE
        }
        check(falseIndex >= 0) { "Boolean.FALSE initial premium state not found" }
        constructor.replaceInstruction(
            falseIndex,
            "sget-object v1, $BOOLEAN_TRUE"
        )

        val updater = PremiumStateUpdaterFingerprint.method
        val updaterInstructions = updater.implementation!!.instructions
        val valueOfIndex = updaterInstructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                (instruction as ReferenceInstruction).reference.toString() == BOOLEAN_VALUE_OF
        }
        check(valueOfIndex >= 0) { "Premium boolean computation not found" }
        updater.addInstructions(
            valueOfIndex,
            "const/4 v5, 0x1"
        )
    }
}
