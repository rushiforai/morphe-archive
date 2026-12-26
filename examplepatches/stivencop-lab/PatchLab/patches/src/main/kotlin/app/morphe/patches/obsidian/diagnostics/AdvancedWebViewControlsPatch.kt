package app.morphe.patches.obsidian.diagnostics

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val advancedWebViewControlsPatch = patch(
    name = "Advanced WebView controls",
    description = "Adds redacted WebView JS error capture, JVM memory telemetry, and safe WebView cache clearing without weakening TLS or origin security.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("advanced_webview_controls") }
}
