// patches/src/main/kotlin/app/zaxor/patches/locket/camera/ExtraCaptionPresetsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Decorative gradient & emoji caption presets in overlay_items

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Appends an `✨ Ideas` section with 8 decorative gradient + emoji caption cards (Fit check,
 * Coffee run, On my way, Weekend, Good vibes, Photo dump, Sunset, Late night) to the bundled
 * `overlay_items` JSON and pins `overlayItems()` to return that local list inside the single-pass
 * Hermes bundle session.
 */
@Suppress("unused")
val extraCaptionPresetsPatch = patch(
    name = "Extra caption presets",
    description = "Adds 8 decorative emoji & gradient caption cards (Fit check, Coffee run, On my way, Weekend, Good vibes, Photo dump, Sunset, Late night) to the caption picker. [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.EXTRA_CAPTION_PRESETS)

        queueBundleMutations(
            "Extra caption presets",
            HermesMutation.InjectExtraCaptionPresets,
        )
    }
}
