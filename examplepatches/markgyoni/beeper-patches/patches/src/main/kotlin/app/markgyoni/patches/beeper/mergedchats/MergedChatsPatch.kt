package app.markgyoni.patches.beeper.mergedchats

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.FeatureFlagsFingerprint
import app.markgyoni.patches.shared.featureFlagCellWrite
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/markgyoni/extension/beeper/MergedChatsPatch;"

/** Must be the same as SETTING_KEY in MergedChatsPatch.java. */
private const val SETTING_KEY = "merged_chats"

@Suppress("unused")
val mergedChatsPatch = bytecodePatch(
    name = "Merged chats",
    description = "Keep all merged chats merged, without the free plan limit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.PLAN_FEATURES,
            key = SETTING_KEY,
            title = "Merged chats",
            summary = "Keep all merged chats merged, without the limit of the free plan",
        )

        // Find both writes before inserting anything, so the indices stay correct.
        val (limitIndex, limitRegister) = featureFlagCellWrite("J0")
        val (keepIndex, keepRegister) = featureFlagCellWrite("O0")

        val method = FeatureFlagsFingerprint.method
        // The "max-merge-chats" limit: a limit above the number of merged chats keeps all of them.
        // Insert at the later cell first, so the index of the earlier one stays correct.
        method.addInstructions(
            limitIndex,
            """
                invoke-static { v$limitRegister }, $EXTENSION_CLASS->limit(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$limitRegister
            """,
        )
        // The "merge-chats-keep-over-limit" flag: with the setting on, the app keeps all merged chats.
        method.addInstructions(
            keepIndex,
            """
                invoke-static { v$keepRegister }, $EXTENSION_CLASS->keepOverLimit(Z)Z
                move-result v$keepRegister
            """,
        )
    }
}