package app.template.patches.khalti.clevertap

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_KHALTI

@Suppress("unused")
val disableCleverTapLifecycleTrackingPatch = patch(
    name = "Disable CleverTap lifecycle tracking",
    description = "Stops CleverTap from registering activity lifecycle callbacks; " +
        "CleverTap in-app notifications may stop working.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_KHALTI)

    execute {
        CleverTapLifecycleRegistrationFingerprint.let { fingerprint ->
            // Only the registration is dropped. Returning early would also skip
            // the super.onCreate() call at the end of the method.
            val index = fingerprint.instructionMatches.first().index
            fingerprint.method.implementation!!.removeInstruction(index)
        }
    }
}
