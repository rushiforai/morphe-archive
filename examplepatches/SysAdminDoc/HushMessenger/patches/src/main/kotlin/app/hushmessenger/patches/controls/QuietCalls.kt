package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val QUIET_CALLS = "quiet_calls"

/**
 * The incoming call's alert decision, Messenger's own Runnable for a call that starts ringing. It reads four flags:
 * ringtone off, call notifications blocked, and two auto-connect cases. Any of them skips both the ringtone ("Maybe
 * start ringing") and the vibration ("Maybe start vibrate") and logs ring_alert_suppressed with the four flags, each
 * one paired with its name. The call itself, its notification and the missed-call row all come from elsewhere.
 */
internal const val QUIET_CALL_RING = "quiet_call_ring"

/**
 * The call service's notification poster, a static helper that takes the notification, a context and the service
 * among its other arguments. It posts the incoming call's notification as built and moves the service to the
 * foreground with it, so the notification passes through here before Android sees it.
 */
internal const val QUIET_CALL_NOTIFICATION = "quiet_call_notification"

internal const val RING_MARK = "Maybe start ringing"
internal const val RINGTONE_DISABLED = "ringtone_disabled"
internal const val NOTIFICATIONS_BLOCKED = "notifications_blocked"
internal const val RTC_NOTIFICATION_SERVICE = "Lcom/facebook/rtc/notification/RtcNotificationForegroundService;"
internal const val QUIET_CALLS_HELPER = "Lapp/hushmessenger/extension/QuietCalls;"
internal const val QUIET_CALL_NOTIFICATION_CALL =
    "$QUIET_CALLS_HELPER->incomingNotification(Landroid/app/Notification;Landroid/content/Context;)Landroid/app/Notification;"
internal const val QUIET_CALL_CHAT_CALL = "$QUIET_CALLS_HELPER->incoming(Ljava/lang/String;J)V"

/** The extension's answer on whether this call may come in quietly, and the mark that the ring hook is already in. */
internal const val QUIET_CALLS_DECISION = "$SETTINGS->quietIncomingCalls()Z"

private const val NOTIFICATION = "Landroid/app/Notification;"
private const val CONTEXT = "Landroid/content/Context;"
private const val THREAD_KEY = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"

private fun quietCallsChanged(detail: String): Nothing =
    throw PatchException("Messenger controls: the incoming call alert changed ($detail)")

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/**
 * The flag register of the log entry built right after a name: a static (Object, boolean) call that takes the name's
 * own register first and the flag second, in either invoke form. Null for anything else.
 */
private fun Instruction.namedFlag(name: Int): Int? {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return null
    val target = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (target.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Object;", "Z")) return null
    return when (this) {
        is FiveRegisterInstruction -> if (registerCount == 2 && registerC == name) registerD else null
        is RegisterRangeInstruction -> if (registerCount == 2 && startRegister == name) startRegister + 1 else null
        else -> null
    }
}

private val FLAG_COPIES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)

private const val FLAG_TEXT = "Ljava/lang/String;->valueOf(Z)Ljava/lang/String;"

private val PAIR_COPIES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * 587's log entry: the flag turned into its String right after the name, that String's result, then a pair made from
 * the name and the String. 591 copies the new pair into a low register before it calls the pair's constructor. The
 * flag register, or null for anything else.
 */
private fun List<Instruction>.textFlag(logged: Int, name: Int): Int? {
    val text = this[logged + 1]
    if (((text as? ReferenceInstruction)?.reference as? MethodReference)?.toString() != FLAG_TEXT) return null
    val flag = when (text) {
        is FiveRegisterInstruction -> text.registerC.takeIf { text.registerCount == 1 }
        is RegisterRangeInstruction -> text.startRegister.takeIf { text.registerCount == 1 }
        else -> null
    } ?: return null
    val result = getOrNull(logged + 2)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.let { (it as OneRegisterInstruction).registerA } ?: return null
    val created = getOrNull(logged + 3)?.takeIf { it.opcode == Opcode.NEW_INSTANCE }?.let { (it as OneRegisterInstruction).registerA } ?: return null
    val copy = getOrNull(logged + 4)?.takeIf { it.opcode in PAIR_COPIES && (it as TwoRegisterInstruction).registerB == created } as? TwoRegisterInstruction
    val pair = copy?.registerA ?: created
    val made = getOrNull(logged + if (copy == null) 4 else 5) as? FiveRegisterInstruction ?: return null
    val init = (made as ReferenceInstruction).reference as? MethodReference ?: return null
    if (made.opcode != Opcode.INVOKE_DIRECT || init.name != "<init>" || init.definingClass != ((this[logged + 3] as ReferenceInstruction).reference.toString()) ||
        init.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Object;", "Ljava/lang/Object;") ||
        made.registerCount != 3 || listOf(made.registerC, made.registerD, made.registerE) != listOf(pair, name, result)) return null
    return flag
}

/**
 * The flag logged under the name at [logged]: the entry right after the name takes it directly, or the 32-bit builds'
 * copy of it made just before the entry. Null for anything else.
 */
private fun List<Instruction>.loggedFlag(logged: Int): Int? {
    val name = (this[logged] as? OneRegisterInstruction)?.registerA ?: return null
    val next = getOrNull(logged + 1) ?: return null
    if (next.opcode == Opcode.INVOKE_STATIC || next.opcode == Opcode.INVOKE_STATIC_RANGE) textFlag(logged, name)?.let { return it }
    if (next.opcode !in FLAG_COPIES) return next.namedFlag(name)
    val copy = next as TwoRegisterInstruction
    if (copy.registerA == name) return null
    return if (getOrNull(logged + 2)?.namedFlag(name) == copy.registerA) copy.registerB else null
}

/**
 * Where the guard goes, the ringtone-off flag it sets, and the skip block that flag's branch lands on. [chat] is the
 * call's chat lookup and [thread] the first of its thread id and caller id registers.
 */
internal class QuietRing(val index: Int, val flag: Int, val skip: Int, val chat: Int, val thread: Int)

/**
 * The register of the thread id when this is the decision's chat lookup: a static range call that takes the thread
 * key, the engine, the participants, then the thread id as a string and the caller id parsed from the call, and a
 * flag. Null for anything else.
 */
private fun Instruction.chatLookup(): Int? {
    if (opcode != Opcode.INVOKE_STATIC_RANGE) return null
    val target = (this as ReferenceInstruction).reference as? MethodReference ?: return null
    val types = target.parameterTypes.map { it.toString() }
    if (target.returnType != "V" || types.size != 6 || types[0] != THREAD_KEY || types[2] != IMMUTABLE_LIST ||
        types[3] != "Ljava/lang/String;" || types[4] != "J" || types[5] != "Z") return null
    return (this as RegisterRangeInstruction).startRegister + 3
}

/**
 * The decision's ringtone-off branch: the one `if-nez` on the flag the skip block logs as ringtone_disabled, placed
 * before "Maybe start ringing" and landing between it and that log, past the vibration. 589 puts the skip block ahead
 * of the ringing: the branch goes forward to where the flags' answer is set to skip, at or before the log, and that
 * answer then runs the log and skips the ringing. The guard goes right after
 * the branch, where only the branch's fall-through arrives, so it runs on every way in. Before both sits the one chat
 * lookup, which nothing jumps to, so the chat is known before the guard asks about it. Null when the method isn't the
 * decision or the shape changed.
 */
internal fun Method.quietRing(): QuietRing? {
    if (AccessFlags.STATIC.isSet(accessFlags) || name != "run" || parameterTypes.isNotEmpty() || returnType != "V") return null
    val code = implementation?.instructions?.toList() ?: return null
    fun only(text: String) = code.indices.filter { code[it].string() == text }.singleOrNull()
    val ring = only(RING_MARK) ?: return null
    val logged = only(RINGTONE_DISABLED) ?: return null
    if (only(NOTIFICATIONS_BLOCKED) == null) return null
    val flag = code.loggedFlag(logged) ?: return null
    // Up to 588 the skip block (and its log) sits past the ringing; 589 puts it ahead of "Maybe start ringing", so the
    // branch lands before the log there and only has to go forward.
    val lands = if (ring < logged) ring + 1..logged else 0..logged
    val branch = (0 until minOf(ring, logged)).filter { i ->
        code[i].opcode == Opcode.IF_NEZ && (code[i] as OneRegisterInstruction).registerA == flag && code.branchTarget(i).let { it > i && it in lands }
    }.singleOrNull() ?: return null
    val chat = code.indices.filter { code[it].chatLookup() != null }.singleOrNull() ?: return null
    val targets = jumpTargets()
    if (branch + 1 in targets || chat > branch || chat in targets) return null
    return QuietRing(branch + 1, flag, code.branchTarget(branch), chat, code[chat].chatLookup()!!)
}

/** The app's only method that logs both "Maybe start ringing" and ringtone_disabled, when it has that branch. */
internal val ringDeciders = MethodCheck(loadsString(RING_MARK))

internal fun findQuietCallRing(classes: Iterable<ClassDef>): List<Method> {
    val decider = ringDeciders.methods(classes).singleOrNull() ?: return emptyList()
    return if (decider.quietRing() != null) listOf(decider) else emptyList()
}

/**
 * Quiet incoming calls and Quiet mode both carry this hook, since both decide whether a call may come in quietly, so
 * whichever patches first puts it in and the other leaves it alone. Once it's in, the ringtone branch the finder looks
 * for is behind the extension's own check, so there's nothing left to find.
 */
private fun MutableMethod.quietCallHooked(call: String) =
    implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == call } == true

internal fun MutableMethod.validateQuietCallRing() {
    if (quietCallHooked(QUIET_CALLS_DECISION)) return
    quietRing() ?: quietCallsChanged("no ringtone branch in ${hookId()}")
}

/**
 * While the switch is on the decision takes Messenger's own ringtone-off path, the one Do Not Disturb and a silenced
 * call use: no ringtone and no vibration, and ring_alert_suppressed logs ringtone_disabled as true. On that path the
 * flag was false, so with the switch off the guard writes false back and Messenger's code runs unchanged. Off, Pause
 * and safe mode leave it false. Earlier, the chat lookup's thread id and caller id go to the extension first, so Only
 * chosen chats can tell whose call it is.
 */
internal fun MutableMethod.injectQuietCallRing() {
    if (quietCallHooked(QUIET_CALLS_DECISION)) return
    val ring = quietRing() ?: quietCallsChanged("no ringtone branch in ${hookId()}")
    addInstructionsWithLabels(ring.index, """
        invoke-static {}, $SETTINGS->quietIncomingCalls()Z
        move-result v${ring.flag}
        if-nez v${ring.flag}, :quiet_call
    """.trimIndent(), ExternalLabel("quiet_call", getInstruction(ring.skip)))
    addInstructions(ring.chat, "invoke-static/range {v${ring.thread} .. v${ring.thread + 2}}, $QUIET_CALL_CHAT_CALL")
}

private fun Method.callsStartForeground() = implementation?.instructions?.any { instruction ->
    val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
    instruction.opcode == Opcode.INVOKE_VIRTUAL && target?.name == "startForeground" &&
        target.parameterTypes.map { it.toString() }.let { it.size >= 2 && it[0] == "I" && it[1] == NOTIFICATION }
} == true

/** A static (Notification, Context, ...)V method of the call service, taking the service too, that starts the foreground. */
internal fun Method.isCallNotificationPoster(): Boolean = definingClass == RTC_NOTIFICATION_SERVICE &&
    AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
    parameterTypes.map { it.toString() }.let { it.size >= 3 && it[0] == NOTIFICATION && it[1] == CONTEXT && RTC_NOTIFICATION_SERVICE in it } &&
    callsStartForeground()

internal fun findQuietCallNotification(classes: Iterable<ClassDef>): List<Method> =
    classes.filter { it.type == RTC_NOTIFICATION_SERVICE }.flatMap { it.methods }.filter { it.isCallNotificationPoster() }
        .singleOrNull()?.let(::listOf).orEmpty()

internal fun MutableMethod.validateQuietCallNotification() {
    if (quietCallHooked(QUIET_CALL_NOTIFICATION_CALL)) return
    if (!isCallNotificationPoster()) quietCallsChanged("${hookId()} isn't the call notification poster")
    if (0 in jumpTargets()) quietCallsChanged("${hookId()} branches back to its start")
}

/**
 * The poster hands its notification to the extension first. With the switch on, an incoming call's notification comes
 * back as a silent one in a group of its own, so Android neither shows it on top of the screen nor opens the call
 * screen over the lock screen. It stays in the notification shade with Answer and Decline. Any other notification,
 * and every notification with the switch off, comes back as it was.
 */
internal fun MutableMethod.injectQuietCallNotification() {
    if (quietCallHooked(QUIET_CALL_NOTIFICATION_CALL)) return
    validateQuietCallNotification()
    addInstructions(0, """
        invoke-static/range {p0 .. p1}, $QUIET_CALL_NOTIFICATION_CALL
        move-result-object p0
    """.trimIndent())
}
