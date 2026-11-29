package io.github.sabopura.violatv.targets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SPANNED_STRING = "Landroid/text/SpannedString;"

/**
 * A video's chat replay, as several features reach it, found by what other features' hooks leave as it is.
 * [comment] is a comment's toString (ChommentModel: id, commenter, offset, message). [rows] makes the rows of the
 * comments the replay shows now. [bind] binds a row's holder: it sets the text, then a background color of its own.
 */
class ChatReplay(val comment: Match, val rows: MutableMethod, val bind: MutableMethod)

/** The chat replay of [ChatReplay]; throws when Twitch's replay is shaped differently. */
fun BytecodePatchContext.chatReplay(): ChatReplay {
    val comment = find(replayComment)
    val commentType = comment.method.definingClass
    val items = Fingerprint(custom = { method, _ ->
        inTwitch(method.definingClass) && method.name == "<init>" &&
            method.parameterTypes.map(CharSequence::toString).let { commentType in it && SPANNED_STRING in it }
    }).matchAllOrNull().orEmpty()
    val itemMaker = items.singleOrNull()?.method ?: throw PatchException("${items.size} chat replay row items")
    val item = itemMaker.definingClass
    val holderBase = classDefBy(find(replayRowHolder).method.definingClass).superclass
    val binds = Fingerprint(custom = { method, _ ->
        method.definingClass == item && method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(holderBase)
    }).matchAllOrNull().orEmpty()
    val bind = binds.singleOrNull()?.method ?: throw PatchException("${binds.size} binds of a chat replay row")
    val itemMakers = callersOf(itemMaker.descriptor())
    val rows = itemMakers.singleOrNull() ?: throw PatchException("${itemMakers.size} methods make chat replay row items")
    return ChatReplay(comment, rows, bind)
}

/** The one call in [method] that takes [parameters] and returns [returns], as a descriptor. */
fun callIn(method: MutableMethod, parameters: List<String>, returns: String): String {
    val calls = method.implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == returns }
        .map { it.descriptor() }.distinct()
    return calls.singleOrNull() ?: throw PatchException("${method.name} makes ${calls.size} calls of (${parameters.joinToString("")})$returns")
}
