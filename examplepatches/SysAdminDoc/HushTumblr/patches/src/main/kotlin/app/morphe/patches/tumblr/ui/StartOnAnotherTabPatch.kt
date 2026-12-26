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
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val WHAT = "Start on another tab"
internal const val START_TAB_HOOK = "$BOTTOM_BAR_TABS->startTab(Landroid/app/Activity;I)I"

/** Tumblr's main screen, a name its manifest keeps. */
internal const val ROOT_ACTIVITY = "Lcom/tumblr/ui/activity/RootActivity;"

/** What the main screen logs when the tab it was told to open on isn't in its list. */
private const val START_TAB_LOG = "Initial tab index "

/**
 * Hands the place of the tab Tumblr opens on to `BottomBarTabs`. Tumblr works that place out in one
 * method of its main screen: it looks up the dashboard's place in its tab list, then lets the
 * intent, a saved screen or the search shortcut name another, and falls back to the dashboard's.
 */
@Suppress("unused")
val startOnAnotherTabPatch = bytecodePatch(
    name = "Start on another tab",
    description = "Opens Tumblr on the tab you pick instead of the dashboard when you start it from its icon. Starts off." +
        " Turn it on in Tumblr settings > HushTumblr > Interface.",
    default = true,
) {
    category("Navigation")
    dependsOn(settingsPatch, tumblrExtensionPatch, bottomBarTabsHookPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("startTab")
        requireStatusMethod("launchTab")
        val hook = resolveStartTab()
        hook.method.addInstructions(
            hook.index,
            """
                invoke-static { p0, v${hook.register} }, $START_TAB_HOOK
                move-result v${hook.register}
            """,
        )
        enableCapability("launchTab")
        enableStatus("startTab")
    }
}

/** The start tab method, the index after the dashboard's place is known, and the register holding it. */
internal class StartTabHook(val method: MutableMethod, val index: Int, val register: Int)

/**
 * The main screen's one `(Bundle)int` method that logs [START_TAB_LOG]. It begins by reading the tab
 * enum's `Dashboard`, asking a static `(tab)int` for its place and keeping the answer (Tumblr
 * 47.7.0.108: `e4`, indexes 0 to 2). The call goes in right after that, on the same register, so
 * both the usual answer and the fallback see the picked tab. Found by reading 47.7.0.108 (2026-12-25).
 */
internal fun BytecodePatchContext.resolveStartTab(): StartTabHook {
    requireExtensionHook(WHAT, START_TAB_HOOK)
    val screen = classDefBy(ROOT_ACTIVITY)
    val method = screen.methods.filter { it.opensOnATab() }.only(WHAT, "the main screen's start tab")
    val body = method.instructionList()
    val tab = body[0].fieldRef()
    val place = body[1].methodRef()
    requireShape(WHAT, body[0].opcode == Opcode.SGET_OBJECT && tab?.name == "Dashboard" && tab.type == tab.definingClass &&
        body[1].opcode == Opcode.INVOKE_STATIC && place?.returnType == "I" &&
        place.parameterTypes.map { it.toString() } == listOf(tab.type) &&
        body[1].namedRegisters() == body[0].namedRegisters() && body[2].opcode == Opcode.MOVE_RESULT,
        "the start tab doesn't begin with the dashboard's place")
    val register = (body[2] as OneRegisterInstruction).registerA
    val self = method.implementation!!.registerCount - 2
    requireShape(WHAT, register < self && self <= 15, "the added call can't name v$register and the screen")
    requireShape(WHAT, !method.isJumpTarget(3), "something in the start tab method jumps past the hook")
    return StartTabHook(mutableOf(method), 3, register)
}

private fun Method.opensOnATab(): Boolean =
    !isStatic() && hasShape(listOf("Landroid/os/Bundle;"), "I") && START_TAB_LOG in strings() && instructionList().size > 3
