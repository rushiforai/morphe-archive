/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.util.ControlFlow
import app.morphe.util.names.addInstruction
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val CHAT_BUTTONS = "$EXTENSION_PACKAGE/misc/ChatButtons;"
internal const val CHAT_BUTTONS_HOOK = "$CHAT_BUTTONS->attached(Landroid/view/View;)V"
internal const val CHAT_BUTTONS_FIELD = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val CHAT_BUTTONS_SEARCH = "Lorg/telegram/messenger/MediaDataController;->searchMessagesInChat("
private const val CHAT_BUTTONS_BUNDLE = "Landroid/os/Bundle;"
private val CHAT_BUTTONS_MEDIA_KEYS = listOf("dialog_id", "topic_id", "start_from")
private val CHAT_BUTTONS_SELECTING = listOf(Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET_BOOLEAN, Opcode.IF_EQZ,
    Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN)

/**
 * Search and Media buttons in a chat (#161): the message field's attach, where the extension adds
 * its buttons beside it, and the stub bodies that give the extension what Telegram calls by the
 * build's own names. [missing] says why this build can't have them.
 */
internal class ChatButtonsPlan(val missing: String?, private val attach: MutableMethod? = null,
    private val stubs: List<Triple<String, Int, String>> = emptyList()) {
    fun apply(context: BytecodePatchContext) {
        for ((name, registers, smali) in stubs) context.writeStub(CHAT_BUTTONS, name, registers, smali)
        attach!!.addInstruction(0, "invoke-static {p0}, $CHAT_BUTTONS_HOOK")
    }
}

private fun Method.isPublic() = AccessFlags.PUBLIC.isSet(accessFlags)
private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

/**
 * Telegram's chat screen is [chat], the class whose message menu the patch fills. Its message
 * field keeps the screen in a field and runs onAttachedToWindow each time the screen comes up.
 * The screen's in-chat search is its one method taking a String that runs Telegram's search in a
 * chat: it reads whether the top bar's search field shows (the extension hides the buttons while
 * it does) and passes the chat's dialog id. The top bar's selection check is its one method that
 * answers whether its action mode is made and showing. The shared media screen is the fragment
 * whose constructor takes the arguments and a media preloader and whose start reads the dialog,
 * topic and first tab; Telegram opens it with no preloader the same way.
 */
internal fun BytecodePatchContext.resolveChatButtons(chat: String): ChatButtonsPlan = try {
    requireStatusMethod("chatButtons")
    controlHook(CHAT_BUTTONS, "attached", listOf("Landroid/view/View;"), "V")
    val field = tgClassDefByOrNull(CHAT_BUTTONS_FIELD) ?: throw PatchException("the message field is gone")
    val attach = tgMutableClassDefBy(CHAT_BUTTONS_FIELD).methods.singleOrNull {
        it.name == "onAttachedToWindow" && it.parameterTypes.isEmpty() && it.returnType == "V" && !it.isStatic()
    }
    controlShape(attach != null && attach.implementation != null &&
        ControlFlow.of(attach).normal.none { 0 in it },
        "the message field no longer does anything of its own when it's attached")
    val owner = field.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == chat }
    controlShape(owner.size == 1 && AccessFlags.PUBLIC.isSet(owner.single().accessFlags),
        "the message field no longer keeps its chat screen where the extension can read it")

    val screen = tgClassDefByOrNull(chat) ?: throw PatchException("the chat screen is gone")
    val searches = screen.methods.filter { method ->
        !method.isStatic() && method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
            method.returnType == "V" && method.controlBody().any { it.controlRef()?.startsWith(CHAT_BUTTONS_SEARCH) == true }
    }
    controlShape(searches.size == 1 && searches.single().isPublic(), "the chat screen no longer has one in-chat search to open")
    val search = searches.single()
    val body = search.controlBody()
    val call = body.indexOfFirst { it.controlRef()?.startsWith(CHAT_BUTTONS_SEARCH) == true }
    val dialogRegister = (body[call] as? RegisterRangeInstruction)?.startRegister?.plus(2)
        ?: throw PatchException("the in-chat search no longer passes its arguments in a range")
    val dialogRead = (call - 1 downTo 0).firstOrNull { at ->
        (body[at] as? OneRegisterInstruction)?.registerA == dialogRegister && body[at].opcode.setsRegister()
    }?.let { body[it] }
    val dialog = dialogRead?.takeIf { it.opcode == Opcode.IGET_WIDE }?.controlField()
    controlShape(dialog != null && dialog.definingClass == chat && dialog.type == "J" &&
        screen.fields.any { it.name == dialog.name && it.type == "J" && AccessFlags.PUBLIC.isSet(it.accessFlags) },
        "the in-chat search no longer passes the chat's dialog from a field the extension can read")

    val barGet = body.indexOfFirst { (it.controlField()?.name == "actionBar") && it.opcode == Opcode.IGET_OBJECT }
    val barField = body.getOrNull(barGet)?.controlField() ?: throw PatchException("the in-chat search no longer reads the top bar")
    val shown = body.getOrNull(barGet + 1)?.takeIf {
        it.opcode == Opcode.IGET_BOOLEAN && (it as Instruction22c).registerB == (body[barGet] as OneRegisterInstruction).registerA
    }?.controlField()
    controlShape(shown != null && shown.definingClass == barField.type, "the in-chat search no longer asks whether the top bar's search shows")
    val bar = tgClassDefByOrNull(barField.type) ?: throw PatchException("the top bar is gone")
    controlShape(bar.fields.any { it.name == shown!!.name && it.type == "Z" && AccessFlags.PUBLIC.isSet(it.accessFlags) },
        "the top bar's search flag can't be read from outside it")
    val base = barField.definingClass
    val getter = tgClassDefByOrNull(base)?.methods?.singleOrNull {
        it.name == "getActionBar" && it.parameterTypes.isEmpty() && it.returnType == barField.type && it.isPublic()
    }
    controlShape(getter != null, "the chat screen no longer hands out its top bar")
    val selecting = bar.methods.filter {
        !it.isStatic() && it.isPublic() && it.parameterTypes.isEmpty() && it.returnType == "Z" &&
            it.controlBody().map { instruction -> instruction.opcode } == CHAT_BUTTONS_SELECTING
    }
    controlShape(selecting.size == 1, "the top bar no longer has one check for its selection actions")
    val present = tgClassDefByOrNull(base)?.methods?.singleOrNull {
        it.name == "presentFragment" && it.parameterTypes.map { type -> type.toString() } == listOf(base) &&
            it.returnType == "Z" && it.isPublic()
    }
    controlShape(present != null, "the chat screen no longer opens another screen the plain way")
    val fragmentView = tgClassDefByOrNull(base)?.methods?.singleOrNull {
        it.name == "getFragmentView" && it.parameterTypes.isEmpty() &&
            it.returnType == "Landroid/view/View;" && it.isPublic()
    }
    controlShape(fragmentView != null, "the chat screen no longer hands out its fragment view")

    val media = classDefsMentioning(CHAT_BUTTONS_MEDIA_KEYS.map { Mention.string(it) }.reduce { a, b -> a and b })
        .filter { it.superclass == base }
        .mapNotNull { candidate -> candidate.mediaConstructor()?.let { candidate to it } }
        .filter { (candidate, _) -> candidate.startReads() }
    controlShape(media.size == 1, "the shared media screen can't be told apart from the other screens")
    val (mediaClass, mediaInit) = media.single()

    val stubs = listOf(
        Triple("chat", 2, """
            check-cast p0, $CHAT_BUTTONS_FIELD
            iget-object v0, p0, $CHAT_BUTTONS_FIELD->${owner.single().name}:$chat
            return-object v0
        """),
        Triple("screen", 2, """
            check-cast p0, $chat
            invoke-virtual {p0}, $base->getFragmentView()Landroid/view/View;
            move-result-object v0
            return-object v0
        """),
        Triple("selectingNow", 2, """
            check-cast p0, $chat
            invoke-virtual {p0}, $base->getActionBar()${barField.type}
            move-result-object v0
            if-eqz v0, :none
            invoke-virtual {v0}, ${barField.type}->${selecting.single().name}()Z
            move-result v0
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """),
        Triple("searchingNow", 2, """
            check-cast p0, $chat
            invoke-virtual {p0}, $base->getActionBar()${barField.type}
            move-result-object v0
            if-eqz v0, :none
            iget-boolean v0, v0, ${barField.type}->${shown!!.name}:Z
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """),
        Triple("search", 2, """
            check-cast p0, $chat
            const/4 v0, 0x0
            invoke-virtual {p0, v0}, $chat->${search.name}(Ljava/lang/String;)V
            return-void
        """),
        Triple("dialog", 3, """
            check-cast p0, $chat
            iget-wide v0, p0, $chat->${dialog!!.name}:J
            return-wide v0
        """),
        Triple("media", 4, """
            check-cast p0, $chat
            new-instance v0, ${mediaClass.type}
            const/4 v1, 0x0
            invoke-direct {v0, p1, v1}, ${mediaClass.type}-><init>($CHAT_BUTTONS_BUNDLE${mediaInit})V
            invoke-virtual {p0, v0}, $base->presentFragment($base)Z
            return-void
        """),
    )
    // Built and checked against the verifier first, so a refusal leaves the app untouched.
    for ((name, registers, smali) in stubs) writeStub(CHAT_BUTTONS, name, registers, smali, install = false)
    ChatButtonsPlan(null, attach, stubs)
} catch (refused: PatchException) {
    ChatButtonsPlan(refused.message ?: "the chat screen's buttons can't be placed")
} catch (failed: RuntimeException) {
    ChatButtonsPlan("the chat screen's buttons don't compile (${failed.javaClass.simpleName}: ${failed.message})")
}

/** The preloader type of a public constructor taking the arguments and one app class, or null. */
private fun ClassDef.mediaConstructor(): String? = methods.singleOrNull {
    it.name == "<init>" && it.isPublic() && it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == CHAT_BUTTONS_BUNDLE &&
        it.parameterTypes[1].toString().let { type -> type.startsWith("L") && !type.startsWith("Ljava/") && !type.startsWith("Landroid/") }
}?.parameterTypes?.get(1)?.toString()

/** Whether the screen's start reads the dialog, topic and first tab from its arguments. */
private fun ClassDef.startReads(): Boolean = methods.filter { it.name == "onFragmentCreate" && it.parameterTypes.isEmpty() }
    .any { start ->
        val strings = start.controlBody().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
        strings.containsAll(CHAT_BUTTONS_MEDIA_KEYS)
    }
