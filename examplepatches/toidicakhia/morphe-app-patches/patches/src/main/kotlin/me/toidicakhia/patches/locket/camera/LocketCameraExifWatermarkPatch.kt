/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketDraftMediaWriteFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val WATERMARK = "Lme/toidicakhia/extension/locket/camera/LocketExifWatermark;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketCameraExifWatermarkPatch = patch(
    name = "Camera EXIF watermark badge",
    description = "Burns a compact camera model, exposure and date badge from source JPEG EXIF into new photo drafts. Controlled in Locket Extra; off by default.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $SETTINGS->markCameraExifWatermarkPatchApplied()V",
        )
        addExifWatermarkToDraft(LocketDraftMediaWriteFingerprint.matchSingle().method)
    }
}

internal fun addExifWatermarkToDraft(method: MutableMethod) {
    val body = method.instructions.toList()
    val draftFileRead = body.indexOfFirst { instruction ->
        (instruction as? ReferenceInstruction)?.reference?.toString()
            ?.contains("Lsb9;->c:Ljava/io/File;") == true
    }
    if (draftFileRead < 0) throw PatchException("Could not locate the draft photo file read in the draft writer.")
    val draftFileRegister = (body[draftFileRead] as OneRegisterInstruction).registerA
    val scale = body.indexOfFirst { instruction ->
        (instruction as? ReferenceInstruction)?.reference?.toString()
            ?.contains("Landroid/graphics/Bitmap;->createScaledBitmap") == true
    }
    if (scale < draftFileRead) throw PatchException("Could not locate the scaled bitmap in the draft writer.")
    val result = (scale + 1..minOf(body.lastIndex, scale + 3))
        .firstOrNull { body[it].opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("Could not locate the scaled bitmap result in the draft writer.")
    val register = (body[result] as OneRegisterInstruction).registerA
    method.addInstructions(
        result + 1,
        """
            invoke-static/range {v$register .. v$register}, $WATERMARK->apply(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object v$register
        """.trimIndent(),
    )
    // Read the source EXIF right where the draft file is loaded: the compiler reuses the draft
    // parameter's register later in the method, so p1 is null again by the scaled-bitmap point.
    method.addInstructions(
        draftFileRead + 1,
        "invoke-static/range {v$draftFileRegister .. v$draftFileRegister}, $WATERMARK->rememberSource(Ljava/lang/Object;)V",
    )
}
