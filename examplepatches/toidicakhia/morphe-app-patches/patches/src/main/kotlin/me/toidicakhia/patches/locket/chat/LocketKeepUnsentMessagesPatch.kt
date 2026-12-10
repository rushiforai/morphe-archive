package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

/**
 * The direct-message mapper (`l45.d`) stamps a message as deleted when the
 * server record's `deleted_moment` flag is true: the UI model gets the
 * deleted flag and drops the thumbnail, so the chat shows the blurred
 * "unsent" card instead of the text. Comparing the flag against
 * `Boolean.FALSE` instead never matches, so the cached text and thumbnail
 * stay attached to the message.
 *
 * <p>Group messages arrive as ledger commands applied by `so6`: its
 * `messageDeleted` branch loads the stored message, stamps `deletedAt`
 * and writes it back (or creates a tombstone). Zeroing the branch's
 * `instanceof` result skips that update entirely, so the cached group
 * message keeps its text. The sender's own client still unsends locally,
 * so this only preserves the copy on the receiving device.
 */
@Suppress("unused")
val locketKeepUnsentMessagesPatch = bytecodePatch(
    name = "Keep unsent messages",
    description = "Keeps the cached text of a chat message after the sender " +
        "unsends it. The sender still sees the message removed.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)

    execute {
        val method = LocketDirectMessageMapperFingerprint.matchSingle().method
        val implementation = method.implementation
            ?: throw PatchException("Direct-message mapper has no mutable implementation.")
        val body = implementation.instructions.toList()

        val trueSites = body.indices.filter { index ->
            body[index].opcode == Opcode.SGET_OBJECT &&
                (body[index] as? ReferenceInstruction)
                    ?.reference
                    ?.toString()
                    ?.contains("Ljava/lang/Boolean;->TRUE") == true
        }
        if (trueSites.size != 2) {
            throw PatchException(
                "Expected 2 Boolean.TRUE reads in the direct-message mapper, " +
                    "found ${trueSites.size}."
            )
        }

        val falseReference = ImmutableFieldReference(
            "Ljava/lang/Boolean;",
            "FALSE",
            "Ljava/lang/Boolean;"
        )
        for (index in trueSites) {
            val register = (body[index] as OneRegisterInstruction).registerA
            implementation.replaceInstruction(
                index,
                BuilderInstruction21c(Opcode.SGET_OBJECT, register, falseReference)
            )
        }

        // Group side: skip the messageDeleted branch in the ledger applier
        // by zeroing its instanceof result before the branch test.
        val applier = LocketGroupUpdateApplierFingerprint.matchSingle().method
        val applierImplementation = applier.implementation
            ?: throw PatchException("Group update applier has no mutable implementation.")
        val applierBody = applierImplementation.instructions.toList()

        val deletedSites = applierBody.indices.filter { index ->
            applierBody[index].opcode == Opcode.INSTANCE_OF &&
                (applierBody[index] as? ReferenceInstruction)
                    ?.reference
                    ?.toString()
                    ?.contains("Lph6;") == true
        }
        if (deletedSites.size != 1) {
            throw PatchException(
                "Expected 1 group messageDeleted branch in so6.invokeSuspend, " +
                    "found ${deletedSites.size}."
            )
        }
        val branchIndex = deletedSites.single()
        val resultRegister = (applierBody[branchIndex] as OneRegisterInstruction).registerA
        applier.addInstruction(branchIndex + 1, "const/4 v$resultRegister, 0x0")
    }
}
