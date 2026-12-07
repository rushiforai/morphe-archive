// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/KeepChatPopupsPatch.kt
package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NOTIF_CHANNEL_TYPE = "Landroid/app/NotificationChannel;"

@Suppress("unused")
val keepChatPopupsPatch = bytecodePatch(
    name = "Keep chat pop-ups",
    description = "Prevents Messenger from demoting the chat notification channel importance to silent and automatically restores pop-ups unless lowered manually. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.KEEP_CHAT_POPUPS)

        var keepTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (keepTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                val pts = m.parameterTypes.map { it.toString() }
                if (m.returnType == "Ljava/lang/String;" &&
                    pts.size == 6 &&
                    pts[0] == NOTIF_CHANNEL_TYPE &&
                    pts[1] == FB_USER_SESSION &&
                    pts[3] == "Ljava/lang/String;" &&
                    pts[4] == "I" &&
                    pts[5] == "Z" &&
                    "recreateChannel for updating channel importance" in m.stringConstants()
                ) {
                    keepTarget = cls.type to m.hookId()
                    break
                }
            }
        }
        val (keepCls, keepId) = keepTarget
            ?: throw PatchException("Messenger keepChatPopups: Could not find recreateChannel importance updater")

        val keepMethod = mutableClassDefBy(keepCls).methods.first { it.hookId() == keepId }
        if (keepMethod.localRegisterCount() < 2) {
            throw PatchException("Messenger keepChatPopups: recreateChannel needs >= 2 locals")
        }
        val chanReg = keepMethod.parameterRegister(0)
        val impReg = keepMethod.parameterRegister(4)
        keepMethod.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, v$chanReg
                move/from16 v1, v$impReg
                invoke-static {v0, v1}, $PRIVACY_SAFETY_CLASS->shouldKeepChatsChannel(Landroid/app/NotificationChannel;I)Z
                move-result v0
                if-eqz v0, :stock_keep_channel
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("stock_keep_channel", keepMethod.getInstruction(0)),
        )

        // Hook channel importance raiser (chats_channel_banner_state)
        var raiseTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (raiseTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.name != "run" || m.parameterTypes.isNotEmpty() || m.implementation == null) continue
                if ("chats_channel_banner_state" !in m.stringConstants()) continue
                val callsKeep = m.implementation!!.instructions.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == keepId
                }
                if (callsKeep) {
                    raiseTarget = cls.type to m.hookId()
                    break
                }
            }
        }
        var raiseHooked = false
        raiseTarget?.let { (raiseCls, raiseId) ->
            val m = mutableClassDefBy(raiseCls).methods.first { it.hookId() == raiseId }
            val code = m.implementation!!.instructions.toList()
            val keepCallIdx = code.indexOfFirst { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
                "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" == keepId
            }
            val getImpIdx = if (keepCallIdx > 0) {
                (keepCallIdx - 1 downTo 0).firstOrNull { idx ->
                    ((code[idx] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                        "$NOTIF_CHANNEL_TYPE->getImportance()I"
                } ?: -1
            } else -1
            if (getImpIdx > 2) {
                val ifLtIdx = (getImpIdx - 1 downTo maxOf(1, getImpIdx - 120)).firstOrNull { idx ->
                    code[idx].opcode == Opcode.IF_LT &&
                        code[idx - 1].opcode == Opcode.CONST_4 &&
                        (code[idx - 1] as NarrowLiteralInstruction).narrowLiteral == 3 &&
                        (code[idx] as TwoRegisterInstruction).registerB == (code[idx - 1] as OneRegisterInstruction).registerA
                }
                val chanRegRaise = code[getImpIdx].invokeRegisters().firstOrNull()
                if (ifLtIdx != null && chanRegRaise != null) {
                    // The register loaded with const/4 3 immediately before if-lt is dead right after if-lt
                    val deadScratch = (code[ifLtIdx - 1] as OneRegisterInstruction).registerA
                    if (deadScratch != chanRegRaise && deadScratch < 16) {
                        m.addInstructionsWithLabels(
                            ifLtIdx + 1,
                            """
                                invoke-static/range {v$chanRegRaise .. v$chanRegRaise}, $PRIVACY_SAFETY_CLASS->shouldRaiseChatsChannel(Landroid/app/NotificationChannel;)Z
                                move-result v$deadScratch
                                if-nez v$deadScratch, :raise_chat_channel
                            """.trimIndent(),
                            ExternalLabel("raise_chat_channel", m.getInstruction(getImpIdx)),
                        )
                        raiseHooked = true
                    }
                }
            }
        }
        if (!raiseHooked) {
            throw PatchException("Messenger keepChatPopups: Could not hook channel importance raiser block")
        }
    }
}
