package app.template.patches.kimi

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import app.template.patches.shared.conditionalReturnTrue
import app.template.patches.shared.returnEarly

internal const val KIMI_SETTINGS_STATUS = "Lapp/template/extension/phaseai/kimi/KimiSettingsStatus;"

/** Marks one selected Kimi feature in the extension registry, failing closed if it moved. */
internal fun enableKimiStatus(name: String) {
    val status = mutableClassDefBy(KIMI_SETTINGS_STATUS)
    val method = status.methods.singleOrNull {
        it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
    } ?: throw PatchException("Missing Kimi settings status: $name")
    method.returnEarly(true)
}

/**
 * Exposes Kimi's client-side AB-variable gates (com.moonshot.kimichat.abconfig) as
 * Morphe settings switches. The gates report the AB variables "has_claw_group"
 * (Claw group entry), the plugin-list enablement and "audio_transcription_exp"
 * (recording-transcription entry); Kimi's server may still refuse the features
 * these entries open, so this is UI access only.
 */
@Suppress("unused")
val kimiUnlockAbFeaturesPatch = patch(
    name = "Unlock AB features (UI only)",
    description = "Reports Kimi's has_claw_group, plugin-list and audio_transcription_exp AB " +
        "variables as enabled, so the Claw group entry, the plugin list and the Android " +
        "recording-transcription entry become reachable when they are hidden. Also offers the " +
        "ASR vendor switch (Aliyun instead of Tencent, restart to apply). UI access only: Kimi's " +
        "server authorises what those entries actually do, and the features may still be " +
        "rejected. Switchable from Morphe settings at runtime.",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Publish the "installed" flags that make these rows visible in Morphe settings.
        enableKimiStatus("abFeatures")
        enableKimiStatus("asrProvider")
        kimiAbClawGroupGate.method.apply {
            conditionalReturnTrue(
                "Lapp/template/extension/phaseai/kimi/KimiHooks;",
                "clawGroupEnabled",
            )
        }
        kimiAbPluginListGate.method.apply {
            conditionalReturnTrue(
                "Lapp/template/extension/phaseai/kimi/KimiHooks;",
                "pluginListEnabled",
            )
        }
        kimiAudioTranscriptionGate.method.apply {
            conditionalReturnTrue(
                "Lapp/template/extension/phaseai/kimi/KimiHooks;",
                "audioTranscriptionEnabled",
            )
        }
    }
}
