/*
 * Copyright 2026 PrathxmOp
 * https://github.com/PrathxmOp/Prathxm-Patches
 *
 * Ported into Noam's chess.com patches (GPL-3.0).
 */

package app.showshin.patches.chesscom.gamereview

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
 * GameAnalysisRepositoryImpl's entry point: (config, side, coach, skills, depth, engine, Z[, Z[, Z]]) -> Flow.
 * 4.10.31 added one trailing boolean; 4.10.40 added a third trailing boolean (9 params total).
 */
internal object GameAnalysisRepositoryGetGameAnalysisFingerprint : Fingerprint(
    definingClass = "Lcom/chess/gamereview/repository/GameAnalysisRepositoryImpl;",
    custom = { method, _ ->
        method.parameterTypes.size in 7..9 &&
            method.parameterTypes.contains("Lcom/chess/entities/AnalysisDepth;") &&
            method.parameterTypes.contains("Lcom/chess/entities/AnalysisEngine;")
    },
)

/** Builds the engine-line preview for a review position: (variants.d, AnalyzedPosition$Eval) -> api type. */
internal object GameReviewV2V0DFingerprint : Fingerprint(
    definingClass = "Lcom/chess/gamereview/v2/",
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString().startsWith("Lcom/chess/chessboard/variants/") &&
            method.parameterTypes[1].endsWith("/AnalyzedGameData\$AnalyzedPosition\$Eval;") &&
            method.returnType.startsWith("Lcom/chess/gamereview/api/")
    },
)

/** Builds the per-move review item: (AnalyzedPosition, history.*, GameAnalysisPermissions, Z) -> api type. */
internal object GameReviewV2V0JFingerprint : Fingerprint(
    definingClass = "Lcom/chess/gamereview/v2/",
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[0].endsWith("/AnalyzedGameData\$AnalyzedPosition;") &&
            method.parameterTypes[1].toString().startsWith("Lcom/chess/chessboard/history/") &&
            method.parameterTypes[2] == "Lcom/chess/entities/GameAnalysisPermissions;" &&
            method.parameterTypes[3] == "Z" &&
            method.returnType.startsWith("Lcom/chess/gamereview/api/")
    },
)

/** GameAnalysisServiceImpl.a(CompatGameIdAndType, continuation): fetches the permissions object. */
internal object GameAnalysisServiceImplGetPermissionsFingerprint : Fingerprint(
    definingClass = "Lcom/chess/net/v1/analysis/",
    custom = { method, classDef ->
        method.name == "a" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0] == "Lcom/chess/entities/CompatGameIdAndType;" &&
            method.returnType == "Ljava/lang/Object;" &&
            method.implementation != null &&
            !AccessFlags.INTERFACE.isSet(classDef.accessFlags)
    },
)
