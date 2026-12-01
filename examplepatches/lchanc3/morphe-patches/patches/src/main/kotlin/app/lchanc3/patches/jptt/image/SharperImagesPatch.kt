package app.lchanc3.patches.jptt.image

import app.lchanc3.patches.jptt.shared.Constants.COMPATIBILITY_JPTT
import app.lchanc3.patches.jptt.shared.Constants.EXTENSION_IMAGE_QUALITY_CLASS
import app.lchanc3.patches.jptt.shared.extensionHookPatch
import app.lchanc3.patches.jptt.shared.fillBridge
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val sharperImagesPatch = bytecodePatch(
    name = "Sharper images",
    description = "Shows pictures at the resolution they are drawn at. The full size " +
        "viewer no longer halves anything taller or wider than 2048 pixels, and previews " +
        "are no longer decoded smaller than their frame. Uses more memory for large pictures.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JPTT)

    dependsOn(extensionHookPatch)

    execute {
        // new-instance followed by its constructor, both replaced by one call
        // that returns the object into the register the constructor filled.
        ShowPictureFingerprint.let {
            val method = it.method
            val constructorIndex = it.instructionMatches[1].index
            val constructor = method.getInstruction<FiveRegisterInstruction>(constructorIndex)
            val resizeOptions = (method.getInstruction<ReferenceInstruction>(constructorIndex).reference
                as MethodReference).definingClass

            // The four-argument constructor the extension's sizes go through.
            if (classDefBy(resizeOptions).methods.none {
                    it.name == "<init>" && it.parameterTypes.joinToString("") == "IIFF"
                }
            ) {
                throw PatchException("$resizeOptions, Fresco's ResizeOptions, has no (int, int, float, float) constructor.")
            }
            fillBridge(
                EXTENSION_IMAGE_QUALITY_CLASS, "newResizeOptions", 5,
                """
                    new-instance v0, $resizeOptions
                    invoke-direct { v0, p0, p1, p2, p3 }, $resizeOptions-><init>(IIFF)V
                    return-object v0
                """,
            )

            val result = constructor.registerC
            method.removeInstruction(constructorIndex)
            method.replaceInstruction(
                constructorIndex - 1,
                "invoke-static { v${constructor.registerD}, v${constructor.registerE} }, " +
                    "$EXTENSION_IMAGE_QUALITY_CLASS->previewResizeOptions(II)Ljava/lang/Object;",
            )
            method.addInstructions(
                constructorIndex,
                """
                    move-result-object v$result
                    check-cast v$result, $resizeOptions
                """,
            )
        }

        // The view is the call's receiver, still in its register right after.
        LoadWithSubSamplingViewFingerprint.let {
            val index = it.instructionMatches.first().index
            val call = it.method.getInstruction<FiveRegisterInstruction>(index)

            it.method.addInstruction(
                index + 1,
                "invoke-static { v${call.registerC} }, " +
                    "$EXTENSION_IMAGE_QUALITY_CLASS->configureViewer($SUBSAMPLING_VIEW_CLASS)V",
            )
        }

        // Every large picture is drawn from tiles now, not from Fresco's
        // ARGB_8888 bitmap, so RGB_565 would leave banding in its gradients.
        DecodeRegionFingerprint.let {
            val index = it.instructionMatches.first().index
            val register = it.method.getInstruction<OneRegisterInstruction>(index).registerA

            it.method.replaceInstruction(
                index,
                "sget-object v$register, Landroid/graphics/Bitmap\$Config;->ARGB_8888:Landroid/graphics/Bitmap\$Config;",
            )
        }
    }
}
