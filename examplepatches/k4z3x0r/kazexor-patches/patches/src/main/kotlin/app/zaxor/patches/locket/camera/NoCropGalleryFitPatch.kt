/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/NoCropGalleryFitPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / No-Crop Gaussian Blur Fit & Polaroid Frame for gallery photos

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensurePhotoPipelineHooked
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val ALLOWED_FIT_STYLES = setOf(
    "blur_fit",
    "polaroid_white",
    "polaroid_black",
    "polaroid_date",
    "cinema_matte",
)

/**
 * Intercepts `expo-image-manipulator`'s square center-crop on non-square portrait (`9:16` / `3:4`)
 * or landscape (`16:9` / `4:3`) gallery uploads and composes the full uncropped photo inside a `1:1`
 * square over a smooth Gaussian-blurred backdrop or classic white/black Polaroid frame.
 */
internal val noCropGalleryFitPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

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
        description = "Background frame style for uncropped gallery photos (switchable live in Settings).",
        required = false,
    ) { value -> value in ALLOWED_FIT_STYLES }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.NO_CROP_GALLERY_FIT)

        val resolvedStyle = (frameStyle ?: "blur_fit").takeIf { it in ALLOWED_FIT_STYLES } ?: "blur_fit"
        applyPatchDefaultInMainApplication(PatchOptionId.NO_CROP_FIT_STYLE, resolvedStyle)

        ensurePhotoPipelineHooked()

        // Native 2.2.3+ SquareCropActivity high-quality crop intent hook.
        Fingerprint(
            definingClass = "Lcom/locket/media/SquareCropActivity;",
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
        ).methodOrNull?.let { cropOnCreate ->
            mutableClassDefBy(cropOnCreate.definingClass).methods
                .firstOrNull { it.name == cropOnCreate.name && it.parameterTypes == cropOnCreate.parameterTypes }
                ?.addInstructions(
                    0,
                    "invoke-static {p0}, Lapp/zaxor/extension/locket/LocketDisplayRefresh;->onCropActivityCreate(Landroid/app/Activity;)V",
                )
        }
    }
}
