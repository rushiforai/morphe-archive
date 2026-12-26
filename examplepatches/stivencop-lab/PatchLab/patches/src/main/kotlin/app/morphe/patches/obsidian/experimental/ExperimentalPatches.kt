package app.morphe.patches.obsidian.experimental

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.ai.aiDocumentExtractionPatch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.mcp.mcpVaultServerPatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val floatingVaultWindowsPatch = patch(
    name = "Floating vault windows",
    description = "Experimental multitasking and quick-access floating note dialogs within Obsidian.",
    default = false,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("floating_vault_windows") }
}

@Suppress("unused")
val advancedOcrPatch = patch(
    name = "Advanced OCR",
    description = "Experimental OCR and table extraction workflow combining PDF.js text layers with configured vision AI models.",
    default = false,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, aiDocumentExtractionPatch)
    execute { enableObsidianFeature("advanced_ocr") }
}

@Suppress("unused")
val multiInstanceSupportPatch = patch(
    name = "Multi-instance support",
    description = "Experimental multi-window metadata support for viewing multiple vaults with write-concurrency warnings.",
    default = false,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("multi_instance_support") }
}

@Suppress("unused")
val localRestApiPatch = patch(
    name = "Local REST API",
    description = "Exposes authenticated loopback-only (127.0.0.1) REST endpoints (/api/v1/health, /notes, /search, /stats) alongside the MCP Vault Server.",
    default = false,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, mcpVaultServerPatch)
    execute { enableObsidianFeature("local_rest_api") }
}
