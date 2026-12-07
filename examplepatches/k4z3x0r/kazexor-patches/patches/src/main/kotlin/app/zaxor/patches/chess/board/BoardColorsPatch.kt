/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.board

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched
import app.zaxor.patches.chess.shared.returnString
import app.zaxor.patches.chess.shared.toBinaryName

private const val BOARD_COLORS = "${Constants.EXTENSION_PACKAGE}/board/BoardColors;"

/** toString() of the board theme (background, coordinate colours, highlight colours, pieces). */
internal object ChessBoardThemeToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("ChessBoardTheme(background="),
)

/** toString() of the plain-colour board background. */
internal object DarkAndLightSquaresToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("DarkAndLightSquares(darkSquareColor="),
)

@Suppress("unused")
val boardColorsPatch = patch(
    name = "Board colors",
    description = "Choose the board's square colours: your own, or one of chess.com's colour " +
        "themes, on every board of the app. In Chess X0R → Board colors.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("boardColorsPatched")

        val squares = DarkAndLightSquaresToStringFingerprint.originalClassDef
        val backgroundType = squares.superclass ?: throw PatchException("The board background type was not found")
        mutableClassDefBy(BOARD_COLORS).methods.first { it.name == "squaresClass" }
            .returnString(squares.type.toBinaryName())

        val theme = mutableClassDefBy(ChessBoardThemeToStringFingerprint.originalClassDef)

        // <init>(background, darkSquareCoordinateColor, lightSquareCoordinateColor, ...).
        val constructor = theme.methods.filter {
            it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == backgroundType
        }.maxByOrNull { it.parameterTypes.size } ?: throw PatchException("The board theme constructor was not found")

        // The values are read where the theme is built (the getters are inlined).
        constructor.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $BOARD_COLORS->background(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p1
                    check-cast p1, $backgroundType
                    invoke-static { p2 }, $BOARD_COLORS->darkSquareCoordinates(I)I
                    move-result p2
                    invoke-static { p3 }, $BOARD_COLORS->lightSquareCoordinates(I)I
                    move-result p3
                """,
            )
        }
    }
}
