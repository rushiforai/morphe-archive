package app.morphe.patches.obsidian.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val privateVaultModePatch = patch(
    name = "Private vault mode",
    description = "Applies Android WindowManager FLAG_SECURE to block screenshots, screen recording, and Recents previews when enabled in PatchLab Privacy settings.",
    default = true,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("private_vault_mode") }
}
