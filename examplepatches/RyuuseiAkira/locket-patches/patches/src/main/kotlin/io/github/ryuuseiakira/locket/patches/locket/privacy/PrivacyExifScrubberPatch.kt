// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/PrivacyExifScrubberPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Lossless Privacy EXIF & GPS metadata scrubber on upload

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.ensureStoragePutFileHooked
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: `ReactNativeFirebaseStorageModule.putFile(appName, path, localFilePath, ...)`
 * (via shared idempotent `ensureStoragePutFileHooked()` in `DexHookEngine.kt`).
 * Mechanism: Invokes `LocketExifScrubber.scrubBeforeUpload(p3)` deterministically AFTER
 * `LocketAutoSaveSent.onPutFile(p1, p2, p3)` and right before Firebase Storage reads the local
 * upload file, stripping GPS coordinates, device serials, XMP/IPTC/COM segments, and video GPS
 * location atoms while keeping orientation intact and avoiding any file race with Auto-save.
 * Constraint: Live toggleable in Akira Patches Settings; non-supported formats pass through untouched.
 */
@Suppress("unused")
val privacyExifScrubberPatch = patch(
    name = "Privacy EXIF & GPS scrubber",
    description = "Losslessly strips GPS location coordinates, serial numbers & private EXIF comments from JPEG uploads before sending while keeping orientation. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val stripCameraModel by booleanOption(
        key = "stripCameraModel",
        default = false,
        title = "Also strip phone make & model",
        description = "Removes camera brand, phone model & software EXIF tags in addition to always scrubbing GPS coordinates.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PRIVACY_EXIF_SCRUBBER)
        applyPatchDefaultInMainApplication(
            PatchOptionId.EXIF_STRIP_CAMERA_MODEL,
            (stripCameraModel ?: false).toString(),
        )

        ensureStoragePutFileHooked()
    }
}
