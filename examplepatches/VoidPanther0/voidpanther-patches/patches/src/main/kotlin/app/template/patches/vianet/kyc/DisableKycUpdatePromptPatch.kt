package app.template.patches.vianet.kyc

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val disableKycUpdatePromptPatch = patch(
    name = "Disable Vianet KYC update prompt flag",
    description = "Makes the login user model report that no KYC update is required, suppressing the client KYC prompt. Server-side KYC enforcement is unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        LoginUserUpdateKycFingerprint.method.returnEarly(false)
    }
}
