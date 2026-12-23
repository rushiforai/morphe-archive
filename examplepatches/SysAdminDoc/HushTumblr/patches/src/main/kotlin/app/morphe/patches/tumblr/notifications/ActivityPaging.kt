/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.notifications

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.tumblr.lookup.appClassesWithString
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.parameterRegisterNumber
import app.morphe.util.isJumpTarget
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Filter activity notifications"
private const val STRING = "Ljava/lang/String;"

internal const val ACTIVITY_EMPTY_HOOK = "$ACTIVITY_FILTER->showsEmpty(Z$STRING)Z"
internal const val ACTIVITY_NEXT_HOOK = "$ACTIVITY_FILTER->nextPage($STRING)$STRING"

/** How the activity screen's state starts when it's written out as text. The class itself is renamed in every build. */
internal const val ACTIVITY_STATE_TEXT = "ActivityNotificationsState(selectedBlog="

/** Where the activity screen's state notes that its list is empty: [at] is right after the answer lands in [empty]. */
internal class ActivityPagingPlan(val state: MutableMethod, val at: Int, val empty: Int, val next: Int)

/**
 * The activity screen's state (`oj` in Tumblr 47.6.0.109, 2026-12-21) works two things out as it's
 * built: whether its list is empty, from one `isEmpty()`, and then whether there's more to load,
 * from its three loading flags and the link to the next page, its one text parameter. The link is
 * already stored by then and only its length is still read, so an answer in its register changes
 * nothing but that second decision.
 */
internal fun BytecodePatchContext.resolveActivityPaging(): ActivityPagingPlan {
    requireExtensionHook(PATCH, ACTIVITY_EMPTY_HOOK)
    requireExtensionHook(PATCH, ACTIVITY_NEXT_HOOK)
    val state = appClassesWithString(ACTIVITY_STATE_TEXT).only(PATCH, "the activity screen's state").methods.filter {
        it.name == "<init>" && !AccessFlags.SYNTHETIC.isSet(it.accessFlags)
    }.only(PATCH, "the activity state's constructor")
    val body = state.instructionList()
    val link = state.parameterTypes.indices.filter { state.parameterTypes[it].toString() == STRING }.only(PATCH, "the activity state's next link")
    val next = state.parameterRegisterNumber(link)
    val asked = body.indices.filter { index ->
        body[index].methodRef()?.let { it.name == "isEmpty" && it.parameterTypes.isEmpty() && it.returnType == "Z" } == true
    }.only(PATCH, "the activity state's empty check")
    val answer = body.getOrNull(asked + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT } as? OneRegisterInstruction
    val uses = body.indices.filter { next in body[it].namedRegisters() }
    val later = uses.filter { it > asked }
    requireShape(PATCH, answer != null && answer.registerA != next && body[asked + 2].opcode == Opcode.IPUT_BOOLEAN &&
        !state.isJumpTarget(asked + 2) && uses.count { it < asked } == 1 && body[uses.first()].opcode == Opcode.IPUT_OBJECT &&
        later.size == 2 && body[later[0]].opcode == Opcode.IF_EQZ && body[later[1]].methodRef()?.name == "length",
        "the activity state doesn't store its next link and then only check that it has one")
    return ActivityPagingPlan(mutableOf(state), asked + 2, answer!!.registerA, next)
}

/** Asks the extension about the empty list, then about the link that decides whether there's more to load. */
internal fun addActivityPaging(plan: ActivityPagingPlan) {
    // The two values aren't side by side, so the call can't be a range. The state's few registers all fit in four bits.
    requireShape(PATCH, plan.empty < 16 && plan.next < 16, "the activity state has too many registers")
    plan.state.addInstructions(
        plan.at,
        """
            invoke-static { v${plan.empty}, v${plan.next} }, $ACTIVITY_EMPTY_HOOK
            move-result v${plan.empty}
            invoke-static { v${plan.next} }, $ACTIVITY_NEXT_HOOK
            move-result-object v${plan.next}
        """,
    )
}
