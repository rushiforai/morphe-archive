/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * The list of navigation bar tabs: Store, Games, a third tab (Tools) and Me, added in that order. APKPure ships builds with the
 * same version code whose class names differ, so it is found by the names of its tabs.
 */
private val navigationTabsFingerprint = Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(string("store"), string("thirdTabText"), string("mini_game")),
)

@Suppress("unused")
val hideNavigationTabsPatch = bytecodePatch(
    name = "Hide Games and Tools tabs",
    description = "Removes the Games and Tools tabs from the navigation bar.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Navigation bar")

    execute {
        val method = navigationTabsFingerprint.method
        // The third tab is added by every branch, so Games is at 1 and Tools at 2; the later one goes first.
        method.addInstructions(
            method.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID },
            """
                move-object/from16 v1, p0
                const/4 v0, 0x2
                invoke-virtual { v1, v0 }, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;
                const/4 v0, 0x1
                invoke-virtual { v1, v0 }, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;
            """,
        )
    }
}
