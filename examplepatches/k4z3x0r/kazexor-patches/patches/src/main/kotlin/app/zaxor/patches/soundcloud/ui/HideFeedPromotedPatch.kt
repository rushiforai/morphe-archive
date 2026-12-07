// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/HideFeedPromotedPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Filter promoted tracks & playlists from Feed & Following

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureStreamFilterHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val hideFeedPromotedPatch = patch(
    name = "Hide promoted items in Feed",
    description = "Filters promoted tracks and sponsored playlists out of Feed and Following.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_FEED_PROMOTED)
        ensureStreamFilterHooked()
    }
}
