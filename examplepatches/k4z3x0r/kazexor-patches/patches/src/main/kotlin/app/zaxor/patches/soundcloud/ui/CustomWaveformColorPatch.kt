// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/CustomWaveformColorPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Custom played audio waveform accent color
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.WAVEFORM_COLOR_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val customWaveformColorPatch = patch(
    name = "Custom waveform accent color",
    description = "Recolors SoundCloud's played audio waveform bars with curated accent presets or any custom #RRGGBB hex color chosen live in SoundCloud X0R Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CUSTOM_WAVEFORM_COLOR)

        exactMethod(
            "${SC_ROOT}player/progress/waveform/WaveformView;",
            name = "onSizeChanged",
            parameters = listOf("I", "I", "I", "I"),
        ).addInstruction(
            0,
            "invoke-static { p0 }, $WAVEFORM_COLOR_CLASS->recolour(Landroid/view/View;)V",
        )
    }
}
