package app.notknownn.patches.oktransport

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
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
        // canRequestAds = true. 1.53: consent_sdk.a1.a()Z (.locals 4); 1.51: b1.a()Z.
        // Same snippet for both versions.
        val canRequestAdsMethod = UmpCanRequestAdsV153Fingerprint.matchSingleOrNull("1.53 consent_sdk.a1.a")
            ?: UmpCanRequestAdsFingerprint.matchSingleOrNull("1.51 consent_sdk.b1.a")
            ?: throw PatchException(
                "Could not find the OK Transporte Madrid UMP canRequestAds method " +
                    "(1.53 consent_sdk.a1.a or 1.51 consent_sdk.b1.a)."
            )
        canRequestAdsMethod.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // Privacy options report NOT_REQUIRED; enum descriptor differs per build:
        // 1.53 LK2/c (b=NOT_REQUIRED) / 1.51 LD2/c (b=NOT_REQUIRED). .locals 3; v0 is valid.
        val privacyOptionsV153 = UmpPrivacyOptionsV153Fingerprint.matchSingleOrNull("1.53 consent_sdk.a1.b")
        if (privacyOptionsV153 != null) {
            privacyOptionsV153.addInstructions(
                0,
                """
                    sget-object v0, LK2/c;->b:LK2/c;
                    return-object v0
                """
            )
        } else {
            val privacyOptionsV151 = UmpPrivacyOptionsFingerprint.matchSingleOrNull("1.51 consent_sdk.b1.b")
                ?: throw PatchException(
                    "Could not find the OK Transporte Madrid UMP privacy-options method " +
                        "(1.53 consent_sdk.a1.b or 1.51 consent_sdk.b1.b)."
                )
            privacyOptionsV151.addInstructions(
                0,
                """
                    sget-object v0, LD2/c;->b:LD2/c;
                    return-object v0
                """
            )
        }

        // Intentionally NOT touching the DataTransport CCT method here: it belongs to
        // "Reduce telemetry", so consent and telemetry never edit the same method.
    }
}
