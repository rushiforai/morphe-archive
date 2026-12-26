package app.notknownn.patches.afv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.afv.Constants.AFV_VERSION_HINT
import app.notknownn.patches.afv.Constants.COMPATIBILITY_AFV
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// yl/x is the subscription state enum; a = Unknown, b = Subscribed, c = NotSubscribed,
// d = Pending. The descriptor and the field names are version-locked to AFV 5.2.1 and checked
// against the class resolved by the "NotSubscribed" literal.
private const val SUBSCRIPTION_STATUS_ENUM = "Lyl/x;"
private const val UNKNOWN_FIELD = "a"
private const val SUBSCRIBED_FIELD = "b"

@Suppress("unused")
val afvProPatch = patch(
    name = "Enable Pro",
    description = "Unlocks the Pro subscription features locally.",
    default = true
) {
    compatibleWith(COMPATIBILITY_AFV)

    execute {
        val statusEnum = SubscriptionStatusEnumFingerprint.originalClassDefOrNull
            ?: throw PatchException(
                "Could not find the AFV subscription state enum (the \"NotSubscribed\" class). " +
                    AFV_VERSION_HINT
            )
        if (statusEnum.type != SUBSCRIPTION_STATUS_ENUM) {
            throw PatchException(
                "The AFV subscription state enum is ${statusEnum.type}, expected " +
                    "$SUBSCRIPTION_STATUS_ENUM. $AFV_VERSION_HINT"
            )
        }
        for (fieldName in listOf(UNKNOWN_FIELD, SUBSCRIBED_FIELD)) {
            if (statusEnum.staticFields.none { field ->
                    field.name == fieldName && field.type == SUBSCRIPTION_STATUS_ENUM
                }
            ) {
                throw PatchException(
                    "The AFV subscription state enum has no $fieldName constant. $AFV_VERSION_HINT"
                )
            }
        }

        // wl/j.<init>(Context)V: seed the local subscription state flow with Subscribed instead
        // of Unknown. The constructor reads the enum once at this point.
        val constructor = BillingManagerCtorFingerprint.methodOrNull
            ?: throw PatchException("Could not find the AFV billing manager constructor. $AFV_VERSION_HINT")
        val constructorImplementation = constructor.implementation
            ?: throw PatchException("The AFV billing manager constructor has no body. $AFV_VERSION_HINT")
        val statusReadIndices = constructorImplementation.instructions.indices.filter { index ->
            val reference = (constructorImplementation.instructions[index] as? ReferenceInstruction)
                ?.reference as? FieldReference
            reference != null &&
                reference.definingClass == SUBSCRIPTION_STATUS_ENUM &&
                reference.name == UNKNOWN_FIELD &&
                reference.type == SUBSCRIPTION_STATUS_ENUM
        }
        if (statusReadIndices.size != 1) {
            throw PatchException(
                "Expected exactly one $SUBSCRIPTION_STATUS_ENUM->$UNKNOWN_FIELD read in the AFV " +
                    "billing manager constructor, found ${statusReadIndices.size}. $AFV_VERSION_HINT"
            )
        }
        val statusReadIndex = statusReadIndices.single()
        val statusRegister =
            (constructorImplementation.instructions[statusReadIndex] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException(
                    "Could not read the register of the AFV billing manager state seed. $AFV_VERSION_HINT"
                )
        constructor.replaceInstruction(
            statusReadIndex,
            "sget-object v$statusRegister, " +
                "${SUBSCRIPTION_STATUS_ENUM}->${SUBSCRIBED_FIELD}:${SUBSCRIPTION_STATUS_ENUM}"
        )

        // wl/j.e()Lyl/x;: always report the local subscription state as Subscribed.
        val stateAccessor = SubscriptionStateAccessorFingerprint.methodOrNull
            ?: throw PatchException("Could not find the AFV subscription state reader (wl/j.e). $AFV_VERSION_HINT")
        stateAccessor.addInstructions(
            0,
            """
                sget-object v0, ${SUBSCRIPTION_STATUS_ENUM}->${SUBSCRIBED_FIELD}:${SUBSCRIPTION_STATUS_ENUM}
                return-object v0
            """
        )

        // wl/j.l(Lyl/x;)Lwl/l;: ignore the requested state and seed the holder with Subscribed.
        val stateHolder = SubscriptionStateHolderFingerprint.methodOrNull
            ?: throw PatchException(
                "Could not find the AFV subscription state holder factory (wl/j.l). $AFV_VERSION_HINT"
            )
        stateHolder.addInstructions(
            0,
            "sget-object p1, ${SUBSCRIPTION_STATUS_ENUM}->${SUBSCRIBED_FIELD}:${SUBSCRIPTION_STATUS_ENUM}"
        )
    }
}
