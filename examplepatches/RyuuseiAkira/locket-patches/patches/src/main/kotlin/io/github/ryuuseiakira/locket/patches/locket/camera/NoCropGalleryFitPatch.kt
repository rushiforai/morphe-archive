// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/NoCropGalleryFitPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unified No-Crop gallery photo fit & Media3 video No-Crop patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (expo-image-manipulator square-crop interception, No-Crop Gaussian/Polaroid composer & Media3 Presentation No-Crop hook)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PREVIEW_VIEW_MANAGER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.ensurePhotoPipelineHooked
import io.github.ryuuseiakira.locket.patches.shared.ensurePreviewGridDrawableHooked
import io.github.ryuuseiakira.locket.patches.shared.installVideoNoCropHook
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

private val ALLOWED_FIT_STYLES = setOf(
    "blur_fit",
    "polaroid_white",
    "polaroid_black",
    "polaroid_date",
    "cinema_matte",
)

/**
 * Attachment:
 * 1. `ensurePreviewGridDrawableHooked(...)` (`LocketGridDrawable`) on `HybridPreviewViewManager`
 *    so standalone builds track active `PreviewView` attachment for Moment-vs-avatar scoping.
 * 2. `ensurePhotoPipelineHooked()` (`LocketPhotoProcessor`) on Nitro Image `saveToFile` and
 *    `expo-image-manipulator` URI + `CropTransformer.transform(Bitmap)` hooks.
 * 3. `installVideoNoCropHook()` (`LocketVideoHelper`) on `VideoTransformer.cropVideo` wrapping
 *    Media3 `Presentation.createForWidthAndHeight(w, h, layout)`.
 * Mechanism:
 * - **Photos:** Intercepts `expo-image-manipulator`'s square center-crop on non-square portrait
 *   (`9:16` / `3:4`) or landscape (`16:9` / `4:3`) gallery uploads and composes the full uncropped
 *   photo inside a `1:1` square over a smooth Gaussian-blurred backdrop, classic white/black
 *   Polaroid frame, Polaroid with date, or Cinema Matte frame.
 * - **Videos:** Switches Media3 `Presentation` layout to `LAYOUT_SCALE_TO_FIT (0)` so portrait and
 *   landscape videos fit uncropped inside a `1:1` square with audio preserved.
 * Constraint: Only intercepts Moment gallery photo/video uploads (never Profile Pics, Group Photos,
 * or Rollcall); live toggleable with independent Photo and Video switches in Locket Patches
 * Settings (default OFF).
 */
@Suppress("unused")
val noCropGalleryFitPatch = patch(
    name = "No-Crop photos & videos",
    description = "Keeps full portrait/landscape gallery photos uncropped inside a 1:1 Gaussian-blurred backdrop or Polaroid / Cinema Matte frame, and fits portrait/landscape videos uncropped inside a 1:1 square via Media3. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val photoNoCrop by booleanOption(
        key = "photoNoCrop",
        default = true,
        title = "No-Crop gallery photos",
        description = "Fits portrait and landscape gallery photos uncropped inside a 1:1 frame instead of center-cropping (live toggleable in Akira Patches Settings).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val frameStyle by stringOption(
        key = "frameStyle",
        default = "blur_fit",
        values = mapOf(
            "Gaussian Blur Fit (Default)" to "blur_fit",
            "White Polaroid Frame" to "polaroid_white",
            "Black Darkroom Frame" to "polaroid_black",
            "Polaroid + Auto Date" to "polaroid_date",
            "Cinema Matte Frame" to "cinema_matte",
        ),
        title = "Default No-Crop frame style",
        description = "Background frame style for uncropped gallery photos (switchable live in Akira Patches Settings).",
        required = false,
    ) { value -> value == null || value in ALLOWED_FIT_STYLES }

    val videoNoCropFit by booleanOption(
        key = "videoNoCropFit",
        default = true,
        title = "No-Crop videos",
        description = "Fits portrait and landscape uploaded videos uncropped inside a 1:1 square instead of center-cropping (live toggleable in Akira Patches Settings).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.NO_CROP_GALLERY_FIT)

        val resolvedStyle = (frameStyle ?: "blur_fit").takeIf { it in ALLOWED_FIT_STYLES } ?: "blur_fit"
        applyPatchDefaultInMainApplication(PatchOptionId.NO_CROP_PHOTO_FIT, (photoNoCrop ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.NO_CROP_FIT_STYLE, resolvedStyle)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_NO_CROP_FIT, (videoNoCropFit ?: true).toString())

        ensurePreviewGridDrawableHooked(mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS))
        ensurePhotoPipelineHooked()
        installVideoNoCropHook()
    }
}
