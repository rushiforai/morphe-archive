package me.toidicakhia.patches.locket.fixes

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Keeps the email sign-in and sign-up options visible even when Remote
 * Config selects a phone-only login screen. The native auth parser falls
 * back to its bundled email-first config when the `android_auth_config`
 * value is absent, so the patch drops that key from the feature
 * configuration snapshot. Applies after restart.
 */
@Suppress("unused")
val locketEmailLoginPatch = bytecodePatch(
    name = "Show email login",
    description = "Keeps the email sign-in and sign-up options visible even when Locket's " +
        "Remote Config selects a phone-only login screen. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FIXES)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markEmailLoginPatchApplied()V")
        }
    }
}
