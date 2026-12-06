package app.morphe.patches.obsidian.vault

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val localVersionHistoryPatch = patch(
    name = "Local version history",
    description = "Captures automatic local note snapshots on edit with line-by-line diffing, configurable retention, and one-click restoration.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("local_version_history") }
}

@Suppress("unused")
val vaultHealthMonitorPatch = patch(
    name = "Vault health monitor",
    description = "Audits vaults for broken wikilinks, orphan notes, duplicate titles, and missing attachments.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("vault_health_monitor") }
}
