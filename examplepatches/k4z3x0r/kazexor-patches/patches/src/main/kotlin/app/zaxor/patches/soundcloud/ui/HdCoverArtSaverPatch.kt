// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/HdCoverArtSaverPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / HD Cover Art Viewer & Zero-Permission MediaStore Saver

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensureMediaMetadataHooked
import app.zaxor.patches.soundcloud.shared.ensurePlayerPageBindHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val hdCoverArtSaverPatch = patch(
    name = "HD Cover Art Viewer & Saver",
    description = "Preview and save full-resolution track cover artwork directly to Pictures/SoundCloud X0R via zero-permission Android MediaStore, with strict official SoundCloud CDN validation and offline metadata fallback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HD_COVER_ART_SAVER)
        ensureExoPlayerPlayHooked()
        ensureMediaMetadataHooked()
        ensurePlayerPageBindHooked()
    }
}
