// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/NotifyRestrictedChatsPatch.kt
package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_SUMMARY_TYPE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val notifyRestrictedChatsPatch = bytecodePatch(
    name = "Notify for restricted chats",
    description = "Delivers notifications for restricted contacts while keeping your active status and read receipts hidden from them. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.NOTIFY_RESTRICTED_CHATS)

        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.name != "invokeSuspend" || m.implementation == null) continue
                val strs = m.stringConstants()
                if ("thread_summary_fetch_failed" in strs && "sender_user_fetch_failed" in strs) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger notifyRestrictedChats: Missing MsysNotificationParser.invokeSuspend")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val folderReads = code.indices.mapNotNull { idx ->
            val ins = code[idx]
            if (ins.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            val field = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
            if (field.definingClass != THREAD_SUMMARY_TYPE) return@mapNotNull null
            val enumCls = classDefByOrNull(field.type) ?: return@mapNotNull null
            if (enumCls.superclass != "Ljava/lang/Enum;") return@mapNotNull null
            val clinitStrs = enumCls.methods.firstOrNull { it.name == "<clinit>" }?.stringConstants().orEmpty()
            if ("RESTRICTED" in clinitStrs && "INBOX" in clinitStrs) idx to field.type else null
        }
        if (folderReads.isEmpty()) {
            throw PatchException("Messenger notifyRestrictedChats: Could not locate ThreadSummary folder enum read")
        }
        for ((idx, enumType) in folderReads.sortedByDescending { it.first }) {
            val destReg = (code[idx] as TwoRegisterInstruction).registerA
            m.addInstructions(
                idx + 1,
                """
                    invoke-static/range {v$destReg .. v$destReg}, $PRIVACY_SAFETY_CLASS->remapNotificationFolder(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$destReg
                    check-cast v$destReg, $enumType
                """.trimIndent(),
            )
        }
    }
}
