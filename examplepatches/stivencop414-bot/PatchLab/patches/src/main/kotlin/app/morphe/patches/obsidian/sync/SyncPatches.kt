package app.morphe.patches.obsidian.sync

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val customSyncProviderPatch = patch(
    name = "Custom sync provider",
    description = "Provides an independent, extensible bidirectional vault sync engine with hash-based change tracking and conflict detection (never spoofs Obsidian Sync).",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("custom_sync_provider") }
}

@Suppress("unused")
val googleDriveSyncPatch = patch(
    name = "Google Drive sync",
    description = "Adds bidirectional Google Drive API v3 vault synchronization using user-authorized OAuth tokens stored in Android Keystore and explicit folder selection.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customSyncProviderPatch)
    execute { enableObsidianFeature("google_drive_sync") }
}

@Suppress("unused")
val oneDriveSyncPatch = patch(
    name = "OneDrive sync",
    description = "Adds bidirectional Microsoft Graph OneDrive synchronization with Keystore-protected OAuth tokens.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customSyncProviderPatch)
    execute { enableObsidianFeature("onedrive_sync") }
}

@Suppress("unused")
val webDavSyncPatch = patch(
    name = "WebDAV sync",
    description = "Adds WebDAV (PROPFIND/GET/PUT/DELETE) vault synchronization compatible with Nextcloud, OwnCloud, and standard WebDAV servers.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customSyncProviderPatch)
    execute { enableObsidianFeature("webdav_sync") }
}

@Suppress("unused")
val selfHostedSyncPatch = patch(
    name = "Self-hosted sync",
    description = "Adds open REST/self-hosted server synchronization with bearer token authentication in Android Keystore.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customSyncProviderPatch)
    execute { enableObsidianFeature("self_hosted_sync") }
}

@Suppress("unused")
val s3StorageSyncPatch = patch(
    name = "S3 storage sync",
    description = "Adds S3-compatible object storage synchronization with secure Keystore credential storage.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customSyncProviderPatch)
    execute { enableObsidianFeature("s3_storage_sync") }
}

@Suppress("unused")
val peerToPeerSyncPatch = patch(
    name = "Peer-to-peer sync",
    description = "Adds direct LAN peer-to-peer vault synchronization between authorized devices using pairing tokens.",
    default = false,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customSyncProviderPatch)
    execute { enableObsidianFeature("p2p_sync") }
}

@Suppress("unused")
val backgroundSyncEnginePatch = patch(
    name = "Background sync engine",
    description = "Adds battery-aware and metered-network-aware background synchronization policies and live status notifications.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customSyncProviderPatch)
    execute { enableObsidianFeature("background_sync_engine") }
}

@Suppress("unused")
val gitHubVaultSyncPatch = patch(
    name = "GitHub vault sync",
    description = "Adds GitHub REST API repository synchronization supporting private repositories, branches, commit SHA tracking, and conflict detection.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customSyncProviderPatch)
    execute { enableObsidianFeature("github_vault_sync") }
}

@Suppress("unused")
val smartConflictResolutionPatch = patch(
    name = "Smart conflict resolution",
    description = "Provides a 3-way visual diff conflict resolver that preserves automatic backup copies and supports keep-local, keep-remote, and merge actions.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customSyncProviderPatch)
    execute { enableObsidianFeature("smart_conflict_resolution") }
}

@Suppress("unused")
val selfHostedPublishPatch = patch(
    name = "Self-hosted publish",
    description = "Exports selected notes to static HTML, Quartz, MkDocs, or Hugo site bundles with explicit user confirmation before publishing (never spoofs Obsidian Publish).",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("self_hosted_publish") }
}
