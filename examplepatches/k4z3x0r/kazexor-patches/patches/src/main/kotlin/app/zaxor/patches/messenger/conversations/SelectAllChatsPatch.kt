// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/SelectAllChatsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Select all chats button in inbox multi-select toolbar

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.INBOX_CHAT_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val BULK_CONFIG =
    "Lcom/facebook/messaging/threadlist/multiselect/broadcast/MultiSelectBroadcastReceiver\$BulkActionsConfig;"

@Suppress("unused")
val selectAllChatsPatch = bytecodePatch(
    name = "Select all chats in multi-select",
    description = "Adds Select All / Unselect All support inside Messenger's inbox multi-select bulk actions bar. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SELECT_ALL_CHATS)
        var barTarget: Pair<String, String>? = null
        var hasStateBroadcast = false

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasBulkField = cls.instanceFields.any { it.type == BULK_CONFIG }
            for (m in cls.methods) {
                if (m.implementation == null) continue
                val strs = m.stringConstants()
                if (!hasStateBroadcast && "INBOX_MULTI_SELECT_THREAD_SELECTED" in strs) {
                    hasStateBroadcast = true
                }
                if (barTarget == null && hasBulkField &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "Ljava/util/List;" &&
                    "BulkArchiveThreadsButton" in strs
                ) {
                    barTarget = cls.type to m.hookId()
                }
            }
        }

        val (clsType, methodId) = barTarget
            ?: throw PatchException("Messenger selectAllChats: Could not locate BulkActionsConfig multi-select bar")
        if (!hasStateBroadcast) {
            throw PatchException("Messenger selectAllChats: Missing INBOX_MULTI_SELECT_THREAD_SELECTED state broadcast")
        }

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val retIdx = code.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (retIdx < 0) {
            throw PatchException("Messenger selectAllChats: Missing return-object in multi-select bar builder")
        }
        val retReg = (code[retIdx] as com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction).registerA
        m.addInstruction(
            retIdx,
            "invoke-static/range {v$retReg .. v$retReg}, $INBOX_CHAT_CLASS->onMultiSelectBarBuilt(Ljava/util/List;)V",
        )
    }
}
