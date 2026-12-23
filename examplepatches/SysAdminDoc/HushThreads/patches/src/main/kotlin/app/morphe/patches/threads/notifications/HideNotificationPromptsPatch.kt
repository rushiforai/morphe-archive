/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 458.0.0.54.164 (2026-12-12).
 */
package app.morphe.patches.threads.notifications

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.EXTENSION_ROOT
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide notification prompts"
internal const val NOTIFICATION_PROMPTS = "$EXTENSION_PACKAGE/notifications/NotificationPrompts;"

/** The name Threads logs its reachability pacing filter under, which Redex leaves as it is. */
internal const val PACING_FILTER = "ThreadsReachabilityGlobalPacingFilter"

/** The key Threads' reachability pacer keeps the time of the last dismissed prompt under. */
internal const val LAST_DISMISS = "THREADS_REACHABILITY_LAST_DISMISS_TIMESTAMP"

/** The permission Activity's check reads first: granted, Threads never shows the prompt there. */
internal const val NOTIFICATION_PERMISSION = "android.permission.POST_NOTIFICATIONS"

/**
 * Where Threads decides on a "Turn on notifications" prompt: the pacing [filter] of the promotions,
 * with its one return at [filterReturn] answering [filterAnswer], and [activity]'s check at
 * [activityCheck], the branch on the pacer's answer in [activityAnswer].
 */
internal class PromptChecks(
    val filter: Method,
    val filterReturn: Int,
    val filterAnswer: Int,
    val activity: Method,
    val activityCheck: Int,
    val activityAnswer: Int,
)

/**
 * Keeps Threads' "Turn on notifications" prompts from showing (#42).
 *
 * Threads calls these reachability upsells and paces them all through one pacer per kind of
 * prompt, which reads when you last saw or dismissed one. Two places ask it. Activity asks each
 * time the tab opens, for the "Your notifications are off" card at the bottom or top of the list,
 * and falls back to a cooldown of its own when the pacer isn't switched on for it. The promotions
 * Meta sends, the ones in chat after you share a post or reply, the sheet when you open Activity or
 * come back to Threads, ask through a filter that logs the pacer's answer and returns it. The patch
 * hands each answer to the extension right before Threads acts on it: at Activity's branch on the
 * answer, which both the pacer's and the cooldown's answers reach, and at the filter's return,
 * after its log. While the switch is on a yes becomes a no, which Threads takes the way it takes
 * its own pacing, so no prompt is drawn.
 *
 * Nothing about notifications changes: the permission, the push registration and what Threads
 * reports stay as they are, the filter's log included. Android's own permission dialog is a
 * separate path and isn't touched.
 *
 * The filter is found by the name it logs under and has to be the one method holding it, with one
 * return and one question to the pacer; the pacer has to read [LAST_DISMISS]; Activity's check is
 * the one method reading [NOTIFICATION_PERMISSION] that asks the same pacer, and its answer has to
 * go straight to a branch. Anything else and the patch refuses before anything changes.
 */
@Suppress("unused")
val hideNotificationPromptsPatch = patch(
    name = PATCH,
    description = "Keeps Threads from asking you to turn on notifications, in Activity and in your messages. Your " +
        "notification settings don't change. Starts off. Turn it on in HushThreads settings > Appearance.",
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideNotificationPrompts")
        // Read before the first change, so a refusal leaves Threads and the extension as they were.
        val checks = promptChecks()
        mutableClassDefBy(checks.activity.definingClass).findMutableMethodOf(checks.activity)
            .addInstructionsAtControlFlowLabel(checks.activityCheck, hook("activity", checks.activityAnswer))
        mutableClassDefBy(checks.filter.definingClass).findMutableMethodOf(checks.filter)
            .addInstructionsAtControlFlowLabel(checks.filterReturn, hook("promotion", checks.filterAnswer))
        enableStatus("hideNotificationPrompts")
    }
}

/** The extension's [name] on the answer in [register], its own answer moved back into the register. */
private fun hook(name: String, register: Int) =
    """
        invoke-static/range { v$register .. v$register }, $NOTIFICATION_PROMPTS->$name(I)Z
        move-result v$register
    """

/** Finds and checks everything the hooks need, changing nothing. */
internal fun promptChecks(): PromptChecks {
    val filters = mutableListOf<Method>()
    val permissionReaders = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (method in classDef.methods) {
            val strings = method.strings()
            if (PACING_FILTER in strings && method.returnType == "Z") filters += method
            if (NOTIFICATION_PERMISSION in strings) permissionReaders += method
        }
    }

    val filter = filters.singleOrPatchException("$PATCH: the reachability pacing filter, the method naming \"$PACING_FILTER\"")
    val filterBody = filter.body()
    val ask = filterBody.indices.filter { filterBody[it].asksAQuestion() }
        .singleOrPatchException("$PATCH: the pacing filter's question to its pacer, a call taking nothing and answering a boolean")
    val pacer = filterBody[ask].getReference<MethodReference>()!!
    requirePacer(pacer)
    val filterReturn = filterBody.indices.filter { filterBody[it].opcode == Opcode.RETURN }
        .singleOrPatchException("$PATCH: the pacing filter's return")
    val filterAnswer = (filterBody[filterReturn] as OneRegisterInstruction).registerA
    if (filterAnswer != answerOf(filter, filterBody, ask, "the pacing filter") || filterAnswer > 255) {
        throw PatchException("$PATCH: ${filter.definingClass}->${filter.name} doesn't return the pacer's answer")
    }

    val activity = permissionReaders.filter { method -> method.body().any { it.calls(pacer) } }
        .singleOrPatchException(
            "$PATCH: Activity's notification prompt check, the method reading \"$NOTIFICATION_PERMISSION\" that asks the pacer",
        )
    val activityBody = activity.body()
    val activityAsk = activityBody.indices.filter { activityBody[it].calls(pacer) }
        .singleOrPatchException("$PATCH: Activity's question to the pacer")
    val activityAnswer = answerOf(activity, activityBody, activityAsk, "Activity's check")
    val check = activityAsk + 2
    val branch = activityBody.getOrNull(check)
    if (branch == null || branch.opcode !in BRANCHES_ON_ZERO || (branch as OneRegisterInstruction).registerA != activityAnswer) {
        throw PatchException(
            "$PATCH: ${activity.definingClass}->${activity.name} doesn't branch on the pacer's answer right after asking",
        )
    }
    return PromptChecks(filter, filterReturn, filterAnswer, activity, check, activityAnswer)
}

/** The opcodes of a branch on whether a register is zero. */
private val BRANCHES_ON_ZERO = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)

/** The calls a question to the pacer is made with. */
private val INSTANCE_CALLS = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
)

/** Throws unless [pacer] is Threads' reachability pacer: a boolean question whose body reads [LAST_DISMISS]. */
private fun requirePacer(pacer: MethodReference) {
    val method = classDefByOrNull(pacer.definingClass)?.methods?.singleOrNull {
        it.name == pacer.name && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("$PATCH: the pacing filter asks $pacer, which has no body of its own")
    if (LAST_DISMISS !in method.strings()) {
        throw PatchException("$PATCH: $pacer, which the pacing filter asks, doesn't read \"$LAST_DISMISS\"")
    }
}

/** The register the `move-result` right after the call at [ask] in [method] takes the answer into. */
private fun answerOf(method: Method, body: List<Instruction>, ask: Int, what: String): Int {
    val result = body.getOrNull(ask + 1)
    if (result?.opcode != Opcode.MOVE_RESULT) {
        throw PatchException("$PATCH: $what, ${method.definingClass}->${method.name}, doesn't keep the pacer's answer")
    }
    val register = (result as OneRegisterInstruction).registerA
    if (register > 255) throw PatchException("$PATCH: $what keeps the pacer's answer in v$register, out of a move-result's reach")
    return register
}

/** A call on an object that takes nothing and answers a boolean, as a question to the pacer is. */
private fun Instruction.asksAQuestion(): Boolean {
    val called = getReference<MethodReference>() ?: return false
    return opcode in INSTANCE_CALLS && called.parameterTypes.isEmpty() && called.returnType == "Z"
}

/** Whether this is a call of [pacer]. */
private fun Instruction.calls(pacer: MethodReference): Boolean {
    val called = getReference<MethodReference>() ?: return false
    return opcode in INSTANCE_CALLS && called.definingClass == pacer.definingClass && called.name == pacer.name &&
        called.parameterTypes.isEmpty() && called.returnType == "Z"
}

private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

private fun Method.strings(): Set<String> = body().mapNotNull { it.getReference<StringReference>()?.string }.toSet()
