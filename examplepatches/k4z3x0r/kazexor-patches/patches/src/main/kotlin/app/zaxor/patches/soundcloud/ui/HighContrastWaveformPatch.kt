// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/HighContrastWaveformPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / High-contrast accessibility waveform palette (Wave V)

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val highContrastWaveformPatch = patch(
    name = "High-contrast accessibility waveform palette",
    description = "Applies a color-blind friendly WCAG AAA high-contrast Okabe-Ito waveform palette for maximum scrubbing legibility and restores original waveform colors cleanly when OFF.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SC_HIGH_CONTRAST_WAVEFORM)
        ensureSoundCloudLifecycleHooked()
    }
}
