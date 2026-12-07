/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.links

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.parameterRegister
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.util.ControlFlow
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origRef
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val CLEAN_SENT = "$LINKS->cleanSent(Ljava/lang/Object;)V"
internal const val SENT_HELPER = "Lorg/telegram/messenger/SendMessagesHelper;"
internal const val SENT_PARAMS = "Lorg/telegram/messenger/SendMessagesHelper\$SendMessageParams;"
internal const val SENT_MEDIA_WEB_PAGE = "Lorg/telegram/tgnet/TLRPC\$TL_messageMediaWebPage;"
internal const val SENT_MESSAGE_MEDIA = "Lorg/telegram/tgnet/TLRPC\$MessageMedia;"
internal const val SENT_WEB_PAGE = "Lorg/telegram/tgnet/TLRPC\$WebPage;"
private const val SENT_STRING = "Ljava/lang/String;"
internal const val SENT_MESSAGE = "$SENT_PARAMS->message:$SENT_STRING"
internal const val SENT_ENTITIES = "$SENT_PARAMS->entities:Ljava/util/ArrayList;"
private const val SENT_CHOSEN = "$SENT_PARAMS->mediaWebPage:$SENT_MEDIA_WEB_PAGE"
private const val SENT_PAGE = "$SENT_MESSAGE_MEDIA->webpage:$SENT_WEB_PAGE"
private const val SENT_URL = "$SENT_WEB_PAGE->url:$SENT_STRING"

/**
 * The bodies of LinkRouting's send stubs, by name, with the registers each takes. They name the send's
 * parameters in source names, which writeStub turns into the build's.
 */
internal val SENT_LINK_STUBS: List<Triple<String, Int, String>> = listOf(
    // The text of a plain new message: not a rich message, not a retry.
    Triple("sentText", 2, """
        check-cast p0, $SENT_PARAMS
        iget-object v0, p0, $SENT_PARAMS->richMessage:Lorg/telegram/tgnet/tl/TL_iv${'$'}RichMessage;
        if-nez v0, :hush_none
        iget-object v0, p0, $SENT_PARAMS->retryMessageObject:Lorg/telegram/messenger/MessageObject;
        if-nez v0, :hush_none
        iget-object v0, p0, $SENT_MESSAGE
        return-object v0
        :hush_none
        const/4 v0, 0x0
        return-object v0
    """.trimIndent()),
    Triple("setSentText", 2, """
        check-cast p0, $SENT_PARAMS
        iput-object p1, p0, $SENT_MESSAGE
        return-void
    """.trimIndent()),
    Triple("sentEntities", 2, """
        check-cast p0, $SENT_PARAMS
        iget-object v0, p0, $SENT_ENTITIES
        return-object v0
    """.trimIndent()),
    // The address of the preview picked in the message bar, or null when none was picked or it has none.
    Triple("sentPreview", 2, """
        check-cast p0, $SENT_PARAMS
        iget-object v0, p0, $SENT_CHOSEN
        if-eqz v0, :hush_none
        iget-object v0, v0, $SENT_PAGE
        if-eqz v0, :hush_none
        iget-object v0, v0, $SENT_URL
        return-object v0
        :hush_none
        const/4 v0, 0x0
        return-object v0
    """.trimIndent()),
    Triple("setSentPreview", 3, """
        check-cast p0, $SENT_PARAMS
        iget-object v0, p0, $SENT_CHOSEN
        if-eqz v0, :hush_done
        iget-object v0, v0, $SENT_PAGE
        if-eqz v0, :hush_done
        iput-object p1, v0, $SENT_URL
        :hush_done
        return-void
    """.trimIndent()),
)

/** SendMessagesHelper.sendMessage(SendMessageParams), whose start Clean links in messages you send takes. */
internal class SentLinksSite(val method: MutableMethod)

/**
 * Where links in a message you send are cleaned (#142): SendMessagesHelper.sendMessage, which every typed
 * message goes through before it reads its text and the text's formatting. The hook changes the text,
 * the formatting's places and a picked preview's address in the parameters, so the check is that the
 * send still reads all three from them, and that the classes and fields the stubs name are all there.
 * Nothing is edited here.
 */
internal fun BytecodePatchContext.resolveSentLinks(): SentLinksSite {
    val helper = tgMutableClassDefByOrNull(SENT_HELPER) ?: throw PatchException("SendMessagesHelper is missing")
    val method = helper.methods.singleOrNull { it.origName == "sendMessage" && it.origReturnType == "V" &&
        it.origParameterTypes == listOf(SENT_PARAMS) && it.implementation != null &&
        !AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: throw PatchException("SendMessagesHelper no longer sends a message from its send parameters the way 13.2 does")
    val instructions = method.implementation!!.instructions.toList()
    for ((field, what) in listOf(SENT_MESSAGE to "its text", SENT_ENTITIES to "its formatting", SENT_CHOSEN to "the picked link preview")) {
        if (instructions.none { it.opcode == Opcode.IGET_OBJECT && it.origRef() == field }) {
            throw PatchException("the send no longer reads $what")
        }
    }
    // Index 0 takes the hook, so nothing may come back to it: only a branch or a handler reaches 0.
    val flow = ControlFlow.of(method)
    if (flow.instructions.indices.any { at -> 0 in flow.normal[at] || 0 in flow.exceptional[at] }) {
        throw PatchException("the send branches back to its start")
    }
    for ((type, field, kind) in listOf(Triple(SENT_WEB_PAGE, "url", SENT_STRING), Triple(SENT_MESSAGE_MEDIA, "webpage", SENT_WEB_PAGE))) {
        val owner = tgClassDefByOrNull(type) ?: throw PatchException("$type is missing")
        if (owner.fields.none { it.origName == field && it.origType == kind && !AccessFlags.STATIC.isSet(it.accessFlags) }) {
            throw PatchException("$type has no $field")
        }
    }
    // Every renamed name the stubs use, and each stub's body as Android's verifier will see it, so a
    // build either fails here, before Strip link tracking changes anything, or not at all.
    SENT_LINK_STUBS.forEach { (name, registers, smali) ->
        TelegramNames.tg(smali)
        writeStub(LINKS, name, registers, smali, install = false)
    }
    return SentLinksSite(method)
}

/** Writes the send stubs, then hands the send's parameters to LinkRouting at the send's start. */
internal fun BytecodePatchContext.applySentLinks(site: SentLinksSite) {
    // The stubs first: on their own nothing calls them.
    for ((name, registers, smali) in SENT_LINK_STUBS) writeStub(LINKS, name, registers, smali)
    val params = site.method.parameterRegister(0)
    site.method.addInstructions(0, "invoke-static/range {$params .. $params}, $CLEAN_SENT")
}
