// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/HideFeedRepostsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Filter reposts from Feed & GraphQL Following feed
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureStreamFilterHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val hideFeedRepostsPatch = patch(
    name = "Hide reposts in Feed",
    description = "Optional runtime toggle (off by default) that filters reposted tracks and playlists out of Feed and Following so only original artist uploads appear.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_FEED_REPOSTS)
        ensureStreamFilterHooked()
    }
}
