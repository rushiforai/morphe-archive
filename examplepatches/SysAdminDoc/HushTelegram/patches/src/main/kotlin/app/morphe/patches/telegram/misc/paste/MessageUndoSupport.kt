/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.paste

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method

private const val ENTER_VIEW = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val EDITED = "getEditingMessageObject"

/** What tells one place of the message box from another: its chat ([dialog]), the [account] and the message being edited. */
internal class MessagePlaceSite(val dialog: String, val account: String, val edited: String) {
    fun insert(context: BytecodePatchContext, install: Boolean = true) = with(context) {
        writeStub(MESSAGE_BOX, "barDialog", 3, "check-cast p0, $ENTER_VIEW\niget-wide v0, p0, $dialog\nreturn-wide v0", install)
        writeStub(MESSAGE_BOX, "barAccount", 2, "check-cast p0, $ENTER_VIEW\niget v0, p0, $account\nreturn v0", install)
        writeStub(MESSAGE_BOX, "barEdited", 2, "check-cast p0, $ENTER_VIEW\ninvoke-virtual {p0}, $edited\nmove-result-object v0\nreturn-object v0", install)
    }
}

/**
 * The one method that points the message bar at a chat takes the account and the chat's id, keeps the
 * id at once and then asks whether the account is another one. The getter for the message being
 * edited keeps its name.
 */
internal fun BytecodePatchContext.resolveMessagePlace(): MessagePlaceSite {
    val bar = tgClassDefByOrNull(ENTER_VIEW)
    controlShape(bar != null, "the message bar is gone")
    val points = bar!!.methods.filter {
        it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.map { type -> type.toString() }.sorted() == listOf("I", "J")
    }.mapNotNull { it.fields() }.controlSingle("where the message bar learns its chat")
    val edited = bar.methods.filter { it.origName == EDITED && it.parameterTypes.isEmpty() && it.returnType.startsWith("L") &&
        AccessFlags.PUBLIC.isSet(it.accessFlags) }.controlSingle("the message being edited")
    val fields = bar.fields.associateBy { "${it.definingClass}->${it.name}:${it.type}" }
    controlShape(points.toList().all { fields[it]?.accessFlags?.let(AccessFlags.PUBLIC::isSet) == true }, "the message bar's chat can't be read")
    return MessagePlaceSite(points.first, points.second, "$ENTER_VIEW->$EDITED()${edited.returnType}").also { it.insert(this, install = false) }
}

/** The chat's field and the account's, or null for another method that takes the same two. */
private fun Method.fields(): Pair<String, String>? {
    val body = controlBody()
    val flow = ControlFlow.of(this)
    val dialog = body.take(8).singleOrNull { it.opcode == Opcode.IPUT_WIDE }?.controlRef() ?: return null
    val asks = body.indices.firstOrNull { body[it].opcode == Opcode.IF_EQ && flow.normal[it].size == 2 } ?: return null
    val load = body[asks - 1]
    if (load.opcode != Opcode.IGET || load.namedRegisters().first() !in body[asks].namedRegisters()) return null
    val account = load.controlRef() ?: return null
    return if (dialog.startsWith("$ENTER_VIEW->") && account.startsWith("$ENTER_VIEW->") && account.endsWith(":I")) dialog to account else null
}
