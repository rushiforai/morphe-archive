package app.nelsonator.patches.twitter.layout.video

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.nelsonator.patches.shared.Constants.COMPATIBILITY_X
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val disableImmersiveVideoZoomPatch = bytecodePatch(
    name = "Disable immersive video auto-zoom",
    description = "Shows portrait videos in the full-screen viewer fitted to the screen " +
        "instead of automatically zooming in and cropping the edges. Pinch to zoom is unaffected.",
    default = true
) {
    compatibleWith(COMPATIBILITY_X)

    execute {
        ImmersiveVideoScaleModeFingerprint.method.apply {
            // The scale-mode enum is obfuscated; its constant names (Zoom, Fill, FixedWidth, Fit) are not.
            val scaleModeType = instructions.firstNotNullOfOrNull { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
                    ?.takeIf { instruction.opcode == Opcode.SGET_OBJECT && it.name == "Fit" }
                    ?.definingClass
            } ?: throw PatchException("Fit scale mode not referenced in ${this}")

            if (returnType == scaleModeType) {
                // 12.43.0 shape: the method returns the scale mode itself.
                addInstructions(
                    0,
                    """
                        sget-object v0, $scaleModeType->Fit:$scaleModeType
                        return-object v0
                    """
                )
                return@apply
            }

            // 12.46.1+ shape: the method returns a cover holder (bottomInset, scaleMode, topInset).
            // Reuse the holder constructor it already calls, with zero insets as it does for non-Zoom modes.
            val constructsHolder = instructions.any { instruction ->
                instruction.opcode == Opcode.NEW_INSTANCE &&
                    ((instruction as ReferenceInstruction).reference as TypeReference).type == returnType
            }
            val callsHolderConstructor = instructions.any { instruction ->
                instruction.opcode == Opcode.INVOKE_DIRECT &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == returnType &&
                            it.name == "<init>" &&
                            it.parameterTypes.map(CharSequence::toString) == listOf("I", scaleModeType, "I")
                    }
            }
            if (!constructsHolder || !callsHolderConstructor) {
                throw PatchException("Unexpected method shape: no $returnType(I, $scaleModeType, I) in ${this}")
            }

            addInstructions(
                0,
                """
                    sget-object v0, $scaleModeType->Fit:$scaleModeType
                    new-instance v1, $returnType
                    const/4 v2, 0x0
                    invoke-direct { v1, v2, v0, v2 }, $returnType-><init>(I${scaleModeType}I)V
                    return-object v1
                """
            )
        }
    }
}
