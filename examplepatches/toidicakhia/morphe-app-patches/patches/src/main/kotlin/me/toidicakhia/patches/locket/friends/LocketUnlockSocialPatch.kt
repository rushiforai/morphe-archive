package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Unlocks Groups chat/creation, Rollcall and Birthday frames in 2.2.0.
 *
 * The native gates read `groups_feature_mode` ("enabled" allows creation),
 * `android_rollcall_enabled` and the `birthday_feature_config` JSON
 * (`profile_menu` / `show_frame`) from the feature-configuration snapshot.
 * [locketConfigConstantsPatch] publishes those keys through
 * `LocketRuntime.addUnlockSocialConfigConstants` while this patch is
 * applied and Locket Extra is not paused.
 */
@Suppress("unused")
val locketUnlockSocialPatch = bytecodePatch(
    name = "Unlock Groups, Rollcall & Birthday",
    description = "Enables Groups chat and creation, Rollcall and Birthday frames " +
        "that are otherwise gated off.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markUnlockSocialPatchApplied()V")
        }
    }
}
