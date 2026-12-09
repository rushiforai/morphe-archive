package app.notknownn.patches.oktransport

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.notknownn.patches.oktransport.Constants.COMPATIBILITY_OKTRANSPORT

@Suppress("unused")
val oktConsentPatch = patch(
    name = "Disable ad consent",
    description = "Skips the ad consent prompt.",
    default = true
) {
    compatibleWith(COMPATIBILITY_OKTRANSPORT)

    execute {
        // com.google.android.gms.internal.consent_sdk.b1.a()Z - canRequestAds = true.
        // Lo4/l.a() then calls Lo4/j.a(null) (no form) and Lo4/t case 3 proceeds straight to
        // Lo4/p. .locals 4; v0 is valid.
        UmpCanRequestAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // com.google.android.gms.internal.consent_sdk.b1.b()LD2/c; - privacy options report
        // NOT_REQUIRED, so the privacy-options surface is coherent instead of UNKNOWN.
        // .locals 3; v0 is valid.
        UmpPrivacyOptionsFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, LD2/c;->b:LD2/c;
                return-object v0
            """
        )

        // Intentionally NOT touching LH0/e.c here: the DataTransport CCT stub belongs to
        // "Reduce telemetry", so this patch and the telemetry patch never edit the same method.
    }
}
