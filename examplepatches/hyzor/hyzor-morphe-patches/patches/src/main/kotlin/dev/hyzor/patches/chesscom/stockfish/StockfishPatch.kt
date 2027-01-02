package dev.hyzor.patches.chesscom.stockfish

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import dev.hyzor.patches.chesscom.misc.settings.settingsPatch
import dev.hyzor.patches.chesscom.shared.Constants
import dev.hyzor.patches.chesscom.shared.markFeaturePatched
import dev.hyzor.patches.chesscom.shared.returnString
import java.io.File

private const val ANALYSIS = "${Constants.EXTENSION_PACKAGE}/stockfish/Analysis;"
/** The board's state: a plain data class with the position in field a. 4.10.42 renamed y to z. */
private const val BOARD_STATE = "Lcom/chess/chessboard/vm/movesinput/z;"
private const val OLD_BOARD = "Lcom/chess/chessboard/view/ChessBoardView;"
private const val V2_BOARD = "Lcom/chess/chessboard/v2/ChessBoardView;"

/** The "Engine build" option's automatic value: this device's ABI, or every ABI off-device. */
private const val AUTO_ABI = "auto"
/** The "Engine build" option's value for every ABI the app has an engine for. */
private const val EVERY_ABI = "every"

@Suppress("unused")
val stockfishPatch = patch(
    name = "Stockfish analysis",
    description = "Stockfish 19 on your phone, offline (arm64-v8a, armeabi-v7a and x86_64): " +
        "best-move arrows on finished games, the analysis boards, the game explorer and Game Review " +
        "(in a Lichess review, on the moves Lichess didn't mark), and an eval bar where chess.com has " +
        "none of its own. It never shows while a game is being played or in puzzles. Patching downloads " +
        "Stockfish 19 (80 MB per engine) while it runs, so it needs internet.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    val engineAbi by stringOption(
        key = "stockfishEngine",
        default = AUTO_ABI,
        values = mapOf(
            "Automatic (this device)" to AUTO_ABI,
            "Every native ABI in the app" to EVERY_ABI,
            "arm64-v8a (64-bit ARM phones and tablets)" to "arm64-v8a",
            "armeabi-v7a (32-bit ARM phones and tablets)" to "armeabi-v7a",
            "x86_64 (emulators, Windows Subsystem for Android)" to "x86_64",
        ),
        title = "Engine build",
        description = "Which native ABIs get an engine. Automatic picks this device's ABI when patching " +
            "on the phone, and falls back to every ABI in the app off-device, where the target is " +
            "unknown. Picking one leaves out the other 80 MB downloads.",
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
        val wanted = engineAbi ?: AUTO_ABI
        val chosen = when (wanted) {
            AUTO_ABI -> Engines.automaticAbis(nativeAbis)
            EVERY_ABI -> Engines.abis.filter { it in nativeAbis }.toSet()
            else -> {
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
        }
        Engines.install(chosen, nativeAbis, engineArchive?.takeIf { it.isNotBlank() }?.let(::File))

        markFeaturePatched("stockfishPatched")

        val positionType = mutableClassDefBy(V2_BOARD).methods.single {
            it.name == "getPosition" && it.parameterTypes.isEmpty()
        }.returnType

        // The position's FEN: the one no-argument String method of its (obfuscated) interface.
        val position = classDefByOrNull(positionType)
            ?: throw PatchException("The position type $positionType was not found")
        val fen = position.methods.filter {
            it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" && it.name != "toString"
        }.singleOrNull() ?: throw PatchException("The position's FEN getter was not found")
        mutableClassDefBy(ANALYSIS).methods.first { it.name == "fenMethod" }.returnString(fen.name)

        // Every new position reaches the analysis: the board on screen takes its state, and the
        // newer v2 board's own setter (archived games).
        mutableClassDefBy(OLD_BOARD).methods.single {
            it.name == "setPosition" && it.returnType == "V" &&
                it.parameterTypes.map { type -> type.toString() } == listOf(BOARD_STATE)
        }.addInstructions(0, "invoke-static/range { p1 .. p1 }, $ANALYSIS->onBoardState(Ljava/lang/Object;)V")
        mutableClassDefBy(V2_BOARD).methods.single {
            it.name == "setPosition" && it.parameterTypes.map { type -> type.toString() } == listOf(positionType)
        }.addInstructions(0, "invoke-static/range { p1 .. p1 }, $ANALYSIS->onPosition(Ljava/lang/Object;)V")
    }
}
