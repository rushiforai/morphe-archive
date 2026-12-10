/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/SmoothCameraRenderPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Smooth camera UI render patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotationElement
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.value.ImmutableBooleanEncodedValue
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private const val CAMERA_CONFIG_MODULE_CLASS = "Lcom/locket/Locket/CameraConfig/CameraConfigModule;"
private const val REACT_METHOD_ANNOTATION = "Lcom/facebook/react/bridge/ReactMethod;"
private const val STRING_TYPE = "Ljava/lang/String;"

/**
 * Attachment: `CameraConfigModule.setCaptureOverrides` in DEX and `applyCaptureOverrides` in HBC v96.
 * Mechanism: Converts `@ReactMethod(isBlockingSynchronousMethod = true)` returning `Z` into an
 * asynchronous `V` ReactMethod (`isBlockingSynchronousMethod = false`) so camera config sync no
 * longer stalls the JS render thread, and inserts `LoadConstTrue` before `Ret` in JS
 * `applyCaptureOverrides` so callers keep their expected `true` return value.
 * Constraint: Structural method signature change baked at patch time (`ToggleMode.PATCH_TIME`).
 */
@Suppress("unused")
val smoothCameraRenderPatch = patch(
    name = "Smooth camera UI render",
    description = "Moves CameraConfig capture overrides off the synchronous React Native JS render thread to reduce camera UI jank. [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SMOOTH_CAMERA_RENDER)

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

        queueBundleMutations(
            "Smooth camera UI render",
            HermesMutation.ReturnTrueFromAsyncCaptureOverrides,
        )
    }
}
