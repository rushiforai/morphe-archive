package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private object DirectInboxStateCtorFingerprint : Fingerprint(definingClass = "Lkg4;", name = "<init>",
    parameters = listOf("Ljava/util/List;", "Z", "Z", "Lhx3;", "Z"), returnType = "V")

// One row of the inbox list: a direct chat, a group, or a friend without a chat.
private object InboxRowFingerprint : Fingerprint(definingClass = "Lil6;", name = "f",
    parameters = List(4) { "Ljava/lang/Object;" }, returnType = "Ljava/lang/Object;")

private const val CLICKABLE = "Landroidx/compose/foundation/b;->c(" +
    "La5a;ZLjava/lang/String;Llad;Lkotlin/jvm/functions/Function0;I)La5a;"
private const val CHAT_PREVIEW =
    "Lme/toidicakhia/extension/locket/chat/LocketChatPreview;"

@Suppress("unused")
val locketChatPreviewPatch = patch(
    name = "Chat long-press preview",
    description = "Hold on a conversation in the Chat list to read its latest message in a popup without opening the chat or marking it as seen.",
    default = true,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketExtraMenuPatch, me.toidicakhia.patches.locket.friends.locketFriendInfoPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val ctor = DirectInboxStateCtorFingerprint.matchSingle().method
        val ctorRet = lastReturnVoidIndex(ctor, "Lkg4.<init>")
        ctor.addInstruction(ctorRet,
            "invoke-static/range {p1 .. p1}, $CHAT_PREVIEW->onInboxConversations(Ljava/lang/Object;)V")

        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(1,
            "invoke-static {}, Lme/toidicakhia/extension/locket/LocketSettings;->markChatPreviewPatchApplied()V")

        InboxRowFingerprint.matchSingle().method.addRowPreview()
    }
}

/** Replaces the row's click modifier with one that also has a long press, when the feature is on. */
internal fun MutableMethod.addRowPreview() {
    val insns = instructions.toList()
    val call = insns.indices.singleOrNull {
        (insns[it] as? ReferenceInstruction)?.reference?.toString() == CLICKABLE
    } ?: throw PatchException("Chat preview: expected one clickable inbox row.")
    val args = insns[call] as? RegisterRangeInstruction
    val result = insns.getOrNull(call + 1)
    if (args == null || args.registerCount != 6 || result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Chat preview: unexpected inbox row click call.")
    }
    val base = args.startRegister
    // The role argument (a constant null) sits right before the click action and is free after the call.
    val role = base + 3
    val modifier = (result as OneRegisterInstruction).registerA
    addInstructions(
        call + 2,
        """
            move-object/from16 v$role, v$base
            invoke-static/range {v$role .. v${role + 1}}, $CHAT_PREVIEW->row(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$role
            if-eqz v$role, :stock_row
            move-object/from16 v$modifier, v$role
            check-cast v$modifier, La5a;
            :stock_row
            nop
        """,
    )
}
