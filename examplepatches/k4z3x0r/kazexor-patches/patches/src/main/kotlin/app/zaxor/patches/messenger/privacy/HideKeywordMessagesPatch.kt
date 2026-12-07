// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/HideKeywordMessagesPatch.kt
package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MESSAGING_NOTIFICATION = "Lcom/facebook/messaging/notify/type/MessagingNotification;"

@Suppress("unused")
val hideKeywordMessagesPatch = bytecodePatch(
    name = "Hide messages with chosen words",
    description = "Masks messages containing your chosen keywords as [hidden] locally and suppresses their notifications without deleting anything. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch, messageLogPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_KEYWORD_MESSAGES)
        var hooked = 0

        // 1) Discover BOTH row text interface (0-arg getter before "text=") and list wrapper interface
        var rowIfaceType: String? = null
        var listIfaceType: String? = null
        var textGetterName: String? = null
        classDefForEach { cls ->
            if (rowIfaceType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                val strs = m.stringConstants()
                if ("text=" !in strs || "message_id=" !in strs || "is_unsent=" !in strs) continue
                val textStrIdx = code.indexOfFirst { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "text="
                }
                if (textStrIdx <= 0) continue
                // Find the 0-arg INVOKE_INTERFACE returning String right before "text="
                val getterRef = (textStrIdx - 1 downTo maxOf(0, textStrIdx - 8)).mapNotNull { j ->
                    if (code[j].opcode != Opcode.INVOKE_INTERFACE) return@mapNotNull null
                    val ref = (code[j] as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                    if (ref.returnType == "Ljava/lang/String;" && ref.parameterTypes.isEmpty()) ref else null
                }.firstOrNull()
                if (getterRef != null) {
                    rowIfaceType = getterRef.definingClass
                    listIfaceType = m.parameterTypes.firstOrNull()?.toString()
                    textGetterName = getterRef.name
                    break
                }
            }
        }

        // Hook all concrete implementors of rowIfaceType (0-arg text getter) AND listIfaceType ((I)String delegators)
        val rIface = rowIfaceType
        val lIface = listIfaceType
        val gName = textGetterName
        var textHooks = 0
        if (rIface != null && gName != null) {
            val rowImpls = LinkedHashSet<Pair<String, String>>()
            classDefForEach { cls ->
                if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                val implsRow = rIface in cls.interfaces
                val implsList = lIface != null && lIface in cls.interfaces
                if (!implsRow && !implsList) return@classDefForEach
                for (m in cls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                    if (m.returnType != "Ljava/lang/String;") continue
                    val isDirectMatch = implsRow && m.name == gName && m.parameterTypes.isEmpty()
                    val delegatesToGetter = implsList &&
                        m.parameterTypes.map { it.toString() } == listOf("I") &&
                        m.implementation!!.instructions.any { ins ->
                            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                            ref != null && ref.name == gName && ref.definingClass == rIface
                        }
                    if (isDirectMatch || delegatesToGetter) {
                        rowImpls.add(cls.type to m.hookId())
                    }
                }
            }
            for ((clsType, methodId) in rowImpls) {
                val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
                val code = m.implementation!!.instructions.toList()
                val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
                for (retIdx in rets.sortedDescending()) {
                    val reg = (code[retIdx] as OneRegisterInstruction).registerA
                    m.replaceInstruction(
                        retIdx,
                        "invoke-static/range {v$reg .. v$reg}, $PRIVACY_SAFETY_CLASS->maskHiddenWords(Ljava/lang/String;)Ljava/lang/String;",
                    )
                    m.addInstructions(
                        retIdx + 1,
                        """
                            move-result-object v$reg
                            return-object v$reg
                        """.trimIndent(),
                    )
                }
                textHooks++
                hooked++
            }
        }
        if (textHooks == 0) {
            throw PatchException("Messenger hideKeywordMessages: Hooked 0 message row text getters")
        }

        // 2) Notification drop hook on (Notification, FbUserSession, MessagingNotification, String, I)Z
        var notifPoster: Pair<String, String>? = null
        classDefForEach { cls ->
            if (notifPoster != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "Z") continue
                val pts = m.parameterTypes.map { it.toString() }
                if (pts == listOf(
                        "Landroid/app/Notification;",
                        FB_USER_SESSION,
                        MESSAGING_NOTIFICATION,
                        "Ljava/lang/String;",
                        "I",
                    )
                ) {
                    notifPoster = cls.type to m.hookId()
                    break
                }
            }
        }
        notifPoster?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            if (m.localRegisterCount() >= 1) {
                val msgNotifParamIdx = if (AccessFlags.STATIC.isSet(m.accessFlags)) 2 else 3
                val notifReg = m.parameterRegister(msgNotifParamIdx)
                m.addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v0, v$notifReg
                        invoke-static {v0}, $PRIVACY_SAFETY_CLASS->shouldDropNotification(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :stock_post_notif
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("stock_post_notif", m.getInstruction(0)),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger hideKeywordMessages: Could not locate message text getter or notification poster")
        }
    }
}
