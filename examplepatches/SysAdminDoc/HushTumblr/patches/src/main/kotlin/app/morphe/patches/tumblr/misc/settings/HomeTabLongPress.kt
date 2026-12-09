/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.tumblr.lookup.appClassesWithString
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.patchLog
import app.morphe.patches.tumblr.ui.isJumpTarget
import com.android.tools.smali.dexlib2.iface.Method

/** What gets each long press on a bottom bar tab, before Tumblr's own code. */
internal const val TAB_LONG_PRESS_HOOK = "$ENTRY->onTabLongPress(Landroid/view/View;)Z"

/** The source Tumblr's bottom bar names when a long press on Explore opens search. */
internal const val EXPLORE_LONG_PRESS = "explore_tab_long_press"

private const val LONG_CLICK_LISTENER = "Landroid/view/View\$OnLongClickListener;"
private const val VIEW = "Landroid/view/View;"
private const val WHAT = "HushTumblr settings (the Home tab's long press)"

/**
 * Tumblr's bottom bar gives every tab one listener for its tap and its long press. The long press is
 * the listener's `onLongClick(View)Z`, the one that opens search on Explore and names
 * [EXPLORE_LONG_PRESS] as it does. Every other tab, Home included, gets true and nothing else.
 * Tumblr 47.4.1.100: `z5i$i`, handed to Home's `dashboard_button_wrapper` by `z5i.s` (2026-12-05).
 */
internal fun BytecodePatchContext.bottomBarLongPresses(): List<Method> =
    appClassesWithString(EXPLORE_LONG_PRESS)
        .filter { LONG_CLICK_LISTENER in it.interfaces }
        .flatMap { owner ->
            owner.methods.filter { method ->
                !method.isStatic() && method.name == "onLongClick" && method.hasShape(listOf(VIEW), "Z") &&
                    EXPLORE_LONG_PRESS in method.strings()
            }
        }

/**
 * Asks [TAB_LONG_PRESS_HOOK] first thing in the bottom bar's long press, with the pressed tab, and
 * returns true when it opened the screen; otherwise Tumblr's own code runs as before. The extension
 * acts only on the Home tab, found by its id, so a reordered bar keeps it. Answers false and changes
 * nothing when this build doesn't have exactly one such long press, or it has no local for the
 * answer, a try block, or a branch onto its first instruction: Home's long press then stays Tumblr's,
 * and the logo, the Settings row, the icon shortcut and App info still open the screen.
 */
internal fun BytecodePatchContext.hookHomeTabLongPress(): Boolean {
    val presses = bottomBarLongPresses()
    val found = presses.singleOrNull() ?: run {
        patchLog.warning("HushTumblr settings: ${presses.size} bottom bar long presses name Explore's search, so a long press on the Home tab doesn't open the settings")
        return false
    }
    val method = mutableOf(found)
    val where = "${method.definingClass}->${method.name}"
    val implementation = method.implementation!!
    // this and the tab take the last two registers; the answer needs one more.
    if (implementation.registerCount < 3 || implementation.tryBlocks.isNotEmpty() || found.isJumpTarget(0)) {
        patchLog.warning("HushTumblr settings: $where has no room for the Home tab's question first, so a long press on the Home tab doesn't open the settings")
        return false
    }
    // Only once there's a site to call it from: a call to a method the extension lacks would crash Tumblr.
    requireExtensionHook(WHAT, TAB_LONG_PRESS_HOOK)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p1 .. p1 }, $TAB_LONG_PRESS_HOOK
            move-result v0
            if-eqz v0, :hush_tumblr
            return v0
        """,
        ExternalLabel("hush_tumblr", method.getInstruction(0)),
    )
    return true
}
