package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption

internal val voiceFeatureMarkerPatch = resourcePatch(
    description = "Mark the Gboard GigaAM-Dev & Cloud Voice core feature.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    finalize { applyFeatureMarker(this, VoiceConstants.FEATURE_MARKER) }
}

@Suppress("unused")
val gboardVoiceInputPatch = resourcePatch(
    name = "GigaAM-Dev & Cloud Voice",
    description = "Offline ASR (GigaAM GGUF: GigaAM-Dev / Multilingual v2, TinyASR) and cloud ASR (ElevenLabs, Deepgram, Groq) for Gboard. " +
        "Choose which offline native engines to bundle in patch options to control APK size.",
    default = true,
) {
    val offlineEnginesOption = stringOption(
        key = "offline_engines",
        default = OfflineEngineSelection.ALL.id,
        values = linkedMapOf(
            "GigaAM + TinyASR (~8 MB)" to OfflineEngineSelection.ALL.id,
            "GigaAM only (~6.1 MB)" to OfflineEngineSelection.GIGAAM.id,
            "TinyASR only (~1.9 MB)" to OfflineEngineSelection.TINYASR.id,
            "Cloud only (0 MB .so)" to OfflineEngineSelection.NONE.id,
        ),
        title = "Offline ASR engines / Офлайн-движки",
        description = "Select which native arm64-v8a ASR engines to bundle into the APK. " +
            "Cloud providers (ElevenLabs, Deepgram, Groq) always remain available with zero native overhead.",
        required = true,
    ) { value ->
        OfflineEngineSelection.fromOptionOrNull(value) != null
    }

    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    category(VoiceConstants.CATEGORY_GBOARD_ASR)
    dependsOn(
        voiceExtensionCarrierPatch,
        voiceSignatureBypassPatch,
        voiceDictationHookPatch,
        voiceManifestPatch,
        voiceSettingsHubPatch,
        voiceFeatureMarkerPatch,
    )

    finalize {
        val selection = OfflineEngineSelection.fromOptionOrNull(offlineEnginesOption.value)
            ?: OfflineEngineSelection.ALL
        applyVoiceNativeLibs(this, selection)
    }
}
