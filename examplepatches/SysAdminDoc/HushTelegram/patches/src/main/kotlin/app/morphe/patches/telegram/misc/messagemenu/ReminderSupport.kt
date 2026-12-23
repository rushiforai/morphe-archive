/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlCallable
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

internal const val REMINDER = "$EXTENSION_PACKAGE/misc/Reminder;"
internal const val SET_REMINDER = "Lorg/telegram/messenger/R\$string;->SetReminder:I"
private const val RM_CONTEXT = "Landroid/content/Context;"
private const val RM_LIST = "Ljava/util/ArrayList;"
private const val RM_OBJECT = "Ljava/lang/Object;"
private const val RM_STRING = "Ljava/lang/String;"
private const val RM_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val RM_CHATS = "Lorg/telegram/messenger/ChatObject;"
private const val RM_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
private const val RM_SENDER = "Lorg/telegram/messenger/SendMessagesHelper;"
private const val RM_ICON = "Lorg/telegram/messenger/R\$drawable;->msg_notifications:I"

/** Remind me: Telegram's time picker and its text send, or why this build can't have the item. */
internal class ReminderPlan(val missing: String?, private val picker: ReminderPicker? = null, private val text: CopySend? = null) {
    fun apply(context: BytecodePatchContext) = context.writeReminderStubs(picker!!, text!!)
}

/** Telegram's time picker [open], the interface [answer] it calls with the date, and the [colors] it's drawn in. */
internal class ReminderPicker(val open: Method, val answer: String, val colors: String, val provider: String)

/**
 * The item rides the menu's own fill and choose hooks. It opens the picker the way Telegram's Set
 * reminder does for a date in a message, with that button's own arguments but no date chosen yet,
 * and sends what comes back with Telegram's scheduled forward to your own chat, or with its text
 * send where only a link may go.
 */
internal fun BytecodePatchContext.resolveReminder(): ReminderPlan = try {
    requireStatusMethod("remindMe")
    controlHook(REMINDER, "icon", listOf(), "I")
    controlHook(REMINDER, "channel", listOf("I", "J"), "Z")
    controlHook(REMINDER, "pickerAnswer", listOf(), "Ljava/lang/Class;")
    controlHook(REMINDER, "pick", listOf(RM_CONTEXT, "J", RM_OBJECT), "Z")
    controlHook(REMINDER, "forwardAt", listOf("I", RM_LIST, "J", "I"), "I")
    controlHook(REMINDER, "linkAt", listOf("I", "J", RM_STRING, "I"), "Z")
    controlMembers("Lorg/telegram/messenger/R\$drawable;", "static msg_notifications:I")
    controlMembers(RM_CONTROLLER, "static getInstance(I)$RM_CONTROLLER", "getChat(Ljava/lang/Long;)$RM_CHAT")
    controlMembers(RM_CHATS, "static isChannel($RM_CHAT)Z")
    controlMembers(RM_SENDER, "static getInstance(I)$RM_SENDER", FORWARD_SEND.substringAfter("->"))
    val picker = reminderPicker()
    val text = scheduledText()
    // Checked before anything changes, so a refusal leaves the app as it was.
    writeReminderStubs(picker, text, install = false)
    ReminderPlan(null, picker, text)
} catch (refused: PatchException) {
    ReminderPlan(refused.message ?: "Telegram's time picker can't be used")
} catch (failed: RuntimeException) {
    ReminderPlan("Telegram's time picker can't be used (${failed.javaClass.simpleName}: ${failed.message})")
}

/**
 * AlertsCreator's date picker for scheduled messages, whose heading is Set reminder in your own chat:
 * the context, the chat, the date chosen so far (-1 for none), how often to repeat, whether to leave
 * the repeat choice out, the answer, what to run on closing, the colors and the theme.
 */
private fun BytecodePatchContext.reminderPicker(): ReminderPicker {
    val found = mutableListOf<Method>()
    forEachClassMentioning(Mention.reference(SET_REMINDER)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/") || !AccessFlags.PUBLIC.isSet(cls.accessFlags)) return@forEachClassMentioning
        cls.methods.filterTo(found) { it.isReminderPicker() }
    }
    val open = found.controlSingle("Telegram's time picker")
    val (answer, colors, provider) = open.origParameterTypes.let { Triple(it[5], it[7], it[8]) }
    val answers = tgClassDefByOrNull(answer)
    controlShape(answers != null && AccessFlags.PUBLIC.isSet(answers.accessFlags) && AccessFlags.INTERFACE.isSet(answers.accessFlags) &&
        answers.methods.filter { AccessFlags.ABSTRACT.isSet(it.accessFlags) }.map { it.origParameterTypes.sorted() to it.origReturnType } ==
            listOf(listOf("I", "I", "Z") to "V"), "the time picker's answer")
    val palette = tgClassDefByOrNull(colors)
    controlShape(palette != null && AccessFlags.PUBLIC.isSet(palette.accessFlags) && palette.methods.any {
        it.origName == "<init>" && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.origParameterTypes == listOf(provider)
    }, "the time picker's colors")
    return ReminderPicker(open, answer, colors, provider)
}

internal fun Method.isReminderPicker(): Boolean {
    val types = origParameterTypes
    return controlCallable(static = true) && types.size == 9 && types.take(5) == listOf(RM_CONTEXT, "J", "J", "I", "Z") &&
        types[6] == "Ljava/lang/Runnable;" && origReturnType.startsWith("L") && controlBody().any { it.controlRef() == SET_REMINDER }
}

/** Forward as copy's text send with its schedule date, the first number after its notify flag, read from the stub's last argument. */
private fun BytecodePatchContext.scheduledText(): CopySend {
    val text = resolveCopySends()?.first ?: throw PatchException("Telegram's text send wasn't found")
    val types = text.method.origParameterTypes
    val notify = types.indexOf("Z")
    controlShape(notify in 1..types.size - 3 && types.subList(notify + 1, notify + 3) == listOf("I", "I"), "the text send's schedule date")
    return CopySend(text.method, text.sources + (notify + 1 to "p4"), text.literals)
}

private fun BytecodePatchContext.writeReminderStubs(picker: ReminderPicker, text: CopySend, install: Boolean = true) {
    writeStub(REMINDER, "icon", 1, """
        sget v0, $RM_ICON
        return v0
    """, install)
    writeStub(REMINDER, "channel", 6, """
        invoke-static {p0}, $RM_CONTROLLER->getInstance(I)$RM_CONTROLLER
        move-result-object v0
        neg-long v1, p1
        invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
        move-result-object v1
        invoke-virtual {v0, v1}, $RM_CONTROLLER->getChat(Ljava/lang/Long;)$RM_CHAT
        move-result-object v0
        invoke-static {v0}, $RM_CHATS->isChannel($RM_CHAT)Z
        move-result v0
        return v0
    """, install)
    writeStub(REMINDER, "pickerAnswer", 1, """
        const-class v0, ${picker.answer}
        return-object v0
    """, install)
    val open = picker.open
    writeStub(REMINDER, "pick", 15, """
        move-object/from16 v0, p0
        move-wide/from16 v1, p1
        const-wide/16 v3, -0x1
        const/4 v5, 0x0
        const/4 v6, 0x1
        move-object/from16 v7, p3
        check-cast v7, ${picker.answer}
        const/4 v8, 0x0
        const/4 v10, 0x0
        new-instance v9, ${picker.colors}
        invoke-direct {v9, v10}, ${picker.colors}-><init>(${picker.provider})V
        invoke-static/range {v0 .. v10}, ${open.origDefiningClass}->${open.origName}(${open.origParameterTypes.joinToString("")})${open.origReturnType}
        move-result-object v0
        if-eqz v0, :hush_no
        const/4 v0, 0x1
        return v0
        :hush_no
        const/4 v0, 0x0
        return v0
    """, install)
    // Telegram's own scheduled forward to your own chat, as its Set reminder sends it: names and captions kept, sound on.
    writeStub(REMINDER, "forwardAt", 21, """
        invoke-static/range {p0 .. p0}, $RM_SENDER->getInstance(I)$RM_SENDER
        move-result-object v0
        move-object/from16 v1, p1
        move-wide/from16 v2, p2
        const/4 v4, 0x0
        const/4 v5, 0x0
        const/4 v6, 0x1
        move/from16 v7, p4
        const/4 v8, 0x0
        const/4 v9, 0x0
        const/4 v10, -0x1
        const-wide/16 v11, 0x0
        const-wide/16 v13, 0x0
        const/4 v15, 0x0
        invoke-virtual/range {v0 .. v15}, $FORWARD_SEND
        move-result v0
        return v0
    """, install)
    copyCall(text, 5).let { (smali, registers) -> writeStub(REMINDER, "linkAt", registers, smali, install) }
}
