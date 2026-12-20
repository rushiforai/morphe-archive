/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.chess.patches.stockfish

import app.chess.patches.shared.Constants.COMPATIBILITY_CHESS
import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val OVERLAY = "Lapp/jigar/extension/ChessOverlay;"

private val stockfishFlag = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.chessstockfish") }
    }
}

/**
 * Hooks both ChessBoardView implementations (v2 and legacy view across 4.10.36 & 4.10.38) plus
 * LiveGameV6Activity / HomeActivity lifecycle and SettingsFragment so the inbuilt Stockfish HUD
 * receives exact FEN updates instantaneously with zero OCR or overlay permissions.
 */
@Suppress("unused")
val stockfishLivePatch = bytecodePatch(
    name = "Live Stockfish HUD (Chess)",
    description = "Inbuilt Stockfish HUD with MultiPV arrows, eval bar, opening book, move quality alerts, PGN export, and native/TCP/built-in engines.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHESS)
    dependsOn(menuPatch, stockfishFlag)

    execute {
        var hooked = 0

        Fingerprint(
            definingClass = "Lcom/chess/chessboard/v2/ChessBoardView;",
            name = "setPosition",
            returnType = "V",
            parameters = listOf("Lcom/chess/chessboard/variants/e;"),
        ).matchOrNull()?.method?.let { method ->
            method.addInstructions(
                0,
                "invoke-static/range {p0 .. p1}, $OVERLAY->onBoardPositionV2(Landroid/view/View;Ljava/lang/Object;)V",
            )
            hooked++
        }

        Fingerprint(
            definingClass = "Lcom/chess/chessboard/v2/ChessBoardView;",
            name = "setBoardFlipped",
            returnType = "V",
            parameters = listOf("Z"),
        ).matchOrNull()?.method?.let { method ->
            method.addInstructions(
                0,
                "invoke-static/range {p0 .. p1}, $OVERLAY->onBoardFlipped(Landroid/view/View;Z)V",
            )
            hooked++
        }

        // Legacy view setPosition shifted from movesinput/z (4.10.36) to movesinput/y (4.10.38).
        val legacyPosTypes = listOf(
            "Lcom/chess/chessboard/vm/movesinput/y;",
            "Lcom/chess/chessboard/vm/movesinput/z;",
        )
        for (pt in legacyPosTypes) {
            Fingerprint(
                definingClass = "Lcom/chess/chessboard/view/ChessBoardView;",
                name = "setPosition",
                returnType = "V",
                parameters = listOf(pt),
            ).matchOrNull()?.method?.let { method ->
                method.addInstructions(
                    0,
                    "invoke-static/range {p0 .. p1}, $OVERLAY->onBoardPositionV1(Landroid/view/View;Ljava/lang/Object;)V",
                )
                hooked++
            }
        }

        Fingerprint(
            definingClass = "Lcom/chess/chessboard/view/ChessBoardView;",
            name = "setFlipBoard",
            returnType = "V",
            parameters = listOf("Z"),
        ).matchOrNull()?.method?.let { method ->
            method.addInstructions(
                0,
                "invoke-static/range {p0 .. p1}, $OVERLAY->onBoardFlipped(Landroid/view/View;Z)V",
            )
            hooked++
        }

        Fingerprint(
            definingClass = "Lcom/chess/features/gameplayv6/LiveGameV6Activity;",
            name = "onResume",
            returnType = "V",
            parameters = listOf(),
        ).matchOrNull()?.method?.let { method ->
            method.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $OVERLAY->attachActivity(Landroid/app/Activity;)V",
            )
            hooked++
        }

        Fingerprint(
            definingClass = "Lcom/chess/features/gameplayv6/LiveGameV6Activity;",
            name = "onPause",
            returnType = "V",
            parameters = listOf(),
        ).matchOrNull()?.method?.let { method ->
            method.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $OVERLAY->detachActivity(Landroid/app/Activity;)V",
            )
            hooked++
        }

        val homeWarm = Fingerprint(
            definingClass = "Lcom/chess/home/HomeActivity;",
            name = "onResume",
            returnType = "V",
            parameters = listOf(),
        ).matchOrNull()?.method ?: Fingerprint(
            definingClass = "Lcom/chess/home/HomeActivity;",
            name = "onCreate",
            returnType = "V",
            parameters = listOf("Landroid/os/Bundle;"),
        ).matchOrNull()?.method
        homeWarm?.let { method ->
            method.addInstructions(
                0,
                "invoke-static/range {p0 .. p0}, $OVERLAY->ensureWarm(Landroid/app/Activity;)V",
            )
            hooked++
        }

        Fingerprint(
            definingClass = "Lcom/chess/features/settings/main/SettingsFragment;",
            name = "onViewCreated",
            returnType = "V",
            parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
        ).matchOrNull()?.method?.let { method ->
            method.addInstructions(
                0,
                "invoke-static/range {p1 .. p1}, $OVERLAY->injectSettingsRow(Landroid/view/View;)V",
            )
            hooked++
        }

        check(hooked > 0) { "Chess: no ChessBoardView or Activity hooks matched this build" }
    }
}
