/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.patches.locket.debug

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.extractArgRegister
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val VIEWER = "Lme/toidicakhia/extension/locket/debug/LocketPhotoUploadSizeViewer;"
private const val PUT_FILE = "Luye;->h(Landroid/net/Uri;Ljye;)Ld6g;"

private object MomentImageUploadFingerprint : Fingerprint(
    definingClass = "Llk;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(string("/moments/thumbnails/")),
)

@Suppress("unused")
val locketPhotoUploadSizeViewerPatch = patch(
    name = "Photo Upload Size Viewer",
    description = "Shows the latest photo moment upload's file size and pixel dimensions in Locket Extra.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.DEBUG)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val method = MomentImageUploadFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val putFile = body.indices.singleOrNull {
            (body[it] as? ReferenceInstruction)?.reference?.toString() == PUT_FILE
        } ?: throw PatchException("Could not find the moment image upload call.")

        // The metadata reads use the queued moment, which also identifies video covers.
        val metadataRead = body.subList(0, putFile).lastOrNull {
            it.opcode == Opcode.IGET_OBJECT &&
                (it as? ReferenceInstruction)?.reference?.toString() == "Ly3e;->C:Lzib;"
        } as? TwoRegisterInstruction ?: throw PatchException("Could not find the queued moment register.")
        val uri = extractArgRegister(body[putFile], 1, "moment image putFile")
        val result = body.getOrNull(putFile + 1)
        if (result?.opcode != Opcode.MOVE_RESULT_OBJECT ||
            (result as OneRegisterInstruction).registerA in listOf(uri, metadataRead.registerB) ||
            uri > 15 || metadataRead.registerB > 15
        ) {
            throw PatchException("The moment image URI and queued moment must survive the upload call.")
        }
        // putFile entry hooks, including metadata stripping, have run by this point.
        method.addInstruction(
            putFile + 2,
            "invoke-static {v$uri, v${metadataRead.registerB}}, $VIEWER->onPhotoUpload(Landroid/net/Uri;Ljava/lang/Object;)V",
        )
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {}, $SETTINGS->markPhotoUploadSizeViewerPatchApplied()V",
        )
    }
}
