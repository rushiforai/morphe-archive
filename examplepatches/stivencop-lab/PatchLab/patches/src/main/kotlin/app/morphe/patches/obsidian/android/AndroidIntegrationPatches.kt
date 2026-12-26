package app.morphe.patches.obsidian.android

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.ensureMainActivityIntentFilter
import app.morphe.patches.obsidian.core.ensureManifestPermission
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val extendedQuickSettingsPatch = patch(
    name = "Extended quick settings",
    description = "Extends Obsidian's Android Quick Settings & shortcuts integration for quick notes, daily notes, voice capture, search, and sync triggers.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("extended_quick_settings") }
}

@Suppress("unused")
val floatingQuickNotePatch = patch(
    name = "Floating quick note",
    description = "Adds a native Android Floating Quick Note composer with folder, tags, daily note append, and instant save into the active vault.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("floating_quick_note") }
}

@Suppress("unused")
val enhancedShareMenuPatch = patch(
    name = "Enhanced share menu",
    description = "Registers MainActivity to receive shared text, URLs, images, PDFs, audio, and documents via Android ACTION_SEND and ACTION_SEND_MULTIPLE.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute {
        enableObsidianFeature("enhanced_share_menu")
        ensureMainActivityIntentFilter(
            actions = listOf("android.intent.action.SEND", "android.intent.action.SEND_MULTIPLE"),
            categories = listOf("android.intent.category.DEFAULT"),
            mimeTypes = listOf("text/*", "image/*", "audio/*", "application/pdf", "application/octet-stream"),
        )
    }
}

@Suppress("unused")
val liveActivitiesPatch = patch(
    name = "Live activities",
    description = "Displays real-time Android progress notifications for vault sync, encrypted backups, AI generation, and voice recording.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute {
        enableObsidianFeature("live_activities")
        ensureManifestPermission("android.permission.POST_NOTIFICATIONS")
    }
}

@Suppress("unused")
val externalDisplayModePatch = patch(
    name = "External display mode",
    description = "Optimizes Obsidian workspace layout, pane splits, and keyboard workflows for Samsung DeX and external monitors.",
    default = false,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("external_display_mode") }
}
