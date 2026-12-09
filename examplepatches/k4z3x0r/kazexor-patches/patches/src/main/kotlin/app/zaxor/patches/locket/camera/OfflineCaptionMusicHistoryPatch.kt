// patches/src/main/kotlin/app/zaxor/patches/locket/camera/OfflineCaptionMusicHistoryPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Offline caption & Now Playing music history LRU

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

@Suppress("unused")
val offlineCaptionMusicHistoryPatch = patch(
    name = "Offline caption & music history",
    description = "Maintains a bounded on-device history of recently used captions and Now Playing song tags for instant offline reuse with zero cloud upload. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.OFFLINE_CAPTION_MUSIC_HISTORY)
    }
}
