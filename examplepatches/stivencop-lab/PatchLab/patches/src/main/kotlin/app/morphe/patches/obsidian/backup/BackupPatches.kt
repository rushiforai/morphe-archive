package app.morphe.patches.obsidian.backup

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val advancedBackupManagerPatch = patch(
    name = "Advanced backup manager",
    description = "Provides manual and incremental ZIP vault backups with SHA-256 manifest verification, selective restoration, and retention management.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("advanced_backup_manager") }
}

@Suppress("unused")
val encryptedCloudBackupPatch = patch(
    name = "Encrypted cloud backup",
    description = "Encrypts vault backup archives using standard JCA AES-256-GCM with PBKDF2-HMAC-SHA256 (310,000 iterations) before export or upload.",
    default = true,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, advancedBackupManagerPatch)
    execute { enableObsidianFeature("encrypted_cloud_backup") }
}
