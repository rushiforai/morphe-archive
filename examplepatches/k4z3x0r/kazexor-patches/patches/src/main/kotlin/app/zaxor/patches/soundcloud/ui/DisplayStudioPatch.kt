// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/DisplayStudioPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 120Hz refresh rate, orientation lock, warm tint & dusk schedule

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val displayStudioPatch = patch(
    name = "Display Studio (120Hz · Orientation · Warm Tint)",
    description = "Adds live 60/90/120Hz preferred display refresh rate control, portrait/landscape orientation lock, warm blue-light tint overlay, and optional dusk-to-dawn (21:00–06:00) night schedule.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DISPLAY_STUDIO)
        ensureSoundCloudLifecycleHooked()
    }
}
