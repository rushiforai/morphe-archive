package app.morphe.patches.obsidian.plugins

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val advancedPluginManagerPatch = patch(
    name = "Advanced plugin manager",
    description = "Provides plugin inventory inspection, config backup/restore, and recovery diagnostics without automatically enabling community plugins.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("advanced_plugin_manager") }
}

@Suppress("unused")
val pluginPerformanceMonitorPatch = patch(
    name = "Plugin performance monitor",
    description = "Instruments Obsidian's plugin loader with performance.now() timing and error capture to pinpoint slow or failing plugins.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("plugin_performance_monitor") }
}

@Suppress("unused")
val advancedPluginPermissionsPatch = patch(
    name = "Advanced plugin permissions",
    description = "Adds visibility and auditing for plugin activity and isolates PatchLab Keystore secrets from community plugin JS storage (note: WebView plugins share one JS realm and cannot be OS-sandboxed).",
    default = false,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, advancedPluginManagerPatch)
    execute { enableObsidianFeature("advanced_plugin_permissions") }
}
