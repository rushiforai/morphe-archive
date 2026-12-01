package app.one4wall.patches.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.one4wall.patches.shared.Constants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Forces One4Wall's AccessState to always initialize with `AccessStatus.ConfirmedPro`
 * and makes RevenueCat report every entitlement as active.
 */
@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Forces AccessState status to ConfirmedPro and marks RevenueCat entitlements as active.",
    default = true,
) {
    compatibleWith(Constants.ONE4WALL)

    execute {
        val clinitInstructions = AccessStatusClinitFingerprint.method.instructions
        val confirmedProStringIndex = clinitInstructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? StringReference)?.string == "ConfirmedPro"
        }
        if (confirmedProStringIndex < 0) {
            throw PatchException("Could not find ConfirmedPro string in AccessStatus.<clinit>")
        }

        val confirmedProField = clinitInstructions
            .drop(confirmedProStringIndex)
            .firstNotNullOfOrNull { instruction ->
                if (instruction.opcode == Opcode.SPUT_OBJECT) {
                    (instruction as ReferenceInstruction).reference as? FieldReference
                } else {
                    null
                }
            } ?: throw PatchException("Could not find ConfirmedPro sput-object field in AccessStatus.<clinit>")

        // Overwrite the `status` parameter (p1) of AccessState.<init> with AccessStatus.ConfirmedPro.
        AccessStateConstructorFingerprint.method.addInstructions(
            0,
            "sget-object p1, ${confirmedProField.definingClass}->${confirmedProField.name}:${confirmedProField.type}",
        )

        // Also force RevenueCat's EntitlementInfo#isActive() and EntitlementInfos#getActive() when present.
        runCatching { EntitlementInfoIsActiveFingerprint.method }
            .getOrNull()
            ?.returnEarly(true)

        runCatching { EntitlementInfosGetActiveFingerprint.method }
            .getOrNull()
            ?.addInstructions(
                0,
                """
                    invoke-virtual {p0}, Lcom/revenuecat/purchases/EntitlementInfos;->getAll()Ljava/util/Map;
                    move-result-object v0
                    return-object v0
                """,
            )
    }
}
