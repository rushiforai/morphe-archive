/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Camera Styles: film looks graded into captures, fisheye preview warp.

package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val FILM_STYLE = "Lme/toidicakhia/extension/locket/camera/LocketFilmStyle;"
private const val PREVIEW_WARP = "Lme/toidicakhia/extension/locket/camera/LocketPreviewWarp;"

@Suppress("unused")
val locketCameraFilmStylePatch = bytecodePatch(
    name = "[Indev] Camera Styles",
    description = "[Indev] Adds film, digital, instant and specialty camera effects (including a " +
        "live Fisheye preview warp), picked from the small button in the preview's " +
        "bottom-left corner or Locket Extra. Preview framing on front/rear cameras " +
        "still needs on-device verification.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markCameraFilmStylePatchApplied()V")
        }

        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            // Range form: p0 is v16 in MainActivity.onCreate (.locals 16) in 2.5.1.
            addInstruction(1, "invoke-static/range {p0 .. p0}, $FILM_STYLE->applyPreviewTint(Landroid/app/Activity;)V")
        }

        gradeScaledBitmapResult(
            LocketUploadBitmapWriteFingerprint.matchSingle().method, "upload writer"
        )
        gradeScaledBitmapResult(
            LocketDraftMediaWriteFingerprint.matchSingle().method, "draft media writer"
        )

        wrapPreviewSurfaceProvider(
            LocketPreviewProviderFetchFingerprint.matchSingle().method
        )
    }
}

private fun wrapPreviewSurfaceProvider(mutable: MutableMethod) {
    val body = mutable.instructions.toList()
    val fetchIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("getSurfaceProvider") == true
    } ?: throw PatchException("Could not locate the preview provider fetch.")
    val moveIndex = (fetchIndex + 1..minOf(body.lastIndex, fetchIndex + 3))
        .firstOrNull { candidate -> body[candidate].opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("Could not locate the preview provider result.")
    val previewRegister = (body[fetchIndex] as? FiveRegisterInstruction)?.registerC
        ?: throw PatchException("Could not locate the PreviewView register.")
    val providerRegister = (body[moveIndex] as OneRegisterInstruction).registerA
    val providerType = ((body[fetchIndex] as ReferenceInstruction).reference as MethodReference).returnType
    mutable.addInstructions(
        moveIndex + 1,
        """
            invoke-static {v$previewRegister, v$providerRegister}, $PREVIEW_WARP->wrapPreviewSurfaceProvider(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$providerRegister
            check-cast v$providerRegister, $providerType
        """.trimIndent()
    )
}

private fun gradeScaledBitmapResult(
    mutable: MutableMethod,
    writerName: String,
) {
    val body = mutable.instructions.toList()
    val scaleIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("Landroid/graphics/Bitmap;->createScaledBitmap") == true
    } ?: throw PatchException("Could not locate the scaled-bitmap step in the $writerName.")
    val moveIndex = (scaleIndex + 1..minOf(body.lastIndex, scaleIndex + 3))
        .firstOrNull { candidate -> body[candidate].opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("Could not locate the scaled-bitmap result in the $writerName.")
    val register = (body[moveIndex] as OneRegisterInstruction).registerA
    mutable.addInstructions(
        moveIndex + 1,
        """
            invoke-static/range {v$register .. v$register}, $SETTINGS->applyCameraFilmStyle(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object v$register
        """.trimIndent()
    )
}
