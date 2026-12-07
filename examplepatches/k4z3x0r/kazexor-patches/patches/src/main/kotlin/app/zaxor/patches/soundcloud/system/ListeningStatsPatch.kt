// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/ListeningStatsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% private local on-device listening statistics
// Portions derived from Allvoid/arsound ListeningStatsPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerStateHooked
import app.zaxor.patches.soundcloud.shared.ensureMediaMetadataHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val listeningStatsPatch = patch(
    name = "Local listening statistics",
    description = "Counts tracks played, listening duration, and top recent plays 100% locally on your device inside SoundCloud X0R Settings with zero external uploads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.LISTENING_STATS)
        ensureExoPlayerPlayHooked()
        ensureExoPlayerStateHooked()
        ensureMediaMetadataHooked()
    }
}
