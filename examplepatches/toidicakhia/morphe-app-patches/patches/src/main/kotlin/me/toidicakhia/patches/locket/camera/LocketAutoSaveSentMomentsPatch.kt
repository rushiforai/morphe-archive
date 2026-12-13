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
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Copies finished photo moments into DCIM/Locket after the stock
 * writers move them into place (storage writer main files and
 * draft-media outputs; thumbnails are skipped). Controlled by a
 * Locket Extra switch that defaults to off.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketAutoSaveSentMomentsPatch = bytecodePatch(
    name = "Auto-save sent moments",
    description = "Copies every photo moment you send into DCIM/Locket. " +
        "Controlled by a Locket Extra switch (off by default).",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markAutoSaveSentPatchApplied()V")
        }

        saveAfterMove(LocketUploadBitmapWriteFingerprint.matchSingle().method, "upload writer")
        saveAfterMove(LocketDraftMediaWriteFingerprint.matchSingle().method, "draft media writer")
    }
}

private fun saveAfterMove(mutable: MutableMethod, writerName: String) {
    val body = mutable.instructions.toList()
    val moveIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("Ljava/nio/file/Files;->move") == true
    } ?: throw PatchException("Could not locate the Files.move step in the $writerName.")
    // Files.move(Path source, Path target, ...) — target is the second
    // argument register (D in the 35c encoding).
    val targetRegister = (body[moveIndex] as FiveRegisterInstruction).registerD
    val resultIndex = (moveIndex + 1..minOf(body.lastIndex, moveIndex + 3))
        .firstOrNull { candidate -> body[candidate].opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("Could not locate the Files.move result in the $writerName.")
    mutable.addInstructions(
        resultIndex + 1,
        "invoke-static {v$targetRegister}, $SETTINGS->saveSentMomentPath(Ljava/nio/file/Path;)V"
    )
}
