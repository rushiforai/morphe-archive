// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CameraExposureAndFocusPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Hardware EV exposure bias & Tap-to-Focus reticle
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Nitro HybridCameraControllerSpec exposure bias & focus reticle hook concept)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_CAMERA_PRO_CONTROLLER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.MAIN_ACTIVITY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PREVIEW_VIEW_MANAGER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.ensureMainActivityTouchHooked
import io.github.ryuuseiakira.locket.patches.shared.ensurePreviewGridDrawableHooked
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hookBeforeAllReturns
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val nitroCameraControllerSetZoomFingerprint = Fingerprint(
    name = "setZoom",
    parameters = listOf("D"),
    returnType = "Lcom/margelo/nitro/core/Promise;",
    filters = listOf(opcode(Opcode.NEW_INSTANCE)),
)

/**
 * Attachment: Concrete VisionCamera Nitro `HybridCameraControllerSpec` (`<init>` & `focusTo`) +
 * idempotent `LocketGridDrawable` viewfinder overlay attachment.
 * Mechanism:
 * 1. Captures a weak reference to the active Nitro camera controller on creation and applies
 *    hardware exposure compensation (`setExposureBias(double)` clamped to sensor range).
 * 2. Intercepts `focusTo(HybridMeteringPointSpec, FocusOptions)` to draw an animated iOS-gold
 *    Tap-to-Focus reticle right where the user tapped on the viewfinder.
 * 3. Adds a live EV quick-cycle button inside the camera viewfinder drawer.
 * Constraint: Requires concrete `HybridCameraControllerSpec` exposing `<init>` and 2-arg `focusTo`;
 * live toggleable in Locket Patches Settings (default OFF).
 */
@Suppress("unused")
val cameraExposureAndFocusPatch = patch(
    name = "Pro exposure (EV) & focus ring",
    description = "Adds live hardware EV exposure compensation (-2.0..+2.0 EV), a viewfinder EV button, an animated golden Tap-to-Focus reticle, and VisionCamera 5 optical pro controls (Night Low-Light Boost, Smooth Auto-Focus, Lens Distortion Correction, and dimmable LED torch strength). [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val defaultExposureEvTenths by intOption(
        key = "defaultExposureEvTenths",
        default = 0,
        title = "Default exposure bias (0.1 EV steps)",
        description = "Hardware EV exposure compensation in tenths (-20 = -2.0 EV .. 0 = Auto .. +20 = +2.0 EV).",
        required = false,
    ) { value -> value == null || value in -20..20 }

    val showExposureButton by booleanOption(
        key = "showExposureButton",
        default = true,
        title = "Show viewfinder EV exposure button",
        description = "Displays an EV exposure cycle button inside the camera viewfinder drawer.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val showFocusRingHud by booleanOption(
        key = "showFocusRingHud",
        default = true,
        title = "Show golden Tap-to-Focus reticle",
        description = "Draws an animated iOS-style golden focus square when tapping the viewfinder.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val enableLowLightBoost by booleanOption(
        key = "enableLowLightBoost",
        default = false,
        title = "Enable Night Low-Light Boost",
        description = "Activates hardware low-light camera boost in dim environments when supported by the sensor.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val enableSmoothAutoFocus by booleanOption(
        key = "enableSmoothAutoFocus",
        default = true,
        title = "Enable smooth auto-focus",
        description = "Uses smooth continuous autofocus transitions on supported VisionCamera 5 sensors.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val enableDistortionCorrection by booleanOption(
        key = "enableDistortionCorrection",
        default = true,
        title = "Enable lens distortion correction",
        description = "Enables hardware optical lens distortion correction on supported wide/ultrawide cameras.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val torchStrengthPct by intOption(
        key = "torchStrengthPct",
        default = 100,
        title = "LED torch strength (%)",
        description = "Hardware LED torch brightness level on Android 13+ dimmable flash devices (10-100%).",
        required = false,
    ) { value -> value == null || value in 10..100 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_EXPOSURE_FOCUS)

        val resolvedEv = (defaultExposureEvTenths ?: 0).coerceIn(-20, 20)
        val resolvedTorchStrength = (torchStrengthPct ?: 100).coerceIn(10, 100)
        applyPatchDefaultInMainApplication(PatchOptionId.CAMERA_EXPOSURE_EV_TENTHS, resolvedEv.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.EXPOSURE_QUICK_TOGGLE, (showExposureButton ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.FOCUS_RING_HUD, (showFocusRingHud ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CAMERA_LOW_LIGHT_BOOST, (enableLowLightBoost ?: false).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CAMERA_SMOOTH_AUTO_FOCUS, (enableSmoothAutoFocus ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CAMERA_DISTORTION_CORRECTION, (enableDistortionCorrection ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CAMERA_TORCH_STRENGTH_PCT, resolvedTorchStrength.toString())

        // 1. Dynamically hook concrete Nitro HybridCameraControllerSpec <init> & focusTo.
        val controllerClassType = nitroCameraControllerSetZoomFingerprint.classDef.type
        val controllerClass = mutableClassDefBy(controllerClassType)

        val ctors = controllerClass.methods.filter { it.name == "<init>" && it.implementation != null }
        val ctor = ctors.firstOrNull { candidate ->
            val firstInitCall = candidate.instructions.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.INVOKE_DIRECT) {
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { it.name == "<init>" }
                } else {
                    null
                }
            }
            firstInitCall != null && firstInitCall.definingClass != controllerClassType
        } ?: ctors.firstOrNull()
            ?: throw PatchException("Could not locate <init> on $controllerClassType.")

        ctor.hookBeforeAllReturns(Opcode.RETURN_VOID) { _, _ ->
            "invoke-static/range {p0 .. p0}, $LOCKET_CAMERA_PRO_CONTROLLER_CLASS->onControllerCreated(Ljava/lang/Object;)V"
        }

        val focusMethod = controllerClass.methods.firstOrNull { m ->
            m.name == "focusTo" && m.parameterTypes.size == 2 && m.implementation != null
        } ?: throw PatchException("Could not locate focusTo(*, *) on $controllerClassType.")
        focusMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $LOCKET_CAMERA_PRO_CONTROLLER_CLASS->onFocusTriggered(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        // 2. Ensure LocketGridDrawable + MainActivity touch dispatch + Home captureStage sync are attached (idempotent).
        ensurePreviewGridDrawableHooked(mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS))
        ensureMainActivityTouchHooked(mutableClassDefBy(MAIN_ACTIVITY_CLASS))
        queueBundleMutations(
            "Pro exposure (EV) & focus ring",
            HermesMutation.ViewfinderDrawerStageSync,
        )
    }
}
