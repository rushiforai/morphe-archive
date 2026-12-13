package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Skips client-side reCAPTCHA gates for the supported account and social flows.
 * Native 2.2.3 uses the `android_recaptcha_disabled_actions` JSON action list
 * rather than the old Hermes per-flow flags. Server-side verification may still
 * apply. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches.
 */
@Suppress("unused")
val locketBypassRecaptchaGatesPatch = bytecodePatch(
    name = "Bypass reCAPTCHA gates",
    description = "Skips client-side reCAPTCHA for signup, friend requests, group membership, " +
        "username actions and account export. Server-side verification may still apply. " +
        "Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markBypassRecaptchaPatchApplied()V")
        }
    }
}
