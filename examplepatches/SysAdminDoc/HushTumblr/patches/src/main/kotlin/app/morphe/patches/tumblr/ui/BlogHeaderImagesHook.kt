/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.stringRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.patchLog
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val WHAT = "Dark background color (Hide blog header images)"
internal const val BLOG_HEADER_IMAGES = "$EXTENSION_PACKAGE/ui/BlogHeaderImages;"
internal const val HEADER_SHOWN_HOOK = "$BLOG_HEADER_IMAGES->shown(I)Z"

/** The key a blog's theme keeps its "show the header picture" choice under. */
internal const val SHOW_HEADER_KEY = "show_header_image"

/** The blog page's activity and your own blog's tab, both kept names. */
internal const val BLOG_PAGES_ACTIVITY = "Lcom/tumblr/ui/activity/BlogPagesActivity;"
internal const val OWN_BLOG_TAB = "Lcom/tumblr/ui/fragment/UserBlogPagesDashboardFragment;"

/** The layout of a blog's header: the picture, the avatar, the name, the description and the buttons. */
internal const val BLOG_DETAILS_LAYOUT = "widget_blog_details"
private const val BLOG_LAYOUTS = "Lcom/tumblr/R\$layout;"

private const val JSON_OBJECT = "Lorg/json/JSONObject;"

/** A place a blog's page asks whether to show its header picture: the hook goes in at [index], on the answer in [register]. */
internal class HeaderRead(val method: Method, val index: Int, val register: Int)

/** The places [resolveBlogHeaderReads] found, and the getter they ask. */
internal class HeaderReads(val getter: MethodReference, val reads: List<HeaderRead>)

/**
 * Finds every place a blog's page asks its theme whether to show the header picture, or answers
 * null with a warning, which leaves the pictures and changes nothing else. All or none: a header laid
 * out without its picture under a top bar that still expects one leaves a gap.
 *
 * The question is [BLOG_THEME]'s `()Z` getter of the field its JSON constructor fills from
 * [SHOW_HEADER_KEY]. The places that lay a blog's page out from it are the header view (the one
 * class that inflates [BLOG_DETAILS_LAYOUT]), [BLOG_PAGES_ACTIVITY] around it, [OWN_BLOG_TAB], and
 * the blog theme helper (the class of the static comparison of two themes that names the key), which
 * decides the top bar's picture and whether a header has anything to show. A method that names the
 * key itself is where a theme is compared or saved, so it keeps the real answer, and so do the screens
 * where you edit your own blog's look, which are none of these. In Tumblr 47.4.1.100 the getter is
 * `BlogTheme.q0`, read by `ui/widget/c.j0`, `A0` and `S`, `BlogPagesActivity.c4` and `d4`,
 * `UserBlogPagesDashboardFragment.E5` and `E3`, and `uz2.K`, `g` and `e` (2026-12-05).
 */
internal fun BytecodePatchContext.resolveBlogHeaderReads(): HeaderReads? {
    fun without(why: String): HeaderReads? {
        patchLog.warning("$WHAT: $why, so blog pages keep their header pictures")
        return null
    }
    val theme = classDefByOrNull(BLOG_THEME) ?: return without("there's no $BLOG_THEME")
    val fields = theme.methods
        .filter { it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == JSON_OBJECT }
        .mapNotNull { init ->
            val body = init.instructionList()
            val key = body.indexOfFirst { it.stringRef() == SHOW_HEADER_KEY }
            if (key < 0) return@mapNotNull null
            body.drop(key + 1).firstOrNull { it.opcode == Opcode.IPUT_BOOLEAN }?.fieldRef()
                ?.takeIf { it.definingClass == BLOG_THEME }?.name
        }
        .distinct()
    val field = fields.singleOrNull()
        ?: return without("a blog theme read from JSON keeps $SHOW_HEADER_KEY in ${fields.size} fields instead of one")
    val getters = theme.methods.filter { method ->
        val body = method.instructionList()
        !method.isStatic() && method.hasShape(emptyList(), "Z") && body.size == 2 &&
            body[0].opcode == Opcode.IGET_BOOLEAN && body[0].fieldRef()?.name == field &&
            body[1].opcode == Opcode.RETURN
    }
    val getter = getters.singleOrNull()
        ?: return without("${getters.size} getters answer a blog theme's $SHOW_HEADER_KEY instead of one")

    val headerViews = mutableListOf<String>()
    val helpers = mutableListOf<String>()
    val asked = mutableMapOf<String, MutableList<Method>>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.methods.forEach { method ->
            val body = method.instructionList()
            if (body.any { it.readsBlogDetailsLayout() }) headerViews += owner.type
            if (method.isStatic() && method.parameterTypes.map { it.toString() } == listOf(BLOG_THEME, BLOG_THEME) &&
                SHOW_HEADER_KEY in method.strings()
            ) helpers += owner.type
            if (body.any { it.asks(getter) }) asked.getOrPut(owner.type) { mutableListOf() } += method
        }
    }
    val headerView = headerViews.distinct().singleOrNull()
        ?: return without("${headerViews.distinct().size} classes build a blog's header from $BLOG_DETAILS_LAYOUT instead of one")
    val helper = helpers.distinct().singleOrNull()
        ?: return without("${helpers.distinct().size} classes compare two blog themes' $SHOW_HEADER_KEY instead of one")

    val reads = mutableListOf<HeaderRead>()
    for (owner in listOf(headerView, BLOG_PAGES_ACTIVITY, OWN_BLOG_TAB, helper).distinct()) {
        for (method in asked[owner].orEmpty()) {
            if (SHOW_HEADER_KEY in method.strings()) continue
            val body = method.instructionList()
            for (at in body.indices) {
                if (!body[at].asks(getter)) continue
                val kept = body.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT } as? OneRegisterInstruction ?: continue
                if (at + 2 >= body.size || method.isJumpTarget(at + 2)) {
                    return without("${method.definingClass}->${method.name} jumps past its answer")
                }
                reads += HeaderRead(method, at + 2, kept.registerA)
            }
        }
    }
    if (reads.none { it.method.definingClass == headerView }) return without("the blog header never asks whether to show its picture")
    requireExtensionHook(WHAT, HEADER_SHOWN_HOOK)
    return HeaderReads(getter, reads)
}

/** Hands each answer in [found] to [HEADER_SHOWN_HOOK], which puts its own back in the same register. */
internal fun BytecodePatchContext.hookBlogHeaderReads(found: HeaderReads) {
    // Last first in each method, so an earlier read keeps its index.
    for (read in found.reads.sortedByDescending { it.index }) {
        mutableOf(read.method).addInstructions(
            read.index,
            "invoke-static/range { v${read.register} .. v${read.register} }, $HEADER_SHOWN_HOOK\n" +
                "move-result v${read.register}",
        )
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.readsBlogDetailsLayout(): Boolean =
    opcode == Opcode.SGET && fieldRef()?.let { it.definingClass == BLOG_LAYOUTS && it.name == BLOG_DETAILS_LAYOUT } == true

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.asks(getter: MethodReference): Boolean =
    opcode == Opcode.INVOKE_VIRTUAL && methodRef()?.let {
        it.definingClass == BLOG_THEME && it.name == getter.name && it.returnType == "Z" && it.parameterTypes.isEmpty()
    } == true
