package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_CHAT_ROOM_STATE
import app.ayufa.patches.twitch.shared.addCheckedInstructions
import app.ayufa.patches.twitch.shared.argumentParam
import app.ayufa.patches.twitch.shared.registerName
import app.ayufa.patches.twitch.shared.thisParam
import app.ayufa.patches.twitch.shared.thisRegister
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object ChatViewDelegateRoomStateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("L", "Landroid/view/View;", "Z", "L", "L"),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "chat_message_input_view_container"),
        resourceLiteral(ResourceType.ID, "chat_header_container"),
        resourceLiteral(ResourceType.ID, "chat_main_content"),
    ),
)

internal object ChatRestrictionLabelRoomStateFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "chat_input_label_login"),
        methodCall(definingClass = "Landroid/content/Context;", name = "getString"),
        resourceLiteral(ResourceType.STRING, "chat_input_label_emote"),
    ),
)

internal object IrcEventComponentsRoomStateFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("IrcEventComponents(messageTags=", ", command="),
)

internal object IrcEventParserRoomStateFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("L", "L", "L", "L", "Z"),
    strings = listOf("target-user-id", "target-msg-id", " but no target-msg-id in tags found"),
)

@Suppress("unused")
val chatRoomStatePatch = bytecodePatch(
    name = "Chat restriction notices",
    description = "Shows a chat-native notice above the chat input with the active channel restrictions (followers-only, subscribers-only, emote-only, unique chat, slow mode), an info button with setting details, and longer display before auto-hiding.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // Show chat room-state notice (unique chat / 重複コメント禁止, slow mode, followers-only, etc.)
        // briefly on stream open, attached above the chat input bar, with a tappable info button.
        val chatDelegateInit = ChatViewDelegateRoomStateFingerprint.method
        val chatRootParam = chatDelegateInit.argumentParam(1)
        chatDelegateInit.addCheckedInstructions(
            0,
            "invoke-static/range { $chatRootParam .. $chatRootParam }, $TWITCH_CHAT_ROOM_STATE->attach(Landroid/view/View;)V",
        )

        val restrictionMethod = ChatRestrictionLabelRoomStateFingerprint.method
        val restrictionSelfReg = restrictionMethod.thisRegister()
        val restrictionSelf = restrictionMethod.thisParam()
        val restrictionInsts = restrictionMethod.implementation!!.instructions.toList()
        val restrictionThisOverwritten = restrictionInsts.any { inst ->
            inst !is FiveRegisterInstruction &&
                inst !is RegisterRangeInstruction &&
                (inst as? OneRegisterInstruction)?.registerA == restrictionSelfReg
        }
        if (!restrictionThisOverwritten) {
            restrictionInsts.indices.filter { restrictionInsts[it].opcode == Opcode.RETURN_VOID }
                .sortedDescending()
                .forEach { retIndex ->
                    restrictionMethod.addCheckedInstructions(
                        retIndex,
                        "invoke-static/range { $restrictionSelf .. $restrictionSelf }, " +
                            "$TWITCH_CHAT_ROOM_STATE->onRestrictionRendered(Ljava/lang/Object;)V",
                    )
                }
        }

        // Hook parsed IRC components (IrcEventComponents) so ROOMSTATE (@r9k=1;slow=...;followers-only=...)
        // is captured on every live stream open and mid-stream mode change, even when Native Twitch omits
        // a permanent banner for non-blocking room modes like Unique Chat.
        val componentsClass = IrcEventComponentsRoomStateFingerprint.classDef
        val componentsInit = mutableClassDefBy(componentsClass.type).methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Ljava/util/Map;"
        } ?: throw PatchException("Twitch: could not locate IrcEventComponents constructor")
        val tagsParam = componentsInit.argumentParam(0)
        componentsInit.addCheckedInstructions(
            0,
            "invoke-static/range { $tagsParam .. $tagsParam }, $TWITCH_CHAT_ROOM_STATE->onIrcTags(Ljava/util/Map;)V",
        )

        val compThisReg = componentsInit.thisRegister()
        val compThisParam = componentsInit.thisParam()
        val initInsts = componentsInit.implementation!!.instructions.toList()
        val thisOverwritten = initInsts.any { inst ->
            inst !is FiveRegisterInstruction &&
                inst !is RegisterRangeInstruction &&
                (inst as? OneRegisterInstruction)?.registerA == compThisReg
        }
        if (!thisOverwritten) {
            initInsts.indices.filter { initInsts[it].opcode == Opcode.RETURN_VOID }
                .sortedDescending()
                .forEach { retIdx ->
                    componentsInit.addCheckedInstructions(
                        retIdx,
                        "invoke-static/range { $compThisParam .. $compThisParam }, " +
                            "$TWITCH_CHAT_ROOM_STATE->onIrcComponents(Ljava/lang/Object;)V",
                    )
                }
        }

        val parserMethod = IrcEventParserRoomStateFingerprint.method
        val parserCompParam = parserMethod.argumentParam(0)
        parserMethod.addCheckedInstructions(
            0,
            "invoke-static/range { $parserCompParam .. $parserCompParam }, " +
                "$TWITCH_CHAT_ROOM_STATE->onIrcComponents(Ljava/lang/Object;)V",
        )
    }
}
