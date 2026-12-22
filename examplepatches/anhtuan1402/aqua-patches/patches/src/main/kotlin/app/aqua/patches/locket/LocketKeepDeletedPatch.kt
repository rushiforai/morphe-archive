package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val locketKeepDeletedPatch = patch(
    name = "Keep deleted Lockets",
    description = "Prevents Locket from purging deleted moments from your local History cache.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("privacyPatchRegistered")

        val method = LocketDeletedMomentsQueryFingerprint.matchSingle().method
        val impl = method.implementation
            ?: throw PatchException("Deleted-moments query has no mutable implementation.")
        val body = impl.instructions.toList()
        val stringSites = body.indices.filter { idx ->
            ((body[idx] as? ReferenceInstruction)?.reference as? StringReference)
                ?.string == "deleted_moments"
        }
        if (stringSites.size != 1) {
            throw PatchException("Expected 1 deleted_moments query, found ${stringSites.size}.")
        }
        val addIndex = (stringSites.single() + 1..body.lastIndex).firstOrNull { idx ->
            (body[idx] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Ljava/util/Collection;->add") == true
        } ?: throw PatchException("Could not locate deleted-moment id insertion.")

        val getter = body.getOrNull(addIndex - 2) as? ReferenceInstruction
            ?: throw PatchException("Unexpected deleted-moment id loop shape.")
        if (!getter.reference.toString().contains("Lzl4;->f()Ljava/lang/String;") ||
            body[addIndex - 1].opcode != Opcode.MOVE_RESULT_OBJECT
        ) {
            throw PatchException("Unexpected deleted-moment id loop shape.")
        }
        impl.removeInstruction(addIndex)
        impl.removeInstruction(addIndex - 1)
        impl.removeInstruction(addIndex - 2)
    }
}
