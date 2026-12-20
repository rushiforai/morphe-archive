/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.cricbuzz.patches.menu

import app.cricbuzz.patches.shared.Constants.COMPATIBILITY_CRICBUZZ
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

/**
 * A "Jigar Morphe" row at the top of the More tab.
 *
 * The More screen is Compose. Its row list reaches MoreScreenKt.c as the first parameter (List), and one lambda
 * handles every tap: it logs "clicked item <name>" and switches on the item. Two hooks:
 *
 * 1. The list that reaches MoreScreenKt.c goes through app.jigar.extension.CricbuzzRows.addRow, which prepends the
 *    row (the identity of the row's item is remembered, so the tap needs no field of the model).
 * 2. The tap lambda answers a tap on the row at its very top and returns, so the app's own switch never runs.
 *
 * The tap lambda is found by its unique log string; the screen function by class and shape. Both hooks throw while
 * patching if the shape no longer matches, instead of shipping a silent row.
 */
private const val ROWS = "Lapp/jigar/extension/CricbuzzRows;"
private const val MORE_SCREEN = "Lcom/cricbuzz/android/lithium/app/compose/more/ui/composable/MoreScreenKt;"

/**
 * The Jigar Morphe entry, at the top of the More tab. Unnamed, so it is not a checkbox in Manager: every Cricbuzz patch
 * depends on it, and the entry ships with whichever one is ticked.
 */
internal val moreMenuRowPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_CRICBUZZ)
    dependsOn(menuPatch)

    execute {
        val screen = Fingerprint(
            definingClass = MORE_SCREEN,
            name = "c",
            returnType = "V",
            parameters = listOf(
                "Ljava/util/List;",
                "Lkotlin/jvm/functions/Function2;",
                "Landroidx/compose/ui/Modifier;",
                "F",
                "I",
                "Landroidx/compose/runtime/Composer;",
                "I",
            ),
        ).matchOrNull()?.method ?: throw PatchException("Cricbuzz: the More screen function was not found")

        // p0 is the list; the call site may sit above v15, so the range form is used.
        screen.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, $ROWS->addRow(Ljava/util/List;)Ljava/util/List;
            move-result-object p0
            """.trimIndent(),
        )

        val tap = Fingerprint(
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            strings = listOf("clicked item "),
        ).matchOrNull()?.method ?: throw PatchException("Cricbuzz: the More tap handler was not found")

        if (tap.implementation!!.registerCount - 2 < 1) {
            throw PatchException("Cricbuzz: the More tap handler has no free register")
        }
        // The handler returns kotlin.Unit, whose INSTANCE field R8 renames (f97513a in 16.12.00): referencing it by
        // name compiles and then throws NoSuchFieldError on the first tap. The helper hands back the app's own Unit
        // object (or null when the item is not our row), so no field name is needed.
        tap.addInstructionsWithLabels(
            0,
            """
            invoke-static/range {p1 .. p1}, $ROWS->clicked(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :jigar_not_ours
            return-object v0
            """.trimIndent(),
            ExternalLabel("jigar_not_ours", tap.getInstruction(0)),
        )
    }
}
