/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.stockfish

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.chess.arrows.arrowsCorePatch
import app.zaxor.patches.chess.misc.extension.extensionHookPatch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched
import app.zaxor.patches.chess.shared.returnString
import java.io.File

private const val ANALYSIS = "${Constants.EXTENSION_PACKAGE}/stockfish/Analysis;"
/** The board's state: a plain data class with the position in field a. */
private const val BOARD_STATE = "Lcom/chess/chessboard/vm/movesinput/y;"
private const val OLD_BOARD = "Lcom/chess/chessboard/view/ChessBoardView;"
private const val V2_BOARD = "Lcom/chess/chessboard/v2/ChessBoardView;"

/** The "Engine build" option's value for every ABI the app has an engine for. */
private const val EVERY_ABI = "every"

/**
 * Shared lightweight board-position hook (no Stockfish binary download).
 * Feeds every board position change to Analysis, Speak Moves TTS, Cloud Eval, and Post-Game FEN Export.
 */
internal val boardPositionHookPatch = patch(
    description = "Hooks classic and V2 ChessBoardView.setPosition() for post-game analysis, Cloud Eval, TTS, and FEN export.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(extensionHookPatch)

    execute {
        val positionType = mutableClassDefBy(V2_BOARD).methods.single {
            it.name == "getPosition" && it.parameterTypes.isEmpty()
        }.returnType

        // The position's FEN: the one no-argument String method of its (obfuscated) interface.
        val position = classDefByOrNull { it.type == positionType }
            ?: throw PatchException("The position type $positionType was not found")
        val fen = position.methods.filter {
            it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" && it.name != "toString"
        }.singleOrNull() ?: throw PatchException("The position's FEN getter was not found")
        mutableClassDefBy(ANALYSIS).methods.first { it.name == "fenMethod" }.returnString(fen.name)

        // Every new position reaches Analysis: the classic board's state setter and V2 board's position setter.
        mutableClassDefBy(OLD_BOARD).methods.single {
            it.name == "setPosition" && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf(BOARD_STATE)
        }.addInstructions(0, "invoke-static/range { p1 .. p1 }, $ANALYSIS->onBoardState(Ljava/lang/Object;)V")
        mutableClassDefBy(V2_BOARD).methods.single {
            it.name == "setPosition" && it.parameterTypes.map { type -> type.toString() } == listOf(positionType)
        }.addInstructions(0, "invoke-static/range { p1 .. p1 }, $ANALYSIS->onPosition(Ljava/lang/Object;)V")
    }
}

@Suppress("unused")
val stockfishPatch = patch(
    name = "Stockfish analysis",
    description = "Stockfish 19 on your phone, offline (arm64-v8a and x86_64): best-move arrows on " +
        "finished games, the analysis boards, the game explorer and Game Review (in a Lichess review, " +
        "on the moves Lichess didn't mark), and an eval bar where chess.com has none of its own. It " +
        "never shows while a game is being played or in puzzles. Patching downloads Stockfish 19 " +
        "(80 MB per engine) while it runs, so it needs internet.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, arrowsCorePatch, boardPositionHookPatch)

    val engineAbi by stringOption(
        key = "stockfishEngine",
        default = EVERY_ABI,
        values = mapOf(
            "Every native ABI in the app" to EVERY_ABI,
            "arm64-v8a (phones and tablets)" to "arm64-v8a",
            "x86_64 (emulators, Windows Subsystem for Android)" to "x86_64",
        ),
        title = "Engine build",
        description = "Which native ABIs get an engine. Every ABI follows whichever build of the app " +
            "is installed; picking one leaves out the other's 80 MB download.",
        required = true,
    )

    val engineArchive by filePathOption(
        key = "stockfishArchive",
        title = "Downloaded Stockfish archive",
        description = "Optional: a Stockfish 19 Android archive downloaded by hand, used instead of " +
            "the download when this device cannot reach GitHub.",
        required = false,
        allowedExtensions = listOf("gz", "tgz"),
    )

    execute {
        val nativeAbis = Engines.abisIn(listApkEntries("lib/"))
        val wanted = engineAbi ?: EVERY_ABI
        val chosen = if (wanted == EVERY_ABI) {
            Engines.abis.filter { it in nativeAbis }.toSet()
        } else {
            if (wanted !in nativeAbis) {
                val has = nativeAbis.sorted().joinToString(", ").ifEmpty { "no lib/ folder" }
                throw PatchException(
                    "The app has no $wanted native code, so there is nothing for Stockfish 19 to run " +
                        "from: it has $has. " +
                        "Pick another Engine build, or leave out Stockfish analysis.",
                )
            }
            setOf(wanted)
        }
        Engines.install(chosen, nativeAbis, engineArchive?.takeIf { it.isNotBlank() }?.let(::File))

        markFeaturePatched("stockfishPatched")
    }
}
