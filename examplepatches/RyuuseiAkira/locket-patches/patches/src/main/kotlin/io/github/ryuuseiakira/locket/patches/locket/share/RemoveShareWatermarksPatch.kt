// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/RemoveShareWatermarksPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Remove share watermarks patch

package io.github.ryuuseiakira.locket.patches.locket.share

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.guardEmptyArrayReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication

private val imageMarkerDrawFingerprint = Fingerprint(
    returnType = "Landroid/graphics/Bitmap;",
    strings = listOf("Watermark bitmap at index "),
    custom = { _, classDef ->
        classDef.type.startsWith("Lcom/jimmydaddy/imagemarker/")
    },
)

@Suppress("unused")
val removeShareWatermarksPatch = patch(
    name = "Remove share watermarks",
    description = "Strips Locket overlay watermarks from shared History and Moment images while preserving normal saving and scaling. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.REMOVE_WATERMARKS)

        val composerMethod = imageMarkerDrawFingerprint.originalMethod
        val arrayGetters = composerMethod.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .filter { ref ->
                ref.name != "<init>" &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType.startsWith("[L")
            }
            .distinctBy { "${it.definingClass}->${it.name}${it.returnType}" }

        if (arrayGetters.size != 1) {
            throw PatchException(
                "Expected 1 watermark overlay array getter in ${composerMethod.definingClass}, found ${arrayGetters.size}."
            )
        }

        val targetRef = arrayGetters[0]
        val targetClass = mutableClassDefBy(targetRef.definingClass)
        val targetMethod = targetClass.methods.firstOrNull { method ->
            method.name == targetRef.name &&
                method.parameterTypes.isEmpty() &&
                method.returnType == targetRef.returnType
        } ?: throw PatchException(
            "Unable to locate mutable watermark getter ${targetRef.definingClass}->${targetRef.name}()${targetRef.returnType}."
        )

        targetMethod.guardEmptyArrayReturnEarly(PatchFeatureId.REMOVE_WATERMARKS, targetMethod.returnType)
    }
}
