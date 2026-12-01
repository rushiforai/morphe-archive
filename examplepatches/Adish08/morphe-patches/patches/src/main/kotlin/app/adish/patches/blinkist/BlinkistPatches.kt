package app.adish.patches.blinkist

import app.adish.patches.shared.Constants.COMPATIBILITY_BLINKIST
import app.adish.patches.shared.createGmsCoreSupportPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val SPOOFED_SIGNATURE_SHA1 = "5172c9ba3471101dea6df32b7453956249e53030"

private object AccessTypeClinitFingerprint : Fingerprint(
    definingClass = "Lcom/blinkslabs/blinkist/android/model/user/access/AccessType;",
    name = "<clinit>",
    returnType = "V",
    strings = listOf("PREMIUM", "BASIC"),
)

private object UserAccessConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/blinkslabs/blinkist/android/model/user/access/UserAccess;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lcom/blinkslabs/blinkist/android/model/user/access/AccessType;",
        "Lcom/blinkslabs/blinkist/android/model/user/access/Marketplace;",
        "Lcom/blinkslabs/blinkist/android/model/user/access/Trial;",
        "Lcom/blinkslabs/blinkist/android/model/user/access/WillRenew;",
        "Ljava/time/ZonedDateTime;",
        "Ljava/time/ZonedDateTime;",
        "Z",
        "Lcom/blinkslabs/blinkist/android/model/user/access/PaymentState;",
        "Lcom/blinkslabs/blinkist/android/model/user/access/SubscriptionType;",
        "Ljava/lang/String;",
    ),
)

@Suppress("unused")
val unlockBlinkistPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Forces Blinkist UserAccess.accessType to AccessType.PREMIUM.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BLINKIST)

    execute {
        val clinitInstructions = AccessTypeClinitFingerprint.method.instructions
        val premiumStringIndex = clinitInstructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? StringReference)?.string == "PREMIUM"
        }
        if (premiumStringIndex < 0) {
            throw PatchException("Could not find PREMIUM string in AccessType.<clinit>")
        }

        val premiumField = clinitInstructions
            .drop(premiumStringIndex)
            .firstNotNullOfOrNull { instruction ->
                if (instruction.opcode == Opcode.SPUT_OBJECT) {
                    (instruction as ReferenceInstruction).reference as? FieldReference
                } else {
                    null
                }
            } ?: throw PatchException("Could not find PREMIUM sput-object field in AccessType.<clinit>")

        UserAccessConstructorFingerprint.method.addInstructions(
            0,
            "sget-object p1, ${premiumField.definingClass}->${premiumField.name}:${premiumField.type}",
        )
    }
}

@Suppress("unused")
val blinkistGmsCoreSupportPatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_BLINKIST,
    spoofedSignatureSha1 = SPOOFED_SIGNATURE_SHA1,
)
