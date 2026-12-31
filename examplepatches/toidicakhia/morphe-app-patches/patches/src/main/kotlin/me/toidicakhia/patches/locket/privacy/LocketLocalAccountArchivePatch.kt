package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketDraftMediaWriteFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketUploadBitmapWriteFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.extractArgRegister
import me.toidicakhia.patches.locket.friends.locketFriendObservationPatch
import me.toidicakhia.patches.locket.history.locketHistoryBridgePatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val EXPORT = "Lme/toidicakhia/extension/locket/account/LocketLocalArchive;"

/** User-requested local account/friend/own-photo archive. No auth/session backup is produced. */
@Suppress("unused")
val locketLocalAccountArchivePatch = patch(
    name = "Local account archive",
    description = "Exports non-secret account and observed friend data plus available own photos to a local ZIP. " +
        "New completed captures can be retained separately; missing remote photos are explicitly listed.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch, locketHistoryBridgePatch, locketFriendObservationPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {p0}, $EXPORT->initialize(Landroid/content/Context;)V")
        archiveAfterCompletedMove(LocketUploadBitmapWriteFingerprint.matchSingle().method, "upload writer")
        archiveAfterCompletedMove(LocketDraftMediaWriteFingerprint.matchSingle().method, "draft writer")
    }
}

private fun archiveAfterCompletedMove(method: MutableMethod, source: String) {
    val instructions = method.instructions.toList()
    val move = instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference?.toString()?.contains("Ljava/nio/file/Files;->move") == true
    }
    if (move < 0) throw PatchException("Expected Files.move in local archive $source")
    val target = extractArgRegister(instructions[move], 1, "Local archive Files.move")
    val next = move + 1
    val insertion = if (next <= instructions.lastIndex && instructions[next].opcode == Opcode.MOVE_RESULT_OBJECT) {
        next + 1
    } else next
    method.addInstructions(insertion,
        "invoke-static/range {v$target .. v$target}, $EXPORT->archiveCapture(Ljava/nio/file/Path;)V")
}
