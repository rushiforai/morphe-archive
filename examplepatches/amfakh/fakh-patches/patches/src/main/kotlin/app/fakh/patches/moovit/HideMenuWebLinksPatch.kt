/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.moovit

import app.fakh.patches.moovit.shared.Constants.COMPATIBILITY_MOOVIT
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/** The menu's refresh, which reads the server's WEB_PAGES list and adds one row per page. */
private val menuWebPagesFingerprint = Fingerprint(
    definingClass = "Lcom/moovit/app/general/more/DrawerFragment;",
    filters = listOf(string("WEB_PAGES")),
)

@Suppress("unused")
val hideMenuWebLinksPatch = bytecodePatch(
    name = "Hide menu web links",
    description = "Removes the web links the server adds to the menu, such as the eSIM offer and Improve your city.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    category("Ads & promotions")

    execute {
        val method = menuWebPagesFingerprint.method
        val adds = method.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                (instruction as ReferenceInstruction).reference.toString() == "Landroid/view/ViewGroup;->addView(Landroid/view/View;)V"
        }.map { it.index }
        // With no row added, the container sees no children and the app hides it itself.
        if (adds.size != 1) throw PatchException("Moovit: expected 1 addView in the menu web pages, found ${adds.size}")
        method.replaceInstruction(adds.single(), "nop")
    }
}
