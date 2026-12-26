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
 * Log chats that don't notify, with Messenger's notifications off in Android (#377). The log reads a message as its
 * notification is built, so it needs Facebook to push the message to the phone. Messenger's push token registration
 * tells Facebook whether Android lets it show notifications and how loud its messages channel is, and nothing on the
 * phone's own message path asks either, so the likeliest reason nothing gets logged is that Facebook stops pushing.
 * While the switch is on, [QUIET_LOG_PUSH] hands both answers to the extension on their way into the registration: it
 * reports notifications on, and a messages channel that's off as one at the default importance. Android still shows
 * nothing, since its own setting is untouched.
 */
internal const val QUIET_LOG_PUSH = "quiet_log_push"
/** The registration's own name for the parameters it sends, which it logs under and keeps on every build. */
internal const val PUSH_REGISTRATION = "registerPushTokenParams"
internal const val NOTIFICATIONS_ENABLED = "Landroid/app/NotificationManager;->areNotificationsEnabled()Z"
private const val NOTIFICATION_CHANNEL = "Landroid/app/NotificationChannel;"
internal const val PUSH_SHOWN = "$SETTINGS->pushShown(Z)Z"
internal const val PUSH_IMPORTANCE = "$SETTINGS->pushImportance(I)I"

/** The move-result each of the registration's two answers lands in, by index, and its register. */
internal class PushReport(val shown: Int, val shownRegister: Int, val importance: Int, val importanceRegister: Int)

internal val pushRegistrations = MethodCheck(loadsString(PUSH_REGISTRATION))

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The move-result right after the one call [matches] picks, by index; null when there are none, two, or no move-result. */
private fun List<Instruction>.onlyResult(matches: (MethodReference) -> Boolean): Int? {
    val at = indices.filter { this[it].methodRef()?.let(matches) == true }.singleOrNull() ?: return null
    return (at + 1).takeIf { getOrNull(it)?.opcode == Opcode.MOVE_RESULT }
}

/**
 * The registration's reads: its one call to areNotificationsEnabled and its one (NotificationChannel)I helper, the one
 * that reads the messages channel's importance, each with its result moved straight out. Null for any other method.
 */
internal fun Method.pushReport(): PushReport? {
    val code = implementation?.instructions?.toList() ?: return null
    if (code.none { it.opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
            ((it as ReferenceInstruction).reference as StringReference).string == PUSH_REGISTRATION }) return null
    val shown = code.onlyResult { it.toString() == NOTIFICATIONS_ENABLED } ?: return null
    val importance = code.onlyResult {
        it.returnType == "I" && it.parameterTypes.map(CharSequence::toString) == listOf(NOTIFICATION_CHANNEL)
    } ?: return null
    return PushReport(shown, (code[shown] as OneRegisterInstruction).registerA, importance, (code[importance] as OneRegisterInstruction).registerA)
}

/** The push token registration, taken only while exactly one method that names it has both reads. */
internal fun findQuietLogPush(classes: Iterable<ClassDef>): List<Method> =
    listOfNotNull(pushRegistrations.methods(classes).filter { it.pushReport() != null }.singleOrNull())

internal fun Method.validateQuietLogPush(): PushReport =
    pushReport() ?: throw PatchException("Messenger controls: the push registration's notification reads changed in ${hookId()}")

/**
 * Right after each answer is moved out, the extension takes it and hands back what the registration sends, in the
 * same register. The later read goes in first, so the earlier one's index still holds. A jump straight past either
 * read (the registration's own path for a missing NotificationManager or channel) keeps Messenger's own value.
 */
internal fun MutableMethod.injectQuietLogPush() {
    val site = validateQuietLogPush()
    if (implementation!!.instructions.any { it.methodRef()?.toString() == PUSH_SHOWN }) return
    listOf(Triple(site.shown, site.shownRegister, PUSH_SHOWN), Triple(site.importance, site.importanceRegister, PUSH_IMPORTANCE))
        .sortedByDescending { it.first }
        .forEach { (at, register, helper) ->
            addInstructions(at + 1, "invoke-static/range {v$register .. v$register}, $helper\nmove-result v$register")
        }
}
