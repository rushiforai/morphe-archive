package app.notknownn.patches.youcut

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.notknownn.patches.youcut.Constants.COMPATIBILITY_YOUCUT

@Suppress("unused")
val youcutConsentPatch = patch(
    name = "Disable ad consent prompt",
    description = "Skips the Google UMP consent wall: reports consent as already obtained and " +
        "makes the form unavailable.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUCUT)

    execute {
        // com.google.android.gms.internal.consent_sdk.zzj.getConsentStatus()I - always report
        // ConsentStatus.OBTAINED (3), so the UMP wall is never treated as REQUIRED. The method's
        // original `.locals` is at least 1, so v0 is a valid register.
        ConsentStatusFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x3
                return v0
            """
        )

        // com.google.android.gms.internal.consent_sdk.zzj.isConsentFormAvailable()Z - always
        // report the form as unavailable, so the consent form HTML is never fetched.
        ConsentFormAvailableFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}
