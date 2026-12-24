/*
 * Copyright 2026 PrathxmOp
 * https://github.com/PrathxmOp/Prathxm-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

package dev.hyzor.patches.chesscom.gamereview

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object GameAnalysisPermissionsGetCanCreateFingerprint : Fingerprint(
    definingClass = "Lcom/chess/entities/GameAnalysisPermissions;",
    name = "getCanCreate",
    parameters = listOf(),
    returnType = "Z",
)

internal object GameAnalysisPermissionsGetCanMoveFeedbackFingerprint : Fingerprint(
    definingClass = "Lcom/chess/entities/GameAnalysisPermissions;",
    name = "getCanMoveFeedback",
    parameters = listOf(),
    returnType = "Z",
)

internal object GameAnalysisPermissionsGetCanMoveStrengthFingerprint : Fingerprint(
    definingClass = "Lcom/chess/entities/GameAnalysisPermissions;",
    name = "getCanMoveStrength",
    parameters = listOf(),
    returnType = "Z",
)

internal object GameAnalysisPermissionsGetCanViewAccuracyAndMovesFingerprint : Fingerprint(
    definingClass = "Lcom/chess/entities/GameAnalysisPermissions;",
    name = "getCanViewAccuracyAndMoves",
    parameters = listOf(),
    returnType = "Z",
)

internal object GameAnalysisPermissionsGetCanViewCoachCommentaryFingerprint : Fingerprint(
    definingClass = "Lcom/chess/entities/GameAnalysisPermissions;",
    name = "getCanViewCoachCommentary",
    parameters = listOf(),
    returnType = "Z",
)

/**
 * GameAnalysisRepositoryImpl's entry point: (config, side, coach, skills, depth, engine, Z, Z, Z)
 * -> Flow. 4.10.33 added two more booleans after the ones 4.10.27 had, and the method moved from
 * `a` to `b`; the parameters, not the name, identify it.
 */
internal object GameAnalysisRepositoryGetGameAnalysisFingerprint : Fingerprint(
    definingClass = "Lcom/chess/gamereview/repository/GameAnalysisRepositoryImpl;",
    custom = { method, _ ->
        method.parameterTypes.size == 9 &&
            method.parameterTypes[0] == "Lcom/chess/entities/ComputerAnalysisConfiguration;" &&
            method.parameterTypes.contains("Lcom/chess/entities/AnalysisDepth;") &&
            method.parameterTypes.contains("Lcom/chess/entities/AnalysisEngine;")
    },
)

/** Builds the engine-line preview for a review position: (variants.d, AnalyzedPosition$Eval) -> api type. */
internal object GameReviewV2V0DFingerprint : Fingerprint(
    definingClass = "Lcom/chess/gamereview/v2/",
    parameters = listOf(
        "Lcom/chess/chessboard/variants/",
        "/AnalyzedGameData\$AnalyzedPosition\$Eval;",
    ),
    returnType = "Lcom/chess/gamereview/api/",
)

/** Builds the per-move review item: (AnalyzedPosition, history.i, GameAnalysisPermissions, Z) -> api type. */
internal object GameReviewV2V0JFingerprint : Fingerprint(
    definingClass = "Lcom/chess/gamereview/v2/",
    parameters = listOf(
        "/AnalyzedGameData\$AnalyzedPosition;",
        "Lcom/chess/chessboard/history/",
        "Lcom/chess/entities/GameAnalysisPermissions;",
        "Z",
    ),
    returnType = "Lcom/chess/gamereview/api/",
)

/** GameAnalysisServiceImpl.a(CompatGameIdAndType, continuation): fetches the permissions object. */
internal object GameAnalysisServiceImplGetPermissionsFingerprint : Fingerprint(
    definingClass = "Lcom/chess/net/v1/analysis/",
    name = "a",
    parameters = listOf("Lcom/chess/entities/CompatGameIdAndType;", "L"),
    returnType = "Ljava/lang/Object;",
    custom = { method, classDef ->
        method.implementation != null &&
            !AccessFlags.INTERFACE.isSet(classDef.accessFlags)
    },
)
