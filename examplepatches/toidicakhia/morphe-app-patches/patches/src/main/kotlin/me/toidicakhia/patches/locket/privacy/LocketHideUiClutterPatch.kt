package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Hides Gold upsell surfaces and History friend-suggestion cards in 2.2.0
 * by publishing an empty `android_upsell_features` set and
 * `android_history_friend_card_enabled=false` into the native
 * feature-configuration snapshot (see `LocketRuntime`).
 */
@Suppress("unused")
val locketHideUiClutterPatch = bytecodePatch(
    name = "Hide UI clutter & prompts",
    description = "Hides Gold upsell prompts and History friend-suggestion cards.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.APPEARANCE)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markHideClutterPatchApplied()V")
        }
    }
}
