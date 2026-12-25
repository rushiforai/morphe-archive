package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The Chat heads active notice (#410). Messenger's chat head tray manager builds the notice and moves the chat head
 * service to the foreground with it, every time a chat head opens and with the count of open ones. The method takes
 * the session and that count, returns the start's result, and logs under ChatHeadTrayNotificationManager, a tag no
 * other method uses together with the chat_head channel key.
 */
internal const val QUIET_CHAT_HEAD_NOTICE = "quiet_chat_head_notice"

internal const val CHAT_HEAD_TRAY_TAG = "ChatHeadTrayNotificationManager"
internal const val CHAT_HEAD_NOTICE_KEY = "chat_head"
internal const val CHAT_HEAD_NOTICE_CALL =
    "Lapp/hushmessenger/extension/ChatHeadNotice;->quiet(Landroid/app/Notification;)Landroid/app/Notification;"

private const val CHAT_HEAD_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
private const val CHAT_HEAD_NOTIFICATION = "Landroid/app/Notification;"

private fun Instruction.chatHeadString() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.chatHeadCall() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Method.isChatHeadTrayStart(): Boolean {
    if (returnType != "Ljava/lang/Integer;" || parameterTypes.map { it.toString() } != listOf(CHAT_HEAD_SESSION, "I")) return false
    val code = implementation?.instructions?.toList() ?: return false
    val strings = code.mapNotNull { it.chatHeadString() }.toSet()
    return CHAT_HEAD_TRAY_TAG in strings && CHAT_HEAD_NOTICE_KEY in strings && code.any { instruction ->
        val target = instruction.chatHeadCall()
        instruction.opcode == Opcode.INVOKE_VIRTUAL && target?.name == "startForeground" &&
            target.parameterTypes.map { it.toString() }.let { it.size >= 2 && it[0] == "I" && it[1] == CHAT_HEAD_NOTIFICATION }
    }
}

/**
 * Where the notice is built: the method's only call that returns a Notification, the move-result-object right after
 * it, and the register it lands in. Null when there's no such call, or more than one.
 */
internal data class ChatHeadNoticeBuild(val result: Int, val register: Int)

internal fun Method.chatHeadNoticeBuild(): ChatHeadNoticeBuild? {
    val code = implementation?.instructions?.toList() ?: return null
    val builds = code.indices.filter { at ->
        code[at].chatHeadCall()?.returnType == CHAT_HEAD_NOTIFICATION && code.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    }
    val build = builds.singleOrNull() ?: return null
    return ChatHeadNoticeBuild(build + 1, (code[build + 1] as OneRegisterInstruction).registerA)
}

/** The tray manager's start, while exactly one method has its shape and builds its notice in one place. */
internal fun findQuietChatHeadNotice(classes: Iterable<ClassDef>): List<Method> =
    classes.flatMap { it.methods }.filter { it.isChatHeadTrayStart() && it.chatHeadNoticeBuild() != null }
        .singleOrNull()?.let(::listOf).orEmpty()

private fun chatHeadNoticeChanged(detail: String): Nothing =
    throw PatchException("Messenger controls: the chat heads notice changed ($detail)")

private fun MutableMethod.chatHeadNoticeHooked() =
    implementation?.instructions?.any { it.chatHeadCall()?.toString() == CHAT_HEAD_NOTICE_CALL } == true

/** The build site to hook, or a refusal when the method lost its shape or something branches onto the hook point. */
internal fun MutableMethod.validateQuietChatHeadNotice(): ChatHeadNoticeBuild {
    if (!isChatHeadTrayStart()) chatHeadNoticeChanged("${hookId()} isn't the chat head tray start")
    val build = chatHeadNoticeBuild() ?: chatHeadNoticeChanged("no single notice build in ${hookId()}")
    if (build.result + 1 in jumpTargets()) chatHeadNoticeChanged("${hookId()} branches onto the instruction after the build")
    return build
}

/**
 * Right after Messenger builds the notice, the extension gets it and hands back the same object, quieted while the
 * switch is on and untouched while it's off. Every later use, the start itself and both of its fallbacks, reads the
 * register the hook wrote.
 */
internal fun MutableMethod.injectQuietChatHeadNotice() {
    if (chatHeadNoticeHooked()) return
    val build = validateQuietChatHeadNotice()
    addInstructions(build.result + 1, """
        invoke-static/range {v${build.register} .. v${build.register}}, $CHAT_HEAD_NOTICE_CALL
        move-result-object v${build.register}
    """.trimIndent())
}
