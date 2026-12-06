package app.morphe.patches.obsidian.ai

import app.morphe.patcher.patch.patch
import app.morphe.patches.obsidian.core.enableObsidianFeature
import app.morphe.patches.obsidian.core.obsidianCorePatch
import app.morphe.patches.obsidian.settings.obsidianPatchLabSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val customAiEndpointPatch = patch(
    name = "Custom AI endpoint — PatchLab AI Gateway",
    description = "Adds a multi-provider AI Gateway supporting OpenAI-compatible, Anthropic, Gemini, OpenRouter, Ollama, LM Studio, llama.cpp, and custom HTTPS endpoints with Android Keystore key isolation, streaming, model discovery, and token budgets.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, obsidianPatchLabSettingsPatch)
    execute { enableObsidianFeature("custom_ai_endpoint") }
}

@Suppress("unused")
val aiAssistantPanelPatch = patch(
    name = "AI assistant panel",
    description = "Adds an integrated streaming AI Assistant chat panel with note/RAG context selection, explicit data-disclosure banner, editor insertion, and Markdown export.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customAiEndpointPatch)
    execute { enableObsidianFeature("ai_assistant_panel") }
}

@Suppress("unused")
val semanticVaultSearchPatch = patch(
    name = "Semantic vault search",
    description = "Adds incremental vault chunk indexing with remote AI embeddings and built-in offline BM25/TF-IDF hybrid ranking.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customAiEndpointPatch)
    execute { enableObsidianFeature("semantic_vault_search") }
}

@Suppress("unused")
val vaultRagEnginePatch = patch(
    name = "Vault RAG engine",
    description = "Adds heading-aware RAG retrieval with token budgeting, clickable [[wikilink]] citations, and automatic exclusion of #private and patchlab-exclude notes.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customAiEndpointPatch, semanticVaultSearchPatch)
    execute { enableObsidianFeature("vault_rag_engine") }
}

@Suppress("unused")
val aiAutoLinkingPatch = patch(
    name = "AI auto-linking",
    description = "Detects unlinked note mentions and suggests wikilinks, backlinks, and related notes.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, semanticVaultSearchPatch)
    execute { enableObsidianFeature("ai_auto_linking") }
}

@Suppress("unused")
val aiVoiceTranscriptionPatch = patch(
    name = "AI voice transcription",
    description = "Supports Whisper-compatible, Deepgram, and self-hosted transcription endpoints for converting audio recordings into structured Markdown notes.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customAiEndpointPatch)
    execute { enableObsidianFeature("ai_voice_transcription") }
}

@Suppress("unused")
val aiDocumentExtractionPatch = patch(
    name = "AI document extraction",
    description = "Extracts structured Markdown, tables, and summaries from PDFs and images using bundled PDF.js and configured vision AI endpoints.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customAiEndpointPatch)
    execute { enableObsidianFeature("ai_document_extraction") }
}

@Suppress("unused")
val localAiSupportPatch = patch(
    name = "Local AI support",
    description = "Enables local and LAN inference profiles for Ollama, LM Studio, and llama.cpp servers with automatic model discovery.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.obsidian())
    dependsOn(obsidianCorePatch, customAiEndpointPatch)
    execute { enableObsidianFeature("local_ai_support") }
}
