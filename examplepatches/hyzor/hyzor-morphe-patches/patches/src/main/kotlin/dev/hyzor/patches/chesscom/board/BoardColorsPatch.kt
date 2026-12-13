package dev.hyzor.patches.chesscom.board

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import dev.hyzor.patches.chesscom.misc.settings.settingsPatch
import dev.hyzor.patches.chesscom.shared.Constants
import dev.hyzor.patches.chesscom.shared.markFeaturePatched
import dev.hyzor.patches.chesscom.shared.returnString
import dev.hyzor.patches.chesscom.shared.toBinaryName
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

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

/**
 * The app's own theme screen (More → Theme), where the boards this patch replaces are chosen.
 * Its Compose screen cannot be told about the replacement, so the extension says it in a toast
 * while the feature is on.
 */
internal object ThemeSettingsOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/chess/features/more/themes/settings/ThemeSettingsActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * A board tile on that screen: the Compose click callback, which stores the choice in the screen's
 * state and then saves it. 4.10.36 wraps the board in a themes/m0\$b item (the Pieces tile takes
 * the same erased type), so the onBoardSelected work inside the method is what tells the board
 * callback from the pieces one. While Board colors replaces every board it must do nothing — a
 * tile that still took the choice would leave the user with a selection that does not draw.
 */
internal object BoardThemeClickFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/chess/themes/m0\$b;"),
    custom = { method, classDef ->
        classDef.superclass == "Lkotlin/jvm/internal/FunctionReferenceImpl;" &&
            classDef.type.startsWith("Lcom/chess/features/more/themes/settings/ThemeSettingsScreenKt$") &&
            method.implementation?.instructions?.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type
                    ?.contains("onBoardSelected") == true
            } == true
    },
)

@Suppress("unused")
val boardColorsPatch = patch(
    name = "Board colors",
    description = "Choose the board's square colours: your own, or one of chess.com's colour " +
        "themes, on every board of the app. Switch it off to use the app's own boards (More → " +
        "Theme → Board). In hyzor's Patches → Board colors.",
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

        // While the feature is on, the app's own theme screen draws these colours on every board
        // it lists, so the extension says so when the screen opens...
        val themeSettings = mutableClassDefBy(ThemeSettingsOnCreateFingerprint.originalClassDef)
            .methods.single {
                it.name == "onCreate" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
            }
        themeSettings.addInstructions(0, "invoke-static { }, $BOARD_COLORS->noticeStockThemes()V")

        // ...and its board tiles do nothing, rather than taking a choice the board will not show.
        val boardTile = mutableClassDefBy(BoardThemeClickFingerprint.originalClassDef).methods.single {
            it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("Lcom/chess/themes/m0\$b;")
        }
        boardTile.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p1 }, $BOARD_COLORS->blockStockBoardSelection(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :morphe_board_colors_replaces
                return-void
            """,
            ExternalLabel("morphe_board_colors_replaces", boardTile.getInstruction(0)),
        )
    }
}
