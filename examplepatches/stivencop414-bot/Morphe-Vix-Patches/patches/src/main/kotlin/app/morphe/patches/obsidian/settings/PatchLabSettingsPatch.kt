package app.morphe.patches.obsidian.settings

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val obsidianPatchLabSettingsPatch = patch(
    name = "PatchLab settings",
    description = "Adds the central PatchLab Settings menu in Obsidian with 15 categories (General, Appearance, Android, Vaults, Backups, Sync, AI, Agents, MCP, Security, Privacy, Performance, Plugins, Diagnostics, Experimental).",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch)

    execute {
        enableObsidianFeature("patchlab_settings")
    }
}
