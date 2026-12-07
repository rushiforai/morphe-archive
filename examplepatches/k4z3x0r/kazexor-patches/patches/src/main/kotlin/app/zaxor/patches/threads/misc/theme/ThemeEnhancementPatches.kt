/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.misc.theme

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.settingsPatch

@Suppress("unused")
val darkThemePalettesPatch = bytecodePatch(
    name = "Dark theme palettes",
    description = "Extends Pure black dark mode with 6 curated dark surface palettes: AMOLED Pure Black, Catppuccin Mocha, " +
        "Nord Polar Night, Tokyo Night, Midnight Ocean, and Dracula. Choose your palette in Threads X0R settings > Appearance.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(pureBlackPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("darkThemePalettes")
        enableStatus("darkThemePalettes")
    }
}

@Suppress("unused")
val customAccentColorPatch = bytecodePatch(
    name = "Custom accent color",
    description = "Lets you choose from 8 curated accent colors or Android 12+ Material You dynamic color for the Floating " +
        "tab bar active highlight and Threads X0R accents. Starts off in Threads X0R settings > Appearance.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("customAccentColor")
        enableStatus("customAccentColor")
    }
}
