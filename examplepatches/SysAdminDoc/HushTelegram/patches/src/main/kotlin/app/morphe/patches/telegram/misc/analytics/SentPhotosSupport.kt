/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.links.SENT_HELPER
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefByOrNull
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

internal const val SENT_PHOTOS = "$EXTENSION_PACKAGE/misc/SentPhotos;"
internal const val SENT_PHOTOS_HOOK = "$SENT_PHOTOS->clean(Ljava/lang/String;)Ljava/lang/String;"
private const val STRING = "Ljava/lang/String;"
private const val FILE = "Ljava/io/File;"
private const val FILE_OF_PATH = "$FILE-><init>($STRING)V"
private const val FILE_EXISTS = "$FILE->exists()Z"

/** How a file send starts: the account, the path, the path it came from, a content address, its kind, the chat. */
internal val FILE_SEND_START = listOf("Lorg/telegram/messenger/AccountInstance;", STRING, STRING, "Landroid/net/Uri;", STRING, "J")

/** The file send, the place it makes the file it's about to send, and the register with that file's path. */
internal class SentPhotosSite(val method: MutableMethod, val index: Int, val path: Int) {
    /**
     * Passes the path through the extension between the new File and its constructor. A branch from a
     * content address's copy lands on the new File itself, and nothing can land between the two.
     */
    fun apply() {
        method.addInstructions(index + 1,
            "invoke-static/range {v$path .. v$path}, $SENT_PHOTOS_HOOK\n" +
                "move-result-object v$path")
    }
}

/**
 * Clean photos sent as files' target: SendMessagesHelper's one method that sends a file, whether it
 * was picked, shared from another app or replaces a sent one. It's renamed in every build, so it's
 * found by its parameters. Its path, or the copy it made of a content address, goes into one File
 * whose existence it checks first, and then into the document it uploads.
 */
internal fun BytecodePatchContext.resolveSentPhotos(): SentPhotosSite {
    val owner = tgMutableClassDefByOrNull(SENT_HELPER) ?: throw PatchException("SendMessagesHelper is missing")
    val sends = owner.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null &&
        it.origReturnType == "I" && it.origParameterTypes.take(FILE_SEND_START.size) == FILE_SEND_START }
    if (sends.size != 1) throw PatchException("SendMessagesHelper sends files in ${sends.size} places, not one")
    val method = sends.single()
    val body = method.controlBody()
    val opened = body.indices.filter { at ->
        body[at].opcode == Opcode.NEW_INSTANCE && body[at].controlRef() == FILE &&
            body.getOrNull(at + 1)?.controlRef() == FILE_OF_PATH && body.getOrNull(at + 2)?.controlRef() == FILE_EXISTS
    }
    if (opened.size != 1) throw PatchException("the file send opens its file ${opened.size} times, not once")
    val index = opened.single()
    val made = (body[index] as OneRegisterInstruction).registerA
    val call = body[index + 1] as? FiveRegisterInstruction
    if (call == null || call.registerC != made || call.registerD == made) {
        throw PatchException("the file send opens its file another way")
    }
    val path = call.registerD
    // The document has to be sent from that same path, or the cleaned copy would only be looked at.
    val flow = ControlFlow.of(method)
    val before = flow.writesReaching(index + 1, path)
    val uploads = body.indices.filter { at -> at > index && body[at].buildsWithText(path) }
    if (uploads.isEmpty()) throw PatchException("the file send no longer hands its path to the upload")
    if (uploads.any { flow.writesReaching(it, path) != before }) {
        throw PatchException("the file send changes its path after opening the file")
    }
    return SentPhotosSite(method, index, path)
}

/** Whether this builds an object with [register] as one of its text arguments: the send's last step. */
internal fun Instruction.buildsWithText(register: Int): Boolean {
    if (opcode != Opcode.INVOKE_DIRECT_RANGE) return false
    val target = controlRef() ?: return false
    if ("-><init>(" !in target) return false
    // The new object comes first, and a long or double takes two registers.
    var at = (this as RegisterRangeInstruction).startRegister + 1
    for (type in parameterTypesOf(target)) {
        if (at == register) return type == STRING
        at += if (type == "J" || type == "D") 2 else 1
    }
    return false
}

/** The parameter types in a method reference's text, in order. */
private fun parameterTypesOf(reference: String): List<String> =
    Regex("\\[*(?:L[^;]+;|[ZBSCIJFD])").findAll(reference.substringAfter('(').substringBefore(')')).map { it.value }.toList()
