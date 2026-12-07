// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/CleanTrackingUrlsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Strip tracking query params from copied & shared SoundCloud links

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureClipboardAndShareHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val cleanTrackingUrlsPatch = patch(
    name = "Clean shared tracking URLs",
    description = "Automatically strips si, utm_*, ref, fbclid, and gclid tracking parameters when copying or sharing SoundCloud links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CLEAN_TRACKING_URLS)
        ensureClipboardAndShareHooked()
    }
}
