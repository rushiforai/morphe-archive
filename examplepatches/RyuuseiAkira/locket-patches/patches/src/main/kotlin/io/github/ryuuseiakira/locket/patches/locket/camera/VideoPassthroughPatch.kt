// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VideoPassthroughPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Lossless square video passthrough patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.installVideoTransformerAndEncoderHooks
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: `VideoTransformer.cropVideo` via shared idempotent `installVideoTransformerAndEncoderHooks()`.
 * Mechanism: Inspects video dimensions (respecting 90/270-degree display rotation) and file size
 * (`<= 10.0 MB`); when the source already matches target square dimensions, stream-copies directly
 * to the output cache file and resolves React Native's `Promise` without Media3 re-encoding.
 * Constraint: Toggleable live via `Locket Patches` Settings (`ToggleMode.LIVE`); falls back cleanly
 * to stock Media3 transcoding on any mismatch or I/O failure.
 */
@Suppress("unused")
val videoPassthroughPatch = patch(
    name = "Lossless square video passthrough",
    description = "Skips Media3 video re-encoding and stream-copies directly when a video already matches target square dimensions and upload size limit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_PASSTHROUGH)
        installVideoTransformerAndEncoderHooks()
    }
}
