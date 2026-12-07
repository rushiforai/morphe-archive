// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/MessageLogPatch.kt
// Kotlin / Morphe Patcher 2.7 / Local Message Log capturing incoming messages (including muted chats)

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.MESSAGE_LOG_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.MESSAGE_TYPE
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.SECRET_STRING_TYPE
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_KEY_TYPE
import app.zaxor.patches.messenger.shared.MessengerConstants.THREAD_SUMMARY_TYPE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val NEW_MESSAGE_NOTIFICATION = "Lcom/facebook/messaging/notify/type/NewMessageNotification;"
private const val MESSENGER_ACCOUNT_TYPE = "Lcom/facebook/messaging/accountswitch/model/MessengerAccountType;"
private const val MESSENGER_BROWSER_LAUNCHER = "Lcom/facebook/messaging/browser/util/MessengerBrowserLauncher;"
private const val MESSAGES_NOTIFICATION_MANAGER = "Lcom/facebook/messaging/notify/client/MessagesNotificationManager;"
private const val UNSEND_RETRACTION = "messenger_android_unsend_notificaiton_retraction"
private const val JSON_PUT = "Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;"

@Suppress("unused")
val messageLogPatch = bytecodePatch(
    name = "Message log",
    description = "Captures incoming messages (including muted chats) locally inside app-private storage with searchable viewer & unsent badges inside Messenger X0R. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.MESSAGE_LOG)

        val messageCls = classDefByOrNull(MESSAGE_TYPE)
            ?: throw PatchException("Messenger messageLog: Missing $MESSAGE_TYPE")
        val secretCls = classDefByOrNull(SECRET_STRING_TYPE)
            ?: throw PatchException("Messenger messageLog: Missing $SECRET_STRING_TYPE")
        val notifCls = classDefByOrNull(NEW_MESSAGE_NOTIFICATION)
            ?: throw PatchException("Messenger messageLog: Missing $NEW_MESSAGE_NOTIFICATION")

        val ctor = notifCls.methods.singleOrNull {
            it.name == "<init>" && it.returnType == "V" && it.parameterTypes.size >= 3 &&
                it.parameterTypes[0].toString() == MESSENGER_ACCOUNT_TYPE &&
                it.parameterTypes[1].toString() == MESSAGE_TYPE &&
                it.parameterTypes[2].toString() == THREAD_SUMMARY_TYPE &&
                it.implementation != null
        } ?: throw PatchException("Messenger messageLog: Missing NewMessageNotification constructor")

        // Resolve Message->SecretString body field
        val bodyField = messageCls.methods
            .filter { it.returnType == SECRET_STRING_TYPE && "text" in it.stringConstants() }
            .flatMap { m ->
                m.implementation?.instructions?.filter { it.opcode == Opcode.IGET_OBJECT }
                    ?.mapNotNull { ((it as ReferenceInstruction).reference as? FieldReference) }
                    ?.filter { it.definingClass == MESSAGE_TYPE && it.type == SECRET_STRING_TYPE }
                    ?.map { "${it.definingClass}->${it.name}:${it.type}" }
                    .orEmpty()
            }.distinct().singleOrNull()
            ?: throw PatchException("Messenger messageLog: Could not resolve Message body SecretString field")

        // Resolve SecretString->String plaintext field
        val secretCtor = secretCls.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") &&
                it.implementation != null
        } ?: throw PatchException("Messenger messageLog: Missing SecretString(String) constructor")
        val argReg = secretCtor.implementation!!.registerCount - 1
        val secretField = secretCtor.implementation!!.instructions.mapNotNull { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapNotNull null
            val src = (ins as? TwoRegisterInstruction)?.registerA
            if (ref.definingClass == SECRET_STRING_TYPE && ref.type == "Ljava/lang/String;" && src == argReg) {
                "${ref.definingClass}->${ref.name}:${ref.type}"
            } else null
        }.distinct().singleOrNull()
            ?: throw PatchException("Messenger messageLog: Could not resolve SecretString plaintext field")

        // Resolve Message->ThreadKey field read by NewMessageNotification.<init>
        val threadKeyField = ctor.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { ((it as ReferenceInstruction).reference as? FieldReference) }
            .filter { it.definingClass == MESSAGE_TYPE && it.type == THREAD_KEY_TYPE }
            .map { "${it.definingClass}->${it.name}:${it.type}" }
            .distinct().singleOrNull()
            ?: throw PatchException("Messenger messageLog: Could not resolve Message ThreadKey field")

        // Resolve Message->messageId field from MessengerBrowserLauncher JSON put("message_id", msg.id)
        val browserCls = classDefByOrNull(MESSENGER_BROWSER_LAUNCHER)
        val messageIdField = browserCls?.methods?.flatMap { method ->
            val code = method.implementation?.instructions?.toList().orEmpty()
            (0 until (code.size - 2).coerceAtLeast(0)).mapNotNull { at ->
                val key = code[at]
                if ((key.opcode != Opcode.CONST_STRING && key.opcode != Opcode.CONST_STRING_JUMBO) ||
                    ((key as ReferenceInstruction).reference as? StringReference)?.string != "message_id"
                ) return@mapNotNull null
                val read = code[at + 1]
                val field = (read as? ReferenceInstruction)?.reference as? FieldReference
                if (read.opcode != Opcode.IGET_OBJECT || field == null || field.definingClass != MESSAGE_TYPE ||
                    field.type != "Ljava/lang/String;"
                ) return@mapNotNull null
                val put = code[at + 2] as? FiveRegisterInstruction ?: return@mapNotNull null
                if (code[at + 2].opcode == Opcode.INVOKE_VIRTUAL &&
                    ((put as ReferenceInstruction).reference as? MethodReference)?.toString() == JSON_PUT &&
                    put.registerCount == 3 &&
                    put.registerD == (key as OneRegisterInstruction).registerA &&
                    put.registerE == (read as TwoRegisterInstruction).registerA
                ) {
                    "${field.definingClass}->${field.name}:${field.type}"
                } else null
            }
        }?.distinct()?.singleOrNull()

        // Resolve static isUnsent(Message)Z helper if available
        val unsentHelper = findStaticUnsentCheck()

        val mutableCtor = mutableClassDefBy(notifCls).methods.first { it.hookId() == ctor.hookId() }
        if (mutableCtor.localRegisterCount() < 2) {
            throw PatchException("Messenger messageLog: NewMessageNotification.<init> needs >= 2 locals")
        }

        val unsentGuard = if (unsentHelper != null) {
            """
                invoke-static {v1}, $unsentHelper
                move-result v0
                if-nez v0, :stock_notif_ctor
            """.trimIndent()
        } else ""

        val stageIdBlock = if (messageIdField != null) {
            """
                iget-object v0, v1, $messageIdField
                invoke-static {v0}, $MESSAGE_LOG_CLASS->stageMessageId(Ljava/lang/String;)V
            """.trimIndent()
        } else ""

        mutableCtor.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $RUNTIME_CLASS->isMessageLogActive()Z
                move-result v0
                if-eqz v0, :stock_notif_ctor
                move-object/from16 v1, p2
                if-eqz v1, :stock_notif_ctor
                $unsentGuard
                $stageIdBlock
                iget-object v0, v1, $bodyField
                if-eqz v0, :msg_null_body
                iget-object v0, v0, $secretField
                goto :msg_have_body
                :msg_null_body
                const/4 v0, 0x0
                :msg_have_body
                iget-object v1, v1, $threadKeyField
                invoke-static {v1, v0}, $MESSAGE_LOG_CLASS->recordIncoming(Ljava/lang/Object;Ljava/lang/String;)V
            """.trimIndent(),
            ExternalLabel("stock_notif_ctor", mutableCtor.getInstruction(0)),
        )
    }
}

private fun findStaticUnsentCheck(): String? {
    val manager = classDefByOrNull(MESSAGES_NOTIFICATION_MANAGER) ?: return null
    val candidates = manager.methods.filter { UNSEND_RETRACTION in it.stringConstants() }
        .flatMap { m ->
            m.implementation?.instructions?.filter {
                it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE
            }?.mapNotNull { ((it as ReferenceInstruction).reference as? MethodReference) }
                ?.filter { it.returnType == "Z" && it.parameterTypes.map { p -> p.toString() } == listOf(MESSAGE_TYPE) }
                ?.map { it.toString() }.orEmpty()
        }.toSet()
    if (candidates.isEmpty()) return null
    val found = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX) || !AccessFlags.PUBLIC.isSet(cls.accessFlags)) return@classDefForEach
        for (m in cls.methods) {
            val id = m.hookId()
            if (id !in candidates) continue
            if (!AccessFlags.STATIC.isSet(m.accessFlags) || !AccessFlags.PUBLIC.isSet(m.accessFlags)) continue
            val code = m.implementation?.instructions?.toList().orEmpty()
            val fieldOps = code.filter { (it as? ReferenceInstruction)?.reference is FieldReference }
            val onlyWide = fieldOps.singleOrNull()?.takeIf { it.opcode == Opcode.IGET_WIDE }
                ?.let { (it as ReferenceInstruction).reference as FieldReference }
            if (onlyWide != null && onlyWide.definingClass == MESSAGE_TYPE && onlyWide.type == "J" &&
                code.count { it.opcode == Opcode.CMP_LONG } == 1
            ) {
                found.add(id)
            }
        }
    }
    return found.distinct().singleOrNull()
}
