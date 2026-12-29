package app.vibegram.patches.chats

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.vibegram.patches.settings.vibeGramSettingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Keeps deleted messages (both remote and self-deleted) in non-secret chats
 * and marks them with a native-themed trash indicator inside the message bubble.
 * Default toggle state is OFF (false). Secret Chats (negative message IDs) stay unaffected.
 *
 * Verified against Telegram Android org.telegram.messenger 13.4.6 (build 74211):
 * - Lx87;->Y3(ArrayList, ArrayList, ArrayList, Z, I)Z (MessagesController.processUpdateArray)
 * - Lx87;->Z(...)V (MessagesController.deleteMessages — strips already-deleted IDs before RPC)
 * - Lnb7;->R0(I, I, J, ArrayList, Z)ArrayList (MessagesStorage.markMessagesAsDeletedInternal)
 * - Lf92;->X2(Ls07;)V (ChatMessageCell.measureTime)
 */
@Suppress("unused")
val antiDeletePatch = patch(
    name = "Anti-Delete",
    description = "Optionally keep deleted messages in non-secret chats and mark them with a trash icon.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Telegram Android",
            packageName = "org.telegram.messenger",
            targets = listOf(AppTarget(version = "13.4.6"))
        )
    )

    dependsOn(vibeGramSettingsPatch)

    execute {
        val appCreateMatch = antiDeleteAppOnCreateFingerprint.matchAll(1..1).single()
        val initIndex = appCreateMatch.instructionMatches.first().index + 1
        appCreateMatch.method.addInstructions(
            initIndex,
            """
                invoke-static {p0}, LVibeGramAntiDelete;->init(Landroid/content/Context;)V
            """
        )

        val processUpdatesMatch = processUpdateArrayFingerprint.matchAll(1..1).single()
        processUpdatesMatch.method.addInstructions(
            0,
            """
                move-object/from16 v0, p1
                invoke-static {v0}, LVibeGramAntiDelete;->filterIncomingUpdates(Ljava/util/ArrayList;)V
            """
        )

        val markDeletedMatch = markMessagesAsDeletedFingerprint.matchAll(1..1).single()
        markDeletedMatch.method.addInstructions(
            0,
            """
                move/from16 v0, p1
                move-wide/from16 v1, p3
                move-object/from16 v3, p5
                invoke-static {v0, v1, v2, v3}, LVibeGramAntiDelete;->shouldSkipLocalDelete(IJLjava/util/ArrayList;)Z
                move-result v0
                if-eqz v0, :vg_ad_continue_delete
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                return-object v0
                :vg_ad_continue_delete
            """
        )

        val measureTimeMatch = measureTimeFingerprint.matchAll(1..1).single()
        val returnIndices = measureTimeMatch.method.implementation!!.instructions
            .mapIndexedNotNull { index, insn ->
                if (insn.opcode == Opcode.RETURN_VOID) index else null
            }
            .sortedDescending()
        check(returnIndices.isNotEmpty()) { "No return-void found in Lf92;->X2(Ls07;)V" }
        for (retIdx in returnIndices) {
            measureTimeMatch.method.addInstructions(
                retIdx,
                """
                    move-object/from16 v0, p0
                    move-object/from16 v1, p1
                    invoke-static {v0, v1}, LVibeGramAntiDelete;->decorateTimeString(Ljava/lang/Object;Ljava/lang/Object;)V
                """
            )
        }

        // Strip already-preserved 🗑 message IDs before Telegram serializes/sends
        // TL_channels_deleteMessages or TL_messages_deleteMessages to prevent MESSAGE_ID_INVALID.
        val serverDeleteMatch = serverDeleteMessagesFingerprint.matchAll(1..1).single()
        val zInsns = serverDeleteMatch.method.implementation!!.instructions
        val chPutIdx = zInsns.indexOfLast { insn ->
            insn.opcode == Opcode.IPUT_OBJECT && insn is ReferenceInstruction && insn is TwoRegisterInstruction &&
                (insn.reference as? FieldReference)?.let {
                    it.definingClass == "Lorg/telegram/tgnet/TLRPC\$TL_channels_deleteMessages;" &&
                        it.name == "channel"
                } == true
        }
        val msgPutIdx = zInsns.indexOfLast { insn ->
            insn.opcode == Opcode.IPUT_BOOLEAN && insn is ReferenceInstruction && insn is TwoRegisterInstruction &&
                (insn.reference as? FieldReference)?.let {
                    it.definingClass == "Lorg/telegram/tgnet/TLRPC\$TL_messages_deleteMessages;" &&
                        it.name == "revoke"
                } == true
        }
        require(chPutIdx >= 0 && msgPutIdx >= 0) {
            "Expected TL_channels_deleteMessages.channel and TL_messages_deleteMessages.revoke writes in Lx87.Z"
        }
        // Insert in descending index order so earlier indices stay valid.
        val hooks = listOf(
            chPutIdx to "prepareServerDeleteChannel" to "vg_ad_send_ch",
            msgPutIdx to "prepareServerDeleteMessages" to "vg_ad_send_msg"
        ).sortedByDescending { it.first.first }
        for ((pair, label) in hooks) {
            val (putIdx, helper) = pair
            val objReg = (zInsns[putIdx] as TwoRegisterInstruction).registerB
            serverDeleteMatch.method.addInstructions(
                putIdx + 1,
                """
                    invoke-static/range {v$objReg .. v$objReg}, LVibeGramAntiDelete;->$helper(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :$label
                    return-void
                    :$label
                """
            )
        }
    }
}

private val antiDeleteAppOnCreateFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Application;",
            name = "onCreate",
            parameters = emptyList(),
            returnType = "V"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lorg/telegram/messenger/a;" &&
            method.name == "onCreate" &&
            method.parameterTypes.isEmpty() &&
            method.returnType == "V"
    }
)

private val processUpdateArrayFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lorg/telegram/tgnet/tl/TL_update\$TL_updateDeleteMessages;",
            name = "messages",
            type = "Ljava/util/ArrayList;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lx87;" &&
            method.name == "Y3" &&
            method.parameterTypes.size == 5 &&
            method.returnType == "Z"
    }
)

private val markMessagesAsDeletedFingerprint = Fingerprint(
    filters = listOf(
        string("DELETE FROM messages_v2 WHERE mid IN(")
    ),
    custom = { method, classDef ->
        classDef.type == "Lnb7;" &&
            method.name == "R0" &&
            method.parameterTypes.size == 5 &&
            method.returnType == "Ljava/util/ArrayList;"
    }
)

private val measureTimeFingerprint = Fingerprint(
    filters = listOf(
        string("ImportedMessage"),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "Lf92;",
            name = "T9",
            type = "Ljava/lang/CharSequence;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lf92;" &&
            method.name == "X2" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Ls07;" &&
            method.returnType == "V"
    }
)

private val serverDeleteMessagesFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_channels_deleteMessages;",
            name = "channel",
            type = "Lorg/telegram/tgnet/TLRPC\$InputChannel;"
        ),
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_deleteMessages;",
            name = "revoke",
            type = "Z"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lx87;" &&
            method.name == "Z" &&
            method.parameterTypes.size == 12 &&
            method.returnType == "V"
    }
)
