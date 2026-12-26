package app.morphe.patches.obsidian.agent

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.ai.customAiEndpointPatch
import app.morphe.patches.obsidian.ai.vaultRagEnginePatch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val obsidianAgentPatch = patch(
    name = "Obsidian agent",
    description = "Adds a controlled vault agent with planning, per-step permissions, strict vault path boundary, prompt-injection untrusted-data isolation, automatic rollback snapshots, and audit logging.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customAiEndpointPatch, vaultRagEnginePatch)
    execute { enableObsidianFeature("obsidian_agent") }
}

@Suppress("unused")
val aiWorkflowBuilderPatch = patch(
    name = "AI workflow builder",
    description = "Provides configurable vault/AI/MCP automation workflows with max-step loop protection and mandatory confirmation for destructive actions.",
    default = false,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianAgentPatch)
    execute { enableObsidianFeature("ai_workflow_builder") }
}
