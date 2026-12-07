// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/ScreenComfortPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Keep screen awake & ultra-low Night Dimmer brightness override

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val screenComfortPatch = patch(
    name = "Keep screen awake & Night dimmer",
    description = "Provides live toggles for FLAG_KEEP_SCREEN_ON (car mounts / DJ desks) and an optional ultra-low night brightness dimmer (1%–50%) for pitch-black bedroom listening.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SCREEN_COMFORT)
    }
}
