package app.morphe.patches.obsidian.mcp

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val mcpClientIntegrationPatch = patch(
    name = "MCP client integration",
    description = "Adds an Android-compatible MCP client supporting Streamable HTTP and SSE transports, Keystore-backed OAuth/Bearer auth, tool discovery, per-tool allowlists, and redacted logging.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("mcp_client") }
}

@Suppress("unused")
val mcpVaultServerPatch = patch(
    name = "MCP vault server",
    description = "Adds a loopback-only (127.0.0.1) authenticated JSON-RPC 2.0 MCP server exposing 15 vault tools with constant-time Bearer auth, read-only default, token rotation, rate limiting, and audit log.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("mcp_vault_server") }
}
