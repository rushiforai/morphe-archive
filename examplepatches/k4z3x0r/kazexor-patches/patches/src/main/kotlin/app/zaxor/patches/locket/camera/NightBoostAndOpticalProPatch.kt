/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/NightBoostAndOpticalProPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / VisionCamera 5 Night Low-Light Boost, Smooth AF, Distortion Correction & Torch Dimmer

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureHybridPreviewViewTracked
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import com.android.tools.smali.dexlib2.Opcode

private const val LOCKET_CAMERA_HARDWARE_PRO_CLASS =
    "Lapp/zaxor/extension/locket/LocketCameraHardwarePro;"

private val opticalControllerSetZoomFingerprint = Fingerprint(
    name = "setZoom",
    parameters = listOf("D"),
    returnType = "Lcom/margelo/nitro/core/Promise;",
    filters = listOf(opcode(Opcode.NEW_INSTANCE)),
)

/**
 * Unlocks VisionCamera 5's hidden optical hardware controls via `HybridCameraControllerSpec`:
 * Night Low-Light Boost (opt-in), Smooth Continuous Auto-Focus, Optical Lens Distortion Correction,
 * Android 13+ Dimmable LED Torch (10–100%), and live AE/AF Exposure+Focus Lock via Camera Hardware Pro Studio.
 */
@Suppress("unused")
val nightBoostAndOpticalProPatch = patch(
    name = "Night Low-Light Boost & optical pro controls",
    description = "Unlocks VisionCamera 5 hardware Night Low-Light Boost (opt-in), Smooth Auto-Focus, Lens Distortion Correction, adjustable LED Torch strength (10–100%), and live AE/AF Lock in Camera Hardware Pro Studio. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, cameraExposureAndFocusPatch)

    val enableLowLightBoost by booleanOption(
        key = "enableLowLightBoost",
        default = false,
        title = "Enable Night Low-Light Boost (opt-in)",
        description = "Activates hardware low-light camera boost in dim environments when supported by the sensor. Off by default so Android 15–17 multi-lens HALs do not conflict with Photo-mode zoom.",
        required = false,
    )

    val enableSmoothAutoFocus by booleanOption(
        key = "enableSmoothAutoFocus",
        default = true,
        title = "Enable smooth cinematic auto-focus",
        description = "Enables gradual continuous auto-focus transitions during preview and recording.",
        required = false,
    )

    val enableDistortionCorrection by booleanOption(
        key = "enableDistortionCorrection",
        default = true,
        title = "Enable optical distortion correction",
        description = "Applies hardware lens barrel-distortion correction on wide and ultra-wide sensors.",
        required = false,
    )

    val torchStrengthPct by intOption(
        key = "torchStrengthPct",
        default = 100,
        title = "Default LED torch strength (%)",
        description = "Default flashlight intensity (10–100%) on Android 13+ hardware supporting dimmable torch.",
        required = false,
    ) { value -> value != null && value in 10..100 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.NIGHT_BOOST_OPTICAL_PRO)
        ensureHybridPreviewViewTracked()

        val resolvedTorch = (torchStrengthPct ?: 100).coerceIn(10, 100)
        applyPatchDefaultInMainApplication(
            PatchOptionId.OPTICAL_LOW_LIGHT_BOOST,
            (enableLowLightBoost ?: false).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.OPTICAL_SMOOTH_AUTOFOCUS,
            (enableSmoothAutoFocus ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.OPTICAL_DISTORTION_CORRECTION,
            (enableDistortionCorrection ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.OPTICAL_TORCH_STRENGTH_PCT,
            resolvedTorch.toString(),
        )

        // Intercept VisionCamera 5's concrete HybridCameraControllerSpec.setTorchMode(TorchMode)
        // so OPTICAL_TORCH_STRENGTH_PCT controls real LED flashlight output whenever torch turns ON.
        val controllerClass = mutableClassDefBy(opticalControllerSetZoomFingerprint.classDef.type)
        val setTorchMethod = controllerClass.methods.firstOrNull { m ->
            m.name == "setTorchMode" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Lcom/margelo/nitro/camera/TorchMode;" &&
                m.implementation != null &&
                m.localRegisterCount() >= 1
        }
        if (setTorchMethod != null) {
            val retType = setTorchMethod.returnType
            if (retType == "V") {
                setTorchMethod.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $LOCKET_CAMERA_HARDWARE_PRO_CLASS->interceptTorchMode(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v0
                        if-eqz v0, :zaxor_stock_torch_mode
                        return-void
                        :zaxor_stock_torch_mode
                    """.trimIndent(),
                )
            } else if (retType.startsWith("L")) {
                setTorchMethod.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $LOCKET_CAMERA_HARDWARE_PRO_CLASS->interceptTorchMode(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v0
                        if-eqz v0, :zaxor_stock_torch_mode
                        check-cast v0, $retType
                        return-object v0
                        :zaxor_stock_torch_mode
                    """.trimIndent(),
                )
            }
        }
    }
}
