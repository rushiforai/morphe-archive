package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Replaces the whole quick-reaction row with a custom emoji list chosen
 * in Locket Extra, by publishing `quick_reaction_params` with the custom
 * `default_reactions`. Defaults off until emojis are saved. Applies
 * after restart.
 *
 * Migrated from the iOS 2.77.0 chat-reactions updates to the
 * Android 2.2.3 config gate.
 */
@Suppress("unused")
val locketCustomQuickReactionsPatch = bytecodePatch(
    name = "Custom quick reactions",
    description = "Replaces the quick-reaction row with your own emojis, chosen in " +
        "Locket Extra. Applies after restart.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(
                1,
                "invoke-static {}, $SETTINGS->markCustomQuickReactionsPatchApplied()V"
            )
        }
    }
}
