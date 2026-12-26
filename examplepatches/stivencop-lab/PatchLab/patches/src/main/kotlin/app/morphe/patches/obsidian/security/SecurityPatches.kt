package app.morphe.patches.obsidian.security

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.ensureManifestPermission
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val biometricVaultLockPatch = patch(
    name = "Biometric vault lock",
    description = "Protects Obsidian access with Android BiometricPrompt / device credentials and configurable inactivity timeout (UI access lock; separate from file encryption).",
    default = true,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute {
        enableObsidianFeature("biometric_vault_lock")
        ensureManifestPermission("android.permission.USE_BIOMETRIC")
    }
}

@Suppress("unused")
val encryptedLocalVaultPatch = patch(
    name = "Encrypted local vault",
    description = "Adds non-destructive per-note AES-256-GCM envelope encryption (.md.plenc) with mandatory passphrase recovery to protect sensitive notes without risking vault corruption.",
    default = false,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("encrypted_local_vault") }
}
