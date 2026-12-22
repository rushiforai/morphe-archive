package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val LOCKET_PRIVACY = "$LOCKET_EXT/privacy/LocketPrivacy;"

@Suppress("unused")
val locketRemoveWatermarkPatch = patch(
    name = "Remove share watermarks",
    description = "Removes the Locket watermark from shared photos and videos (configurable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("privacyPatchRegistered")

        val method = LocketShareComposerFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val scaledIndex = body.indexOfFirst { insn ->
            (insn as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Landroid/graphics/Bitmap;->createScaledBitmap(") == true
        }
        if (scaledIndex < 0) {
            throw PatchException("Could not locate watermark scaling call.")
        }
        val scaledMoveIndex = (scaledIndex + 1..minOf(body.lastIndex, scaledIndex + 3))
            .firstOrNull { body[it].opcode == Opcode.MOVE_RESULT_OBJECT }
            ?: throw PatchException("Could not locate scaled watermark bitmap register.")
        val watermarkReg = (body[scaledMoveIndex] as OneRegisterInstruction).registerA

        val drawIndex = (scaledIndex..minOf(body.lastIndex, scaledIndex + 80)).firstOrNull { idx ->
            val insn = body[idx]
            (insn as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V") == true &&
                (insn as? FiveRegisterInstruction)?.registerD == watermarkReg
        } ?: throw PatchException("Could not locate watermark draw call.")

        method.addInstructions(
            drawIndex,
            """
                invoke-static/range {v$watermarkReg .. v$watermarkReg}, $LOCKET_PRIVACY->applyShareWatermarkSetting(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                move-result-object v$watermarkReg
            """.trimIndent(),
        )
    }
}
