// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/CameraCaptureStabilityPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated Camera capture stability & speed patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (VisionCamera speed-first qualityPrioritization fallback & UHD_4_3 -> FHD_4_3 cap concepts)
// - k4z3x0r/kazexor-patches (single-pass HBC v96 integration + live PhotoOutputOptions.getQuality() control)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotationElement
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.value.ImmutableBooleanEncodedValue
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_SETTINGS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private const val CAMERA_CONFIG_MODULE_CLASS = "Lcom/locket/Locket/CameraConfig/CameraConfigModule;"
private const val REACT_METHOD_ANNOTATION = "Lcom/facebook/react/bridge/ReactMethod;"
private const val STRING_TYPE = "Ljava/lang/String;"

private val photoOutputGetQualityFingerprint = Fingerprint(
    definingClass = "Lcom/margelo/nitro/camera/PhotoOutputOptions;",
    name = "getQuality",
    parameters = emptyList(),
    returnType = "D",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Consolidated camera capture stability, latency, and render smoothness patch.
 *
 * Combines:
 * 1. Faster camera shutter (fast preview snapshots on Android 14+ / API 34+ instead of full-capture `takePhoto`).
 * 2. Faster photo fallback (speed-first ZSL `qualityPrioritization` fallback + live `PhotoOutputOptions.getQuality()` JPEG quality control).
 * 3. Prevent double shutter firing (filters inner `takeSnapshot` catch handler so fallback only triggers when preview frame is unready).
 * 4. Smooth camera UI render (converts `CameraConfigModule.setCaptureOverrides` to async `V` ReactMethod off the JS render thread).
 * 5. Cap camera photo resolution (caps VisionCamera fallback from 12MP+ `UHD_4_3` to 1440x1920 `FHD_4_3`).
 */
@Suppress("unused")
val cameraCaptureStabilityPatch = patch(
    name = "Camera capture stability & speed",
    description = "Restores fast Android 14+ preview shutter (trades HDR/low-light quality for speed), enables speed-first ZSL photo fallback with live JPEG quality control (60–100%), prevents duplicate shutter firing, moves CameraConfig overrides off the JS render thread, and caps default fallback photo output at 1440x1920. [Toggle in Settings: Live / Restart / Patch-time]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val defaultCameraJpegQuality by intOption(
        key = "defaultCameraJpegQuality",
        default = 85,
        values = mapOf(
            "75% (Fastest / smallest)" to 75,
            "85% (Default — balanced)" to 85,
            "92% (High quality)" to 92,
            "100% (Maximum)" to 100,
        ),
        title = "Default camera JPEG quality (%)",
        description = "Initial live JPEG quality returned by PhotoOutputOptions.getQuality() (60–100%).",
        required = false,
    ) { value -> value == null || value in 60..100 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FAST_CAMERA)
        markFeatureAppliedInMainApplication(PatchFeatureId.FASTER_PHOTO_FALLBACK)
        markFeatureAppliedInMainApplication(PatchFeatureId.PREVENT_DOUBLE_SHUTTER)
        markFeatureAppliedInMainApplication(PatchFeatureId.SMOOTH_CAMERA_RENDER)
        markFeatureAppliedInMainApplication(PatchFeatureId.CAP_CAMERA_PHOTO_RESOLUTION)

        val qualityPct = (defaultCameraJpegQuality ?: 85).coerceIn(60, 100)
        applyPatchDefaultInMainApplication(PatchOptionId.CAMERA_JPEG_QUALITY_PCT, qualityPct.toString())

        // 1. Live JPEG quality hook on VisionCamera PhotoOutputOptions.getQuality()D.
        val getQualityMethod = photoOutputGetQualityFingerprint.method
        if (getQualityMethod.localRegisterCount() < 2) {
            throw PatchException(
                "PhotoOutputOptions.getQuality() needs >= 2 local registers for live JPEG quality hook.",
            )
        }
        getQualityMethod.addInstructions(
            0,
            """
                invoke-static {}, $LOCKET_PATCHES_SETTINGS_CLASS->isCameraFallbackJpegQualityOverridden()Z
                move-result v0
                if-eqz v0, :lp_stock_photo_quality
                invoke-static {}, $LOCKET_PATCHES_SETTINGS_CLASS->getCameraFallbackJpegQuality()D
                move-result-wide v0
                return-wide v0
                :lp_stock_photo_quality
            """.trimIndent(),
        )

        // 2. Convert CameraConfigModule.setCaptureOverrides to async void ReactMethod.
        val moduleClass = mutableClassDefBy(CAMERA_CONFIG_MODULE_CLASS)
        val expectedParams = listOf(STRING_TYPE, "D", "D", STRING_TYPE, STRING_TYPE)
        val origMethod = moduleClass.methods.firstOrNull { method ->
            method.name == "setCaptureOverrides" &&
                method.returnType == "Z" &&
                method.parameterTypes.map { it.toString() } == expectedParams
        } ?: throw PatchException(
            "Could not locate setCaptureOverrides(String, double, double, String, String)Z on $CAMERA_CONFIG_MODULE_CLASS.",
        )

        val origImpl = origMethod.implementation
            ?: throw PatchException("$CAMERA_CONFIG_MODULE_CLASS->setCaptureOverrides has no implementation.")

        var flippedAnnotation = false
        val updatedAnnotations = origMethod.annotations.map { ann ->
            if (ann.type == REACT_METHOD_ANNOTATION) {
                flippedAnnotation = true
                val updatedElements = ann.elements.map { elem ->
                    if (elem.name == "isBlockingSynchronousMethod") {
                        ImmutableAnnotationElement(elem.name, ImmutableBooleanEncodedValue.FALSE_VALUE)
                    } else {
                        ImmutableAnnotationElement(elem.name, elem.value)
                    }
                }.toSet()
                ImmutableAnnotation(ann.visibility, ann.type, updatedElements)
            } else {
                ImmutableAnnotation(ann.visibility, ann.type, ann.elements)
            }
        }.toSet()
        if (!flippedAnnotation) {
            throw PatchException(
                "Expected $REACT_METHOD_ANNOTATION annotation on $CAMERA_CONFIG_MODULE_CLASS->setCaptureOverrides.",
            )
        }

        val clonedParams = origMethod.parameters.map { param ->
            ImmutableMethodParameter(param.type, param.annotations, param.name)
        }
        val asyncMethod = ImmutableMethod(
            origMethod.definingClass,
            origMethod.name,
            clonedParams,
            "V",
            origMethod.accessFlags,
            updatedAnnotations,
            origMethod.hiddenApiRestrictions,
            MutableMethodImplementation(origImpl),
        ).toMutable()

        val returnIndices = asyncMethod.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .map { it.index }
        if (returnIndices.isEmpty()) {
            throw PatchException("Expected return instruction in $CAMERA_CONFIG_MODULE_CLASS->setCaptureOverrides.")
        }
        for (retIdx in returnIndices) {
            asyncMethod.replaceInstruction(retIdx, "return-void")
        }

        moduleClass.methods.remove(origMethod)
        moduleClass.methods.add(asyncMethod)

        // 3. Queue all 6 Hermes HBC v96 capture stability & speed mutations.
        queueBundleMutations(
            "Camera capture stability & speed",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isApiLevelInRange",
                configKey = "take_photo_api_levels",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.BypassCaptureMethodTakePhoto(
                configKey = "take_photo_api_levels",
            ),
            HermesMutation.FasterPhotoFallback(
                configKey = "qualityPrioritization",
            ),
            HermesMutation.FilterSnapshotFallbackCatch(
                configKey = "Camera is not ready for a snapshot",
            ),
            HermesMutation.ReturnTrueFromAsyncCaptureOverrides,
            HermesMutation.CapCameraPhotoResolution,
        )
    }
}
