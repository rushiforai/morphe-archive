package app.morphe.patches.obsidian.automation

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.ensureMainActivityIntentFilter
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val androidIntentAutomationPatch = patch(
    name = "Android intent automation",
    description = "Registers allowlisted explicit intents (md.obsidian.action.PATCHLAB_*) for Tasker and MacroDroid automation (disabled by default until enabled in Settings).",
    default = false,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute {
        enableObsidianFeature("android_intent_automation")
        ensureMainActivityIntentFilter(
            actions = listOf(
                "md.obsidian.action.PATCHLAB_QUICK_NOTE",
                "md.obsidian.action.PATCHLAB_SYNC_NOW",
                "md.obsidian.action.PATCHLAB_BACKUP_NOW",
                "md.obsidian.action.PATCHLAB_OPEN_SETTINGS",
                "md.obsidian.action.PATCHLAB_AI_PROMPT",
            ),
            categories = listOf("android.intent.category.DEFAULT"),
        )
    }
}

@Suppress("unused")
val universalCapturePatch = patch(
    name = "Universal capture",
    description = "Adds a unified capture dialog for text, links, explicit clipboard paste, and shared Android content.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("universal_capture") }
}

@Suppress("unused")
val offlineWebClipperPatch = patch(
    name = "Offline web clipper",
    description = "Fetches authorized web pages via native HTTPS and converts them to clean YAML-frontmatter Markdown using Obsidian's bundled Turndown engine.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, universalCapturePatch)
    execute { enableObsidianFeature("offline_web_clipper") }
}
