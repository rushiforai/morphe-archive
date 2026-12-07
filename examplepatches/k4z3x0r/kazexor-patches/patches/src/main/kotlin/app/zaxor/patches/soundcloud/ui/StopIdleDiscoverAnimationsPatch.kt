// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/StopIdleDiscoverAnimationsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Stops idle infinite Compose animations on Discover tab
// Portions derived from Allvoid/arsound FeedMuteIconPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureIdleDiscoverAnimationsStopped
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val stopIdleDiscoverAnimationsPatch = patch(
    name = "Stop idle Discover animations",
    description = "Eliminates endless 60/120fps Compose redraws in the Discover 'Tap to preview' speaker overlay and hidden card loading spinners to cut idle GPU and battery drain.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.STOP_IDLE_DISCOVER_ANIMATIONS)
        ensureIdleDiscoverAnimationsStopped()
    }
}
