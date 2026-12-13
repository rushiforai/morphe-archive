/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.freeLocalsAt
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.patches.pinterest.ui.one
import app.morphe.patches.pinterest.ui.parameters
import app.morphe.util.ControlFlow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

private const val WHAT = "Open boards on All saves"

internal const val SAVES_FIRST = "$EXTENSION_PACKAGE/ads/SavesFirst;"
internal const val STAYS_ON_SAVES_HOOK = "$SAVES_FIRST->staysOnSaves(Ljava/lang/Object;)Z"

/** The board tab enum's entries for Pinterest's recommendations tab and All saves, by the names its code keeps. */
internal const val IDEAS_TAB = "Ideas"
internal const val SAVES_TAB = "Saves"

private const val LIST_CONTAINS = "Ljava/util/List;->contains(Ljava/lang/Object;)Z"

/** The method that moves an open board to a tab, and a local nothing reads at its start. */
internal class SavesFirstTarget(val select: Method, val free: Int)

/** True for an enum with static entries of its own type named [IDEAS_TAB] and [SAVES_TAB]. */
internal fun ClassDef.isBoardTabEnum() = superclass == "Ljava/lang/Enum;" && listOf(IDEAS_TAB, SAVES_TAB).all { name ->
    fields.any { it.name == name && it.type == type && AccessFlags.STATIC.isSet(it.accessFlags) }
}

/**
 * A board's tabs are entries of the enum whose static init names [IDEAS_TAB] and [SAVES_TAB] (on
 * 14.46.0 `Lea6;`, "Make it yours" or "More ideas", then "All saves", then Shop). A board opens on
 * All saves. The tab select is the instance method taking one other argument and a tab, answering
 * nothing, that asks whether the board's tab list holds the tab and reads the tab's place from a
 * (tab)I call (on 14.46.0 `Lsyb0;->q`). Pinterest calls it with the board's default tab when the
 * board loads and when the board's "Show recommendations first" setting comes in, and with that
 * setting on, the default is the recommendations tab. Null when no class names the tab enum. Throws
 * when one does and the select isn't there in that shape, or something jumps to its start.
 */
internal fun BytecodePatchContext.savesFirstOrNull(): SavesFirstTarget? {
    val tabs = classDefByStrings(IDEAS_TAB).filter { it.isBoardTabEnum() }.map { it.type }.distinct().toList()
    if (tabs.isEmpty()) return null
    val tab = tabs.one("$WHAT: the board tab enum")
    val selects = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        for (method in owner.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.name == "<init>" || method.returnType != "V" ||
                method.implementation == null) continue
            val types = method.parameters()
            if (types.size != 2 || types[1] != tab) continue
            val calls = method.calls()
            if (calls.any { "$it" == LIST_CONTAINS } && calls.any { it.returnType == "I" && it.parameters() == listOf(tab) }) {
                selects += method
            }
        }
    }
    val select = selects.one("$WHAT: the board's tab select")
    if (ControlFlow.of(select).normal.any { 0 in it }) {
        throw PatchException("$WHAT: something in ${select.definingClass}->${select.name} jumps to its start")
    }
    return SavesFirstTarget(select, select.freeLocalsAt("$WHAT: the board's tab select", 0, 1, highest = 255).single())
}

/**
 * Hands the tab to [STAYS_ON_SAVES_HOOK] at the select's start. A yes returns before Pinterest moves
 * the board, so it stays where it opened; a no runs Pinterest's select as it was. Goes in once.
 */
internal fun BytecodePatchContext.installSavesFirst(target: SavesFirstTarget) = with(target) {
    val method = mutable(select)
    if (method.calls().any { "$it" == STAYS_ON_SAVES_HOOK }) return@with
    // The tab is the select's last parameter, a reference: one register, the frame's last.
    val tab = select.implementation!!.registerCount - 1
    method.addInstructionsWithLabels(0, """
        invoke-static/range { v$tab .. v$tab }, $STAYS_ON_SAVES_HOOK
        move-result v$free
        if-eqz v$free, :hush_board_tab_kept
        return-void
    """, ExternalLabel("hush_board_tab_kept", method.getInstruction(0)))
}
