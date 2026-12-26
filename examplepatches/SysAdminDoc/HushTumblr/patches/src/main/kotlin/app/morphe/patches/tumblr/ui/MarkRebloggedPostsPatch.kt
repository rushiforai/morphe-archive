/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.appClassesWithString
import app.morphe.patches.tumblr.lookup.fieldRef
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
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.patches.tumblr.rootmute.accountIdentityPatch
import app.morphe.patches.tumblr.rootmute.dashboardPagePatch
import app.morphe.patches.tumblr.timeline.postBridgePatch
import app.morphe.patches.tumblr.timeline.postIdBridgePatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val PATCH = "Mark posts you already reblogged"
private const val STRING = "Ljava/lang/String;"
private const val REBLOGGED_POSTS = "$EXTENSION_PACKAGE/timeline/RebloggedPosts;"

internal const val REBLOG_NOTED_HOOK = "$REBLOGGED_POSTS->reblogged(Ljava/lang/String;)V"
internal const val REBLOG_UNDONE_HOOK = "$REBLOGGED_POSTS->unreblogged(Ljava/lang/String;)V"
internal const val REBLOG_MARKED_HOOK = "$REBLOGGED_POSTS->marked(ILjava/lang/Object;Ljava/lang/String;)I"
internal const val REBLOG_LABEL_HOOK = "$REBLOGGED_POSTS->description(Ljava/lang/String;I)Ljava/lang/String;"
/** The key Tumblr keeps the ids of the posts reblogged on this phone under. */
internal const val REBLOG_IDS_KEY = "user_reblog_ids"
/** The string resource the reblog button reads aloud. */
internal const val REBLOG_LABEL = "engagement_reblog_content_description"

/**
 * Tumblr lights the reblog button of a post whose exact id is in its own list of the reblogs made on
 * this phone. This hears each id go in and out of that list, so the extension keeps the post each
 * one goes back to, then lights the button of any reblog of a kept post, adds "reblogged before" to
 * what TalkBack reads, and with the second switch takes those posts off the dashboard through the
 * page hook. The rule is in `RebloggedPosts`.
 */
@Suppress("unused")
val markRebloggedPostsPatch = bytecodePatch(
    name = PATCH,
    description = "Lights the reblog button on any reblog of a post you already reblogged from this phone, and can take" +
        " those posts off your dashboard. The list stays on your phone. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch, tumblrExtensionPatch, postBridgePatch, postIdBridgePatch, accountIdentityPatch, dashboardPagePatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("markRebloggedPosts")
        requireStatusMethod("rebloggedPosts")
        val plan = resolveRebloggedPosts()
        plan.noted.addInstructions(0, "invoke-static { p1 }, $REBLOG_NOTED_HOOK")
        plan.undone.addInstructions(0, "invoke-static { p1 }, $REBLOG_UNDONE_HOOK")
        plan.builder.addInstructions(
            plan.markAt,
            """
                invoke-static { v${plan.result}, v${plan.post}, v${plan.id} }, $REBLOG_MARKED_HOOK
                move-result v${plan.result}
            """,
        )
        plan.button.addInstructions(
            plan.labelAt,
            """
                move-object/from16 v${plan.scratch}, v${plan.state}
                invoke-virtual { v${plan.scratch} }, ${plan.getter}
                move-result v${plan.scratch}
                invoke-static { v${plan.label}, v${plan.scratch} }, $REBLOG_LABEL_HOOK
                move-result-object v${plan.label}
            """,
        )
        enableCapability("rebloggedPosts")
        enableStatus("markRebloggedPosts")
    }
}

/**
 * Where the hooks go. [noted] and [undone] are Tumblr's own add and remove of a reblogged post's id.
 * [builder] makes the reblog button's state: right at [markAt] it has asked whether the id in [id]
 * was reblogged into [result], with the post's card or model in [post]. [button] draws it: at
 * [labelAt] its spoken label is in [label], its state still in [state], and [getter] reads the
 * state's lit flag into the free [scratch].
 */
internal class RebloggedPostsPlan(
    val noted: MutableMethod, val undone: MutableMethod,
    val builder: MutableMethod, val markAt: Int, val result: Int, val post: Int, val id: Int,
    val button: MutableMethod, val labelAt: Int, val label: Int, val state: Int, val scratch: Int, val getter: String,
)

/**
 * Tumblr 47.7.0.108: `a3i` keeps the list under [REBLOG_IDS_KEY], adding in `b`, removing in `f` and
 * asking in `c`. The reblog button's state is built in `rcl.e`, which asks `c` at index 25 and
 * builds `wq8$c(count, reblogged, enabled, ...)` from the answer. The button, Compose's
 * ReblogEngagement (`n2i.k`), lights itself from the state's `f()` and reads its label from
 * [REBLOG_LABEL] at index 440, keeping the state in its parameter throughout. Found by reading
 * 47.7.0.108 (2026-12-25).
 */
internal fun BytecodePatchContext.resolveRebloggedPosts(): RebloggedPostsPlan {
    for (hook in listOf(REBLOG_NOTED_HOOK, REBLOG_UNDONE_HOOK, REBLOG_MARKED_HOOK, REBLOG_LABEL_HOOK)) requireExtensionHook(PATCH, hook)
    // Signing out clears the key too, from a class that keeps no set of its own.
    val list = appClassesWithString(REBLOG_IDS_KEY).filter { owner ->
        owner.methods.any { method -> !method.isStatic() && method.returnType == "Z" && method.instructionList().any { it.methodRef()?.name == "contains" } }
    }.only(PATCH, "the class that keeps Tumblr's reblogged post ids")
    fun calling(result: String, set: String) = list.methods.filter { method ->
        !method.isStatic() && method.parameterTypes.map(CharSequence::toString) == listOf(STRING) && method.returnType == result &&
            method.instructionList().any { it.methodRef()?.let { ref -> ref.definingClass == "Ljava/util/HashSet;" && ref.name == set } == true }
    }.only(PATCH, "the reblogged post ids' $set")
    val noted = calling("V", "add")
    val undone = calling("V", "remove")
    val asked = calling("Z", "contains")

    val button = resolveFooterControl(PATCH, REBLOG_CONTROL)
    requireShape(PATCH, button.isStatic() && button.parameterTypes.isNotEmpty(), "the footer's reblog button takes no state")
    val state = button.parameterTypes.first().toString()
    val getter = litGetter(state)

    val asks = "${asked.definingClass}->${asked.name}(Ljava/lang/String;)Z"
    val builders = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.methods.filterTo(builders) { method ->
            method.isStatic() && method.returnType == state && method.instructionList().any { it.methodRef()?.toString() == asks }
        }
    }
    val builder = builders.only(PATCH, "the method that builds the reblog button's state")
    val body = builder.instructionList()
    val call = body.indices.filter { body[it].methodRef()?.toString() == asks }.only(PATCH, "the reblog state's question")
    val moved = body.getOrNull(call + 1)
    requireShape(PATCH, moved?.opcode == Opcode.MOVE_RESULT, "the reblog state doesn't keep its answer")
    val markAt = call + 2
    val result = (moved as OneRegisterInstruction).registerA
    val id = (body[call] as FiveRegisterInstruction).registerD
    val post = builder.parameterRegisterNumber(0)
    // The post's register can be overwritten with the post's model on the way, which the hook takes as well.
    requireShape(PATCH, body.take(markAt).filter { (it as? OneRegisterInstruction)?.registerA == post && it.opcode != Opcode.INVOKE_VIRTUAL }
        .all { it.opcode == Opcode.MOVE_RESULT_OBJECT || it.opcode == Opcode.CHECK_CAST }, "the reblog state's post can be something else")
    requireShape(PATCH, !builder.isJumpTarget(markAt) && maxOf(result, id, post) <= 15, "the reblog state's answer can't take the hook")

    val drawn = button.instructionList()
    val read = drawn.indices.filter { drawn[it].opcode == Opcode.SGET && drawn[it].fieldRef()?.name == REBLOG_LABEL }
        .only(PATCH, "the reblog button's label")
    val text = (read + 1 until drawn.size).firstOrNull { drawn[it].opcode == Opcode.MOVE_RESULT_OBJECT }
    requireShape(PATCH, text != null && drawn[text - 1].methodRef()?.returnType == STRING, "the reblog button's label isn't read as text")
    val labelAt = text!! + 1
    val label = (drawn[text] as OneRegisterInstruction).registerA
    val stateRegister = button.parameterRegisterNumber(0)
    button.requireParameterIntact(PATCH, 0, listOf(labelAt))
    requireShape(PATCH, !button.isJumpTarget(labelAt) && label <= 15, "the reblog button's label can't take the hook")
    val scratch = button.freeLocalsAt(PATCH, labelAt, 1, reads = listOf(label)).single()
    return RebloggedPostsPlan(
        mutableOf(noted), mutableOf(undone), mutableOf(builder), markAt, result, post, id,
        mutableOf(button), labelAt, label, stateRegister, scratch, getter,
    )
}

/** The getter of [state] answering the first boolean its constructor takes, whether the button is lit. */
private fun BytecodePatchContext.litGetter(state: String): String {
    val type = classDefBy(state)
    val init = type.methods.filter { it.name == "<init>" }.only(PATCH, "the reblog button state's constructor")
    val flag = init.parameterTypes.map(CharSequence::toString).indexOf("Z")
    requireShape(PATCH, flag >= 0, "the reblog button's state takes no boolean")
    val register = init.parameterRegisterNumber(flag)
    val field = init.instructionList().filter { it.opcode == Opcode.IPUT_BOOLEAN && (it as TwoRegisterInstruction).registerA == register }
        .mapNotNull { it.fieldRef() }.only(PATCH, "where the reblog button's state keeps whether it's lit")
    val getter = type.methods.filter { method ->
        !method.isStatic() && method.parameterTypes.isEmpty() && method.returnType == "Z" &&
            method.instructionList().any { it.opcode == Opcode.IGET_BOOLEAN && it.fieldRef() == field }
    }.only(PATCH, "the reblog button state's lit getter")
    return "${getter.definingClass}->${getter.name}()Z"
}
