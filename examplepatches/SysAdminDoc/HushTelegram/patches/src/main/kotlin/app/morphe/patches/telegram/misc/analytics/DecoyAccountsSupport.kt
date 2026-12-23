/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.analytics

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.chattypefolders.CLIENT_ACTIVATED
import app.morphe.patches.telegram.misc.chattypefolders.USER_CONFIG
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.patches.telegram.misc.proxymenu.NOTIFICATIONS_CONTROLLER
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val DECOY_ACCOUNTS = "$EXTENSION_PACKAGE/misc/DecoyAccounts;"
internal const val DECOY_ACTIVATED = "$DECOY_ACCOUNTS->activated(Ljava/lang/Object;)Z"
internal const val DECOY_LISTED = "$DECOY_ACCOUNTS->listed(Ljava/lang/Object;)Ljava/lang/Object;"
internal const val DECOY_HELD = "$DECOY_ACCOUNTS->held(Ljava/lang/Object;)Z"
internal const val DECOY_RINGS = "$DECOY_ACCOUNTS->rings(Ljava/lang/Object;I)I"

internal const val DECOY_LAUNCH_ACTIVITY = "Lorg/telegram/ui/LaunchActivity;"
internal const val DECOY_MESSAGES_CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
internal const val DECOY_CALL = "Lorg/telegram/tgnet/tl/TL_phone\$PhoneCall;"
private const val DECOY_NEW_CALL = "Lorg/telegram/tgnet/tl/TL_phone\$phoneCallRequested;"
private const val DECOY_CALLEE = "$DECOY_CALL->participant_id:J"
private const val DECOY_URL_AUTH = "Lorg/telegram/tgnet/TLRPC\$TL_messages_requestUrlAuth;"
private const val DECOY_ACCOUNT_COUNT = "$USER_CONFIG->getActivatedAccountsCount()I"
private const val DECOY_CURRENT_USER = "$USER_CONFIG->getCurrentUser()Lorg/telegram/tgnet/TLRPC\$User;"
private const val DECOY_SELECTED = "$USER_CONFIG->selectedAccount:I"
private const val DECOY_SHOW_LABEL = "hush_decoy_show"

/**
 * Where the duress passcode's hidden accounts (#136) are kept out of sight, all of it or none:
 *
 * - [asks], Telegram's own signed-in questions about each account: its count, its check of an
 *   account before it opens it, the next account after a log-out, the unread number on the app's
 *   icon and the accounts a web sign-in offers. The two account switchers are the hidden accounts'
 *   own hook;
 * - [picker], the account list Telegram shows for a share, which asks each account for its user;
 * - [notify], NotificationsController.showOrUpdateNotification, which a hidden account leaves at once
 *   with its messages still on the list of what to show;
 * - [ring] at [ringAt], where Telegram asks whether a call update is a new call;
 * - [switch], LaunchActivity's own switch to an account, called to leave a hidden one.
 */
internal class DecoyAccountsSites(
    val asks: List<Pair<MutableMethod, List<Int>>>,
    val picker: MutableMethod,
    val pickerAt: Int,
    val notify: MutableMethod,
    val ring: MutableMethod,
    val ringAt: Int,
    val switch: Method,
) {
    fun apply() {
        for ((method, at) in asks) for (index in at) {
            val config = method.controlBody()[index].namedRegisters().single()
            method.replaceInstruction(index, "invoke-static {v$config}, $DECOY_ACTIVATED")
        }
        val config = picker.controlBody()[pickerAt].namedRegisters().single()
        picker.replaceInstruction(pickerAt, "invoke-static {v$config}, $DECOY_LISTED")
        val (answer, call) = ring.controlBody()[ringAt].namedRegisters()
        ring.addInstructionsAtControlFlowLabel(ringAt + 1,
            "invoke-static {v$call, v$answer}, $DECOY_RINGS\nmove-result v$answer")
        // At the entry, where this is still in its own register and no local holds anything yet.
        notify.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p0}, $DECOY_HELD
            move-result v0
            if-eqz v0, :$DECOY_SHOW_LABEL
            return-void
        """, ExternalLabel(DECOY_SHOW_LABEL, notify.getInstruction(0)))
    }
}

private fun Instruction.asksActivated() = opcode == Opcode.INVOKE_VIRTUAL && controlRef() == CLIENT_ACTIVATED &&
    namedRegisters().size == 1

private fun Method.activatedAt() = controlBody().let { body -> body.indices.filter { body[it].controlRef() == CLIENT_ACTIVATED } }

private fun Instruction.callsMethod(method: Method) = call()?.let {
    it.definingClass == method.definingClass && it.name == method.name && it.returnType == method.returnType &&
        it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
} == true

private fun Method.takes() = parameterTypes.map(CharSequence::toString)

/** Finds every place, or throws naming the first that's gone, before anything changes. */
internal fun BytecodePatchContext.resolveDecoyAccounts(): DecoyAccountsSites {
    requireStatusMethod("decoyAccounts")
    controlHook(DECOY_ACCOUNTS, "activated", listOf("Ljava/lang/Object;"), "Z")
    controlHook(DECOY_ACCOUNTS, "listed", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;")
    controlHook(DECOY_ACCOUNTS, "held", listOf("Ljava/lang/Object;"), "Z")
    controlHook(DECOY_ACCOUNTS, "rings", listOf("Ljava/lang/Object;", "I"), "I")
    controlHook(DECOY_ACCOUNTS, "switchTo", listOf("Ljava/lang/Object;", "I"), "V")
    controlHook(DECOY_ACCOUNTS, "currentUser", listOf("Ljava/lang/Object;"), "Ljava/lang/Object;")
    controlHook(DECOY_ACCOUNTS, "calleeOf", listOf("Ljava/lang/Object;"), "J")
    requireReachable(DECOY_CURRENT_USER, false)
    requireReachable(DECOY_CALLEE, false)

    val asks = mutableListOf<Pair<MutableMethod, List<Int>>>()
    fun ask(method: MutableMethod, what: String, at: List<Int> = method.activatedAt()) {
        val body = method.controlBody()
        controlShape(at.isNotEmpty() && at.all { body[it].asksActivated() }, "$what no longer asks each account whether it's signed in")
        asks += method to at
    }
    fun owned(type: String, name: String, descriptor: String): MutableMethod {
        val owner = tgMutableClassDefByOrNull(type)
        controlShape(owner != null, "$type is missing")
        return owner!!.methods.filter { it.origName == name && it.origDescriptor == descriptor }.controlSingle("$name$descriptor")
    }

    ask(owned(USER_CONFIG, "getActivatedAccountsCount", "()I"), "Telegram's account count")
    ask(owned(USER_CONFIG, "isValidAccount", "(I)Z"), "Telegram's account check")
    ask(owned(NOTIFICATIONS_CONTROLLER, "getTotalAllUnreadCount", "()I"), "The unread count")

    // Telegram's log-out goes to the next signed-in account when the open one left. The question before
    // that names the other accounts on this phone to the server, so push keeps reaching them: not touched.
    val logOut = owned(DECOY_MESSAGES_CONTROLLER, "performLogout", "(I)V")
    val open = logOut.controlBody().indexOfFirst { it.opcode == Opcode.SGET && it.controlRef() == DECOY_SELECTED }
    controlShape(open >= 0, "Telegram's log-out no longer looks at the open account")
    ask(logOut, "Telegram's log-out", logOut.activatedAt().filter { it > open })

    val launch = tgMutableClassDefByOrNull(DECOY_LAUNCH_ACTIVITY)
    controlShape(launch != null, "LaunchActivity is missing")
    val switches = launch!!.methods.filter { method ->
        method.returnType == "V" && method.takes().firstOrNull() == "I" &&
            method.controlBody().any { it.opcode == Opcode.SPUT && it.controlRef() == DECOY_SELECTED }
    }.controlSingle("LaunchActivity's account switch")
    val switch = launch.methods.filter { method ->
        method.returnType == "V" && method.takes() in listOf(listOf("I"), listOf("I", "Z")) &&
            method.controlBody().any { it.callsMethod(switches) }
    }.controlSingle("LaunchActivity's switch to an account's chat list")
    // After a log-out the main screen shows the next signed-in account too, in its own method or inside
    // the one that hears about the log-out.
    ask(launch.methods.filter { method ->
        method.returnType == "V" && (method.takes().isEmpty() || method.origName == "didReceivedNotification") &&
            method.controlBody().let { body -> body.any { it.controlRef() == CLIENT_ACTIVATED } && body.any { it.callsMethod(switch) } }
    }.controlSingle("LaunchActivity's next account after a log-out"), "LaunchActivity's log-out")

    val offers = mutableListOf<String>()
    forEachClassMentioning(Mention.reference(CLIENT_ACTIVATED)) { cls ->
        if (cls.methods.any { DECOY_URL_AUTH in it.takes() && it.activatedAt().isNotEmpty() }) offers += cls.type
    }
    for (method in tgMutableClassDefBy(offers.controlSingle("the web sign-in's account list")).methods) {
        if (method.activatedAt().isNotEmpty()) ask(method, "The web sign-in's account list")
    }

    val pickers = mutableListOf<String>()
    forEachClassMentioning(Mention.reference(DECOY_ACCOUNT_COUNT) and Mention.reference(DECOY_CURRENT_USER)) { cls ->
        if (cls.methods.any { it.picksAnAccount() }) pickers += cls.type
    }
    val picker = tgMutableClassDefBy(pickers.controlSingle("Telegram's account picker")).methods.filter { it.picksAnAccount() }
        .controlSingle("Telegram's account picker")
    val listing = picker.controlBody()
    // The first question only decides whether the account is listed. The next one, for its name, stays.
    val pickerAt = listing.indexOfFirst { it.controlRef() == DECOY_CURRENT_USER }
    val user = listing.getOrNull(pickerAt + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.namedRegisters()?.single()
    controlShape(listing[pickerAt].opcode == Opcode.INVOKE_VIRTUAL && listing[pickerAt].namedRegisters().size == 1 && user != null &&
        listing.getOrNull(pickerAt + 2)?.let { it.opcode == Opcode.IF_EQZ && it.namedRegisters() == listOf(user) } == true &&
        listing.getOrNull(pickerAt + 3)?.let { it.opcode == Opcode.NEW_INSTANCE && it.namedRegisters() == listOf(user) } == true,
        "Telegram's account picker no longer asks for each account's user first")

    val notify = owned(NOTIFICATIONS_CONTROLLER, "showOrUpdateNotification", "(Z)V")
    controlShape(notify.implementation!!.registerCount > 2, "showOrUpdateNotification has no register of its own")

    val updates = tgMutableClassDefBy(DECOY_MESSAGES_CONTROLLER)
    val rings = updates.methods.flatMap { method ->
        val body = method.controlBody()
        body.indices.filter { at -> body[at].opcode == Opcode.INSTANCE_OF &&
            ((body[at] as ReferenceInstruction).reference as TypeReference).origType == DECOY_NEW_CALL }.map { method to it }
    }
    val (ring, ringAt) = rings.controlSingle("Telegram's check for a new call")
    val calls = ring.controlBody()
    controlShape(calls[ringAt].namedRegisters().let { it.size == 2 && it[0] != it[1] } &&
        calls.getOrNull(ringAt + 1)?.let { it.opcode == Opcode.IF_EQZ && it.namedRegisters() == calls[ringAt].namedRegisters().take(1) } == true,
        "Telegram's check for a new call is no longer a plain question")

    return DecoyAccountsSites(asks, picker, pickerAt, notify, ring, ringAt, switch)
}

/** createAccountSelectDialog(Activity, delegate): none with fewer than two accounts, else a dialog that lists them. */
private fun Method.picksAnAccount(): Boolean = AccessFlags.STATIC.isSet(accessFlags) && takes().size == 2 &&
    takes().first() == "Landroid/app/Activity;" && returnType.startsWith("L") &&
    controlBody().let { body -> body.any { it.controlRef() == DECOY_ACCOUNT_COUNT } && body.any { it.controlRef() == DECOY_CURRENT_USER } }

/** Puts the hooks in and gives the extension's stubs Telegram's code. */
internal fun BytecodePatchContext.applyDecoyAccounts(sites: DecoyAccountsSites) {
    sites.apply()
    val switch = sites.switch
    // Telegram 13.4 keeps the whole back stack's removal inside this one; Plus still passes it as a yes.
    writeStub(DECOY_ACCOUNTS, "switchTo", 3, if (switch.takes().size == 1) """
        check-cast p0, $DECOY_LAUNCH_ACTIVITY
        invoke-virtual {p0, p1}, $DECOY_LAUNCH_ACTIVITY->${switch.name}(I)V
        return-void
    """ else """
        check-cast p0, $DECOY_LAUNCH_ACTIVITY
        const/4 v0, 0x1
        invoke-virtual {p0, p1, v0}, $DECOY_LAUNCH_ACTIVITY->${switch.name}(IZ)V
        return-void
    """)
    writeStub(DECOY_ACCOUNTS, "currentUser", 2, """
        check-cast p0, $USER_CONFIG
        invoke-virtual {p0}, $DECOY_CURRENT_USER
        move-result-object v0
        return-object v0
    """)
    writeStub(DECOY_ACCOUNTS, "calleeOf", 3, """
        check-cast p0, $DECOY_CALL
        iget-wide v0, p0, $DECOY_CALLEE
        return-wide v0
    """)
}
