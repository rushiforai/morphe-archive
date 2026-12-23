/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.navigation

import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction

private const val EXTENSION = "Lapp/morphe/extension/pinedrama/navigation/FeedButtons;"

@Suppress("unused")
val showFeedButtonsPatch = bytecodePatch(
    name = "Show feed buttons",
    description = "Shows PineDrama's own previous, pause and next buttons on the feed, which it " +
        "normally keeps for people who use a screen reader. Starts off. Turn it on in HushPine " +
        "settings > Feed tabs.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        FeedButtonsGateFingerprint.method.guardAtEntry(
            "Show feed buttons",
            "invoke-static {}, $EXTENSION->showWithoutScreenReader()Z",
            "const/4 v0, 0x1\nreturn v0",
        )

        // Each button takes focus on a first tap when no screen reader runs, and only a second
        // tap presses it. The row's own update hands each button over first, while it shows.
        FeedButtonStateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION->buttonShown(Landroid/view/View;)V",
        )

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableFeedButtons()V",
        )
    }
}
