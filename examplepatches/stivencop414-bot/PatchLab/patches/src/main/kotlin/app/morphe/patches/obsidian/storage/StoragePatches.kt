package app.morphe.patches.obsidian.storage

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val customVaultLocationPatch = patch(
    name = "Custom vault location",
    description = "Enables authorized Android Storage Access Framework (SAF) tree selection with persistable URI permissions for SD cards and custom folders.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("custom_vault_location") }
}

@Suppress("unused")
val smartAttachmentManagerPatch = patch(
    name = "Smart attachment manager",
    description = "Detects duplicate attachments by SHA-256 hash and identifies unreferenced orphan attachments across the vault.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("smart_attachment_manager") }
}
