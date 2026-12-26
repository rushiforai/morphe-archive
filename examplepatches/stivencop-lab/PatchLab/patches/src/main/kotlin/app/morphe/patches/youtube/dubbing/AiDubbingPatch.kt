package app.morphe.patches.youtube.dubbing

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.audio.advancedAudioEnginePatch
import app.morphe.patches.youtube.player.advancedPlayerPatch
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.patches.youtube.settings.registerInstalledPatchKey

@Suppress("unused")
val aiDubbingPatch = patch(
    name = "AI Voice Dubbing",
    description = "Adds real-time Spanish AI voice dubbing for videos without a Spanish audio track: " +
        "extracts timed captions via Innertube (optional Deepgram Nova-3 STT fallback), asks Gemini " +
        "(BYOK, encrypted in Android Keystore) to cast the most natural Deepgram Aura-2 Spanish voice " +
        "(with EN/ES code-switching for technical videos) and literally translate upcoming sentences, " +
        "then plays synced 24kHz WAV speech with smooth original-audio ducking and local LRU caching. " +
        "Disabled by default until configured in PatchLab Settings.",
    default = false,
) {
    category("Audio")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch, advancedPlayerPatch, advancedAudioEnginePatch)

    execute {
        registerInstalledPatchKey("ai_dubbing")
    }
}