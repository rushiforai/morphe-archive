/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.freeLocalsAt
import app.morphe.patches.tumblr.misc.extension.parameterRegisterNumber
import app.morphe.patches.tumblr.misc.extension.requireParameterIntact
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.patches.tumblr.rootmute.accountIdentityPatch
import app.morphe.patches.tumblr.rootmute.dashboardPagePatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Dim seen posts"
private const val LIST = "Ljava/util/List;"
private const val VIEW = "Landroid/view/View;"

internal const val SEEN_ROW_HOOK = "$EXTENSION_PACKAGE/timeline/SeenPosts;->row(Landroid/view/View;Ljava/lang/Object;)V"
internal const val POST_LIST_FRAGMENT = "Lcom/tumblr/ui/fragment/GraywaterFragment;"
internal const val ROW_HOLDER = "Lcom/tumblr/ui/widget/graywater/viewholder/BaseViewHolder;"

/**
 * A post counts as seen once its end was on the dashboard for a second. The next time a dashboard
 * page brings it, its rows are drawn dimmed, or the page hook takes it out before Tumblr shows it.
 * What was seen stays in a private file of its own on the phone. The rule is in `SeenPosts`.
 */
@Suppress("unused")
val dimSeenPostsPatch = bytecodePatch(
    name = PATCH,
    description = "Dims the posts on your dashboard that you scrolled past before, so new ones stand out, or takes them" +
        " out. The list of what you've seen stays on your phone. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch, tumblrExtensionPatch, timelineListHookPatch, postBridgePatch, postIdBridgePatch, accountIdentityPatch, dashboardPagePatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("dimSeenPosts")
        requireStatusMethod("seenPosts")
        val row = resolvePostRow()
        row.binder.addInstructions(
            row.at,
            """
                iget-object v${row.scratch}, v${row.holder}, ${row.view}
                invoke-static { v${row.scratch}, v${row.card} }, $SEEN_ROW_HOOK
            """,
        )
        enableCapability("seenPosts")
        enableStatus("dimSeenPosts")
    }
}

/** Where a post list has filled a row: [at] is right after it read the row's post card into [card]. */
internal class PostRowPlan(val binder: MutableMethod, val at: Int, val holder: Int, val card: Int, val view: String, val scratch: Int)

/**
 * Every post list draws its cards as rows through the one adapter [POST_LIST_FRAGMENT] makes from
 * its posts. The adapter fills a row in the `(holder, position, payloads)` method that hands the
 * work to its parent class first, then reads the row's card once for its own bookkeeping
 * (Tumblr 47.7.0.108: `lpa.R0`, index 7). By then the row holds the post, and the holder's one
 * final view is the row itself. Found by reading 47.7.0.108 (2026-12-25).
 */
internal fun BytecodePatchContext.resolvePostRow(): PostRowPlan {
    requireExtensionHook(PATCH, SEEN_ROW_HOOK)
    var base = classDefBy(ROW_HOLDER)
    while (base.superclass != "Ljava/lang/Object;") base = classDefBy(base.superclass!!)
    val view = base.fields.filter { it.type == VIEW && AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.FINAL.isSet(it.accessFlags) }
        .only(PATCH, "the view a row's holder keeps")
    val binder = classDefBy(POST_LIST_FRAGMENT).methods
        .filter { !it.isStatic() && it.parameterTypes.map(CharSequence::toString) == listOf(LIST) && it.returnType.startsWith("L") }
        .map { it.returnType }.distinct().mapNotNull { classDefByOrNull(it) }.flatMap { it.methods }
        .filter { method ->
            !method.isStatic() && method.hasShape(listOf(ROW_HOLDER, "I", LIST), "V") && method.instructionList().any {
                it.opcode == Opcode.INVOKE_SUPER && it.methodRef()?.hasShape(listOf(base.type, "I", LIST), "V") == true
            }
        }.only(PATCH, "the method a post list fills a row in")
    val body = binder.instructionList()
    val read = body.indices.filter { body[it].methodRef()?.hasShape(listOf("I"), TIMELINE_CARD) == true }
        .only(PATCH, "the row's read of its post card")
    val parent = body.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
    val card = body.getOrNull(read + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
    val at = read + 2
    requireShape(PATCH, card != null && parent < read && !binder.isJumpTarget(at), "the row's post card isn't read right after the row is filled")
    val holder = binder.parameterRegisterNumber(0)
    binder.requireParameterIntact(PATCH, 0, listOf(at))
    val scratch = binder.freeLocalsAt(PATCH, at, 1, reads = listOf(holder, card!!.registerA)).single()
    requireShape(PATCH, holder < 16 && card.registerA < 16, "the added code can't name v$holder and v${card.registerA}")
    return PostRowPlan(mutableOf(binder), at, holder, card.registerA, "${view.definingClass}->${view.name}:${view.type}", scratch)
}
