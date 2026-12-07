/*
 * Derived from PrathxmOp/Prathxm-Patches (GPL-3.0) and hardened for Chess.com 4.10.33-googleplay.
 */
package app.zaxor.patches.chess.board

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched
import com.android.tools.smali.dexlib2.iface.Method

private const val BLINDFOLD = "${Constants.EXTENSION_PACKAGE}/board/Blindfold;"
private const val PIECE_VIEW = "Lcom/chess/chessboard/view/viewlayers/PieceView;"
private const val ANIMATED_PIECE = "Lcom/chess/chessboard/view/viewlayers/AnimatedPiece;"

@Suppress("unused")
val blindfoldPatch = patch(
    name = "Blindfold mode",
    description = "Hides all piece sprites on the board while keeping squares, coordinates and legal moves active for blindfold training.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("blindfoldPatched")

        val targets = mutableSetOf<String>()

        classDefByOrNull(ANIMATED_PIECE)?.let { if (it.methods.any { m -> m.isOnDraw() }) targets += it.type }

        classDefByOrNull(PIECE_VIEW)?.fields?.forEach { field ->
            val candidate = classDefByOrNull(field.type) ?: return@forEach
            if (candidate.methods.any { it.isOnDraw() }) {
                targets += candidate.type
            }
        }

        // V2 PiecesView resolved structurally via setPiecesGraphics (version-resilient on 4.10.33+)
        val v2Pieces = classDefByOrNull { classDef ->
            classDef.type.startsWith("Lcom/chess/chessboard/v2/") &&
                classDef.superclass == "Landroid/view/ViewGroup;" &&
                classDef.methods.any { it.name == "setPiecesGraphics" }
        }
        v2Pieces?.fields?.forEach { field ->
            if (!field.type.startsWith("[L")) return@forEach
            val elemType = field.type.substring(1)
            val candidate = classDefByOrNull(elemType) ?: return@forEach
            if (candidate.methods.any { it.isOnDraw() }) {
                targets += candidate.type
            }
        }

        var hooked = 0
        for (type in targets) {
            val def = classDefByOrNull(type) ?: continue
            val clazz = mutableClassDefBy(def)
            val onDraw = clazz.methods.firstOrNull { it.isOnDraw() } ?: continue
            onDraw.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $BLINDFOLD->enabled()Z
                    move-result v0
                    if-eqz v0, :draw
                    return-void
                """,
                ExternalLabel("draw", onDraw.getInstruction(0)),
            )
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("Blindfold: no piece onDraw(Canvas) methods found to hook")
        }
    }
}

private fun Method.isOnDraw(): Boolean =
    implementation != null &&
        name == "onDraw" &&
        returnType == "V" &&
        parameterTypes.size == 1 &&
        parameterTypes[0].toString() == "Landroid/graphics/Canvas;"
