/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.notifications

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.timeline.BridgeGetter
import app.morphe.patches.tumblr.timeline.ModelBridge
import app.morphe.patches.tumblr.timeline.ResolvedBridge
import app.morphe.patches.tumblr.timeline.addBridge
import app.morphe.patches.tumblr.timeline.resolveBridges
import app.morphe.util.isJumpTarget
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Filter activity notifications"
private const val STRING = "Ljava/lang/String;"
private const val MAP = "Ljava/util/Map;"

internal const val HUSH_MUTUAL_ACTIVITY = "$EXTENSION_PACKAGE/notifications/HushMutualActivity;"
internal const val ACTIVITY_REQUEST_HOOK = "$ACTIVITY_FILTER->request($MAP)$MAP"
internal const val ACTIVITY_LABEL_HOOK = "$ACTIVITY_FILTER->label($STRING)$STRING"

/** Tumblr's own service. The first page takes options, a later one only the link the server sent. */
internal const val ACTIVITY_SERVICE = "Lcom/tumblr/rumblr/TumblrActivityNotificationsService;"

/** What Compose's compiler calls the filter button above the activity list. The line number moves, so it's left off. */
internal const val ACTIVITY_FILTER_NOTE = "com.tumblr.activity.view.compose.components.ActivityNotificationFilter ("

/** The kinds of activity item that are about one blog. The server tells for each whether it's a mutual. */
internal val MUTUAL_ACTIVITY_BRIDGES = listOf(
    "Like", "Reblog", "ReblogNaked", "Reply", "ReplyToComment", "NoteMention", "UserMention", "Follower", "Ask", "AskAnswer", "Boop",
).map { kind ->
    ModelBridge(
        "Lcom/tumblr/rumblr/model/activity/${kind}ActivityNotification;", HUSH_MUTUAL_ACTIVITY,
        listOf(BridgeGetter("hushFromMutual", "mutuals", "Z")),
    )
}

/** Everything Activity only from mutuals changes, found before any of it is touched. */
internal class MutualActivityPlan(
    val bridges: List<ResolvedBridge>,
    val request: MutableMethod, val requestAt: Int, val options: Int,
    val button: MutableMethod, val labelAt: Int, val label: Int,
)

/**
 * Three places, found by reading Tumblr 47.6.0.109 (2026-12-21):
 *  - The models of the activity items about one blog, whose `mutuals` flag the bridge hands over
 *    (`g()` in LikeActivityNotification; the name differs from model to model).
 *  - The one call that asks for the list's first page (`mj$c.invokeSuspend`), whichever way Tumblr
 *    put its options together: `activityNotifications` on [ACTIVITY_SERVICE], with a map second.
 *  - The filter button above the list (`ge.c`), a Compose function: the one place it turns its
 *    label's resource into text, a static (int, Composer, int)String call.
 */
internal fun BytecodePatchContext.resolveMutualActivity(): MutualActivityPlan {
    requireExtensionHook(PATCH, ACTIVITY_REQUEST_HOOK)
    requireExtensionHook(PATCH, ACTIVITY_LABEL_HOOK)
    val bridges = resolveBridges(MUTUAL_ACTIVITY_BRIDGES)

    fun asks(call: Instruction) = call.methodRef()?.let {
        it.definingClass == ACTIVITY_SERVICE && it.name == "activityNotifications" && it.parameterTypes.getOrNull(1)?.toString() == MAP
    } == true
    val asking = mutableListOf<Method>()
    classDefForEach { owner -> if (!owner.type.startsWith(EXTENSION_ROOT)) asking += owner.methods.filter { it.instructionList().any(::asks) } }
    val request = asking.only(PATCH, "the request for the activity list")
    val sent = request.instructionList()
    val send = sent.indices.filter { asks(sent[it]) }.only(PATCH, "the call that asks for the activity list")
    // The service itself comes first, then the blog's name and the options.
    val options = sent[send].namedRegisters().getOrNull(2)
    requireShape(PATCH, options != null && options < 256 && !request.isJumpTarget(send) &&
        sent.drop(send + 1).none { options in it.namedRegisters() }, "the activity request still needs its options after it's sent")

    val button = classDefByStrings(ACTIVITY_FILTER_NOTE, StringComparisonType.STARTS_WITH)
        .filter { !it.type.startsWith(EXTENSION_ROOT) }.distinctBy { it.type }
        .flatMap { owner -> owner.methods.filter { method -> method.strings().any { it.startsWith(ACTIVITY_FILTER_NOTE) } } }
        .only(PATCH, "the activity list's filter button")
    val drawn = button.instructionList()
    val read = drawn.indices.filter { index ->
        drawn[index].opcode == Opcode.INVOKE_STATIC && drawn[index].methodRef()!!.let {
            it.returnType == STRING && it.parameterTypes.size == 3 && it.parameterTypes.first().toString() == "I" &&
                it.parameterTypes.last().toString() == "I"
        }
    }.only(PATCH, "the filter button's text")
    requireShape(PATCH, button.isStatic() && drawn[read + 1].opcode == Opcode.MOVE_RESULT_OBJECT && !button.isJumpTarget(read + 2),
        "the filter button doesn't keep the text it reads")
    return MutualActivityPlan(
        bridges, mutableOf(request), send, options!!, mutableOf(button), read + 2, (drawn[read + 1] as OneRegisterInstruction).registerA,
    )
}

/** Adds what [plan] found: the mutual flag on each model, then the request and button hooks. */
internal fun BytecodePatchContext.addMutualActivity(plan: MutualActivityPlan) {
    plan.bridges.forEach { addBridge(it) }
    plan.request.addInstructions(
        plan.requestAt,
        """
            invoke-static/range { v${plan.options} .. v${plan.options} }, $ACTIVITY_REQUEST_HOOK
            move-result-object v${plan.options}
        """,
    )
    plan.button.addInstructions(
        plan.labelAt,
        """
            invoke-static/range { v${plan.label} .. v${plan.label} }, $ACTIVITY_LABEL_HOOK
            move-result-object v${plan.label}
        """,
    )
}
