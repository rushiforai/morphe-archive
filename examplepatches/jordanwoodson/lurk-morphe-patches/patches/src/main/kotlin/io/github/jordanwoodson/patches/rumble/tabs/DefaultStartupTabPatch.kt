package io.github.jordanwoodson.patches.rumble.tabs

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SETTINGS_CLASS
import io.github.jordanwoodson.patches.shared.settings.requireLocals

private const val KEY = "startup_tab"

@Suppress("unused")
val defaultStartupTabPatch = bytecodePatch(
    name = "Startup tab",
    description = "Opens Rumble on Home or My Feed.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        // Rumble remembers Home (0) or My Feed (3) and opens on it. The bottom bar keeps its tab positions when
        // Hide Shorts or Hide Create tab hides a tab, so the indexes stay valid.
        StartupTabFingerprint.single("startup tab preference").method.apply {
            Locators.record("rumble.startup_tab.getter", this)
            // Home is 0 here, so "Rumble's choice" can't be the 0 a paused or missing choice reads as: this
            // read falls back to -1, and Pause Lurk leaves the tab Rumble remembered.
            requireLocals(2)
            addInstructionsWithLabels(
                0,
                """
                    const-string v0, "$KEY"
                    const/4 v1, -0x1
                    invoke-static/range { v0 .. v1 }, $SETTINGS_CLASS->getInt(Ljava/lang/String;I)I
                    move-result v0
                    if-ltz v0, :original
                    return v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        rumbleSettings.add(
            ChoiceSetting(
                KEY,
                "Startup tab",
                "The tab Rumble opens on.",
                Section.INTERFACE,
                default = "-1",
                choices = listOf("Rumble's choice (the last one)" to "-1", "Home" to "0", "My Feed" to "3"),
                restart = true,
            ),
        )
    }
}
