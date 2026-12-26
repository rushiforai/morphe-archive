/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.appClassesWithString
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireLocals
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.patches.tumblr.rootmute.dashboardPagePatch
import app.morphe.patches.tumblr.timeline.postBridgePatch
import app.morphe.patches.tumblr.timeline.postIdBridgePatch
import app.morphe.patches.tumblr.timeline.reblogSourceBridgePatch

private const val PATCH = "Open the exact reblog"
private const val EXACT_REBLOG = "$EXTENSION_PACKAGE/timeline/OpenExactReblog;"

internal const val EXACT_REBLOG_HEADER_HOOK = "$EXACT_REBLOG->header(Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val EXACT_REBLOG_OPEN_HOOK = "$EXACT_REBLOG->open(Ljava/lang/Object;Ljava/lang/String;)I"
internal const val POST_HEADER_HOLDER = "Lcom/tumblr/ui/widget/graywater/viewholder/PostHeaderViewHolder;"
/** Where Tumblr says a blog was opened from when a post header's name is tapped. */
internal const val POST_HEADER_SOURCE = "post_header"

/**
 * The header's binder hands the extension each post with the header drawing it, and the tap on the
 * name the post was reblogged from asks the extension first: it opens the reblog itself and Tumblr
 * skips opening the blog. The rule is in `OpenExactReblog`.
 */
@Suppress("unused")
val openExactReblogPatch = bytecodePatch(
    name = PATCH,
    description = "Tapping the blog a post was reblogged from, in its header, opens that reblog instead of the blog's" +
        " newest posts. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch, tumblrExtensionPatch, postBridgePatch, postIdBridgePatch, reblogSourceBridgePatch, dashboardPagePatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("openExactReblog")
        requireStatusMethod("exactReblog")
        val plan = resolveExactReblog()
        plan.binder.addInstructions(0, "invoke-static/range { p1 .. p2 }, $EXACT_REBLOG_HEADER_HOOK")
        val first = plan.opener.getInstruction(0)
        plan.opener.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $EXACT_REBLOG_OPEN_HOOK
                move-result v0
                if-eqz v0, :hush_keep
                return-void
            """,
            ExternalLabel("hush_keep", first),
        )
        enableCapability("exactReblog")
        enableStatus("openExactReblog")
    }
}

/** The header binder's `(post, holder, payloads, position)` and the `(holder, blog)` a name tap runs. */
internal class ExactReblogPlan(val binder: MutableMethod, val opener: MutableMethod)

/**
 * Tumblr 47.7.0.108: `aog` binds a post's header in `n(v0h, PostHeaderViewHolder, List, I)`. Its
 * tap on the name the post was reblogged from runs `z(PostHeaderViewHolder, String)`, which hands
 * the name to the fragment's blog opener with [POST_HEADER_SOURCE]; it's the only method of the
 * binder taking a holder and a name. Found by reading 47.7.0.108 (2026-12-25).
 */
internal fun BytecodePatchContext.resolveExactReblog(): ExactReblogPlan {
    requireExtensionHook(PATCH, EXACT_REBLOG_HEADER_HOOK)
    requireExtensionHook(PATCH, EXACT_REBLOG_OPEN_HOOK)
    fun opens(method: com.android.tools.smali.dexlib2.iface.Method) = !method.isStatic() && method.returnType == "V" &&
        method.parameterTypes.map(CharSequence::toString) == listOf(POST_HEADER_HOLDER, "Ljava/lang/String;") &&
        POST_HEADER_SOURCE in method.strings()
    val owner = appClassesWithString(POST_HEADER_SOURCE).filter { it.methods.any(::opens) }
        .only(PATCH, "the post header's binder")
    val opener = owner.methods.filter(::opens).only(PATCH, "the header's blog name tap")
    val binder = owner.methods.filter { method ->
        val parameters = method.parameterTypes.map(CharSequence::toString)
        !method.isStatic() && method.returnType == "V" && parameters.size == 4 && parameters[0] != "Ljava/lang/Object;" &&
            parameters.drop(1) == listOf(POST_HEADER_HOLDER, "Ljava/util/List;", "I")
    }.only(PATCH, "the post header's bind")
    return ExactReblogPlan(mutableOf(binder), mutableOf(opener).also { it.requireLocals(PATCH, 1) })
}
