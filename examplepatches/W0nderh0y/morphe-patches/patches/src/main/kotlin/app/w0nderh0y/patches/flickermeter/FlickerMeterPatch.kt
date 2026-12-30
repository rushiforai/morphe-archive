package app.w0nderh0y.patches.flickermeter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.w0nderh0y.patches.shared.Constants.COMPATIBILITY_FLICKER_METER

private const val EXTENSION_CLASS = "Lapp/w0nderh0y/extension/FlickerMeterExtension;"

@Suppress("unused")
val flickerMeterFullAccessPatch = patch(
    name = "Unlock Full Access",
    description = "Skips the paid-plan entitlement check for measurement access.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FLICKER_METER)

    extendWith("extensions/extension.mpe")

    execute {
        val method = CustomerInfoSerializationFingerprint.method
        method.addInstructions(
            method.implementation!!.instructions.lastIndex,
            """
                invoke-static {v0}, $EXTENSION_CLASS->patchCustomerInfo(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
            """
        )
    }
}
