package app.showshin.patches.chesscom.lichesspuzzle

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.showshin.patches.chesscom.misc.settings.settingsPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.markFeaturePatched
import app.showshin.patches.chesscom.shared.getterForLabel
import app.showshin.patches.chesscom.shared.returnString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PUZZLES = "${Constants.EXTENSION_PACKAGE}/lichesspuzzle/LichessPuzzles;"
private const val SETTINGS_COMBINE =
    "Lcom/chess/features/settings/puzzles/PuzzlesSettingsViewModel\$special\$\$inlined\$combine\$1\$1\$1;"
// 4.10.23's Classic puzzle layout: the state the rating box reads, its rating graph and the
// graph's points. The constructor parameter lists identify them, not the short names.
private const val CLASSIC_STATE = "Lcom/chess/features/puzzles/rated/ui/h0\$a;"
private const val RATING_HISTORY = "Lcom/chess/features/puzzles/rated/ui/l;"
private const val RATING_POINT = "Lcom/chess/features/puzzles/rated/ui/m;"
// 4.10.27 shifted them to l0$a (state), p (graph) and q (point).
private const val CLASSIC_STATE_41027 = "Lcom/chess/features/puzzles/rated/ui/l0\$a;"
private const val RATING_HISTORY_41027 = "Lcom/chess/features/puzzles/rated/ui/p;"
private const val RATING_POINT_41027 = "Lcom/chess/features/puzzles/rated/ui/q;"
private const val PUZZLES_TAB = "Lcom/chess/features/puzzles/home/ui/HomePuzzlePathRootContentKt;"
private const val BUTTON_SIZE = "Lcom/chess/palette/core/style/ButtonSize;"
private const val MENU_LISTENER = "Lcom/chess/palette/components/menu/a;"
private const val BIG_BUTTON_CLICK =
    "Lcom/chess/palette/components/menu/PathRootMenuKt\$PathRootMenu\$4\$6\$4\$primaryCtaButton\$1\$1\$1;"
private const val PUZZLES_MENU_SCREEN = "Lcom/chess/features/puzzles/home/"
private const val MODE = "Lcom/chess/navigationinterface/PathPuzzlesMode;"
private const val REPOSITORY = "Lcom/chess/internal/puzzles/RatedPuzzleRepositoryImpl;"
private const val SOURCE = "Lcom/chess/features/puzzles/db/model/ProblemSource;"
private const val SOLUTION = "Lcom/chess/features/puzzles/db/model/m;"
private const val SOLUTION_41027 = "Lcom/chess/features/puzzles/db/model/l;"
private const val TACTICS_PROBLEM = "Lcom/chess/net/model/TacticsProblem;"
private const val PATH_RESULT = "Lchesscom/puzzles/v1/PuzzlePathResult;"
// 4.10.29 wraps the path result in a sealed interface before the score model takes it.
private const val PATH_RESULT_WRAPPER = "Lcom/chess/net/v1/path/a;"
private const val RATING = "Lchesscom/puzzles/v1/Rating;"
private const val SETTINGS_LOADED = "Lcom/chess/features/puzzles/rated/p0\$l0;"
// 4.10.29 moved the SettingsAndCoachLoaded state into r$m0.
private const val SETTINGS_LOADED_41029 = "Lcom/chess/features/puzzles/rated/r\$m0;"
private const val PUZZLE_SETTINGS = "Lcom/chess/features/puzzles/rated/api/PuzzleSettings;"
private const val PATH_STATS = "Lcom/chess/features/path/ui/v4;"
private const val PATH_STATS_41027 = "Lcom/chess/features/path/ui/t2;"
// 4.10.28 gave t2 to an unrelated class and moved the path stats to r2.
private const val PATH_STATS_41028 = "Lcom/chess/features/path/ui/r2;"
// 4.10.29 gave r2 to an unrelated class and moved the path stats to v2.
private const val PATH_STATS_41029 = "Lcom/chess/features/path/ui/v2;"
// 4.10.31 swaps them back around: r2 is the path stats again and v2 is a screen model.
private const val PATH_STATS_41031 = "Lcom/chess/features/path/ui/r2;"
private const val RATING_STATS = "Lcom/chess/features/puzzles/db/model/o;"
private const val RATING_STATS_41027 = "Lcom/chess/features/puzzles/db/model/n;"
private const val STATS_LOADED = "Lcom/chess/features/puzzles/rated/p0\$q0;"
// 4.10.29 moved the state that fills the missing stats into r$r0.
private const val STATS_LOADED_41029 = "Lcom/chess/features/puzzles/rated/r\$r0;"
private const val VIEW_MODEL = "Lcom/chess/features/puzzles/rated/RatedPuzzlesGameViewModel;"
private const val PATH_REPOSITORY = "Lcom/chess/features/path/data/PathProgressRepositoryImpl;"
private const val PUZZLE_SERVICE = "Lcom/chess/features/puzzles/api/h;"
private const val GUEST_STORE = "Lcom/chess/internal/puzzles/r2;"
private const val HOME_PUZZLES_VM = "Lcom/chess/features/puzzles/home/menu/HomePuzzlesMenuViewModel;"
private const val HOME_PUZZLES_REFRESH =
    "Lcom/chess/features/puzzles/home/menu/HomePuzzlesMenuViewModel\$refreshData\$2;"
private const val HOME_PUZZLES_RESUME =
    "Lcom/chess/features/puzzles/home/menu/HomePuzzlesMenuViewModel\$refreshDailyPuzzleFab\$2;"
private const val HUB_STATE = "Lcom/chess/features/puzzles/home/ui/y1;"
private const val HUB_PATH = "Lcom/chess/features/puzzles/home/ui/z1;"
private const val HUB_USER = "Lcom/chess/features/puzzles/home/ui/a2;"
// 4.10.23 renamed the hub state types: o0 (state), q0 (path), p0 (user).
private const val HUB_STATE_41023 = "Lcom/chess/features/puzzles/home/ui/o0;"
private const val HUB_PATH_41023 = "Lcom/chess/features/puzzles/home/ui/q0;"
private const val HUB_USER_41023 = "Lcom/chess/features/puzzles/home/ui/p0;"
// 4.10.27 dropped the leading boolean from the state: i0 (state), o0 (path), n0 (user).
private const val HUB_STATE_41027 = "Lcom/chess/features/puzzles/home/ui/i0;"
private const val HUB_PATH_41027 = "Lcom/chess/features/puzzles/home/ui/o0;"
private const val HUB_USER_41027 = "Lcom/chess/features/puzzles/home/ui/n0;"
// 4.10.28 turned i0 into the state interface; the data class is j0, with the leading boolean
// back: j0 (state), o0 (path), p0 (user).
private const val HUB_STATE_41028 = "Lcom/chess/features/puzzles/home/ui/j0;"
private const val HUB_PATH_41028 = "Lcom/chess/features/puzzles/home/ui/o0;"
private const val HUB_USER_41028 = "Lcom/chess/features/puzzles/home/ui/p0;"
// 4.10.29 keeps the j0 state class but moves the path and user models: j0 (state), m0 (path),
// n0 (user).
private const val HUB_STATE_41029 = "Lcom/chess/features/puzzles/home/ui/j0;"
private const val HUB_PATH_41029 = "Lcom/chess/features/puzzles/home/ui/m0;"
private const val HUB_USER_41029 = "Lcom/chess/features/puzzles/home/ui/n0;"
// 4.10.31 renumbered the Rated puzzles screens: the Classic layout state is o0$a, its rating
// graph r and the graph's points s. The screen states moved from r$m0/r$r0 to t$m0/t$r0.
private const val CLASSIC_STATE_41031 = "Lcom/chess/features/puzzles/rated/ui/o0\$a;"
private const val RATING_HISTORY_41031 = "Lcom/chess/features/puzzles/rated/ui/r;"
private const val RATING_POINT_41031 = "Lcom/chess/features/puzzles/rated/ui/s;"
private const val SETTINGS_LOADED_41031 = "Lcom/chess/features/puzzles/rated/t\$m0;"
private const val STATS_LOADED_41031 = "Lcom/chess/features/puzzles/rated/t\$r0;"
// 4.10.40 grew the hub state to 19 parameters (g0, user k0, path j0), moved path stats to q3,
// moved Classic layout to y0$a (graph t, point u) and screen states to r$n0 / r$s0.
private const val HUB_STATE_41040 = "Lcom/chess/features/puzzles/home/ui/g0;"
private const val HUB_PATH_41040 = "Lcom/chess/features/puzzles/home/ui/j0;"
private const val HUB_USER_41040 = "Lcom/chess/features/puzzles/home/ui/k0;"
private const val CLASSIC_STATE_41040 = "Lcom/chess/features/puzzles/rated/ui/y0\$a;"
private const val RATING_HISTORY_41040 = "Lcom/chess/features/puzzles/rated/ui/t;"
private const val RATING_POINT_41040 = "Lcom/chess/features/puzzles/rated/ui/u;"
private const val SETTINGS_LOADED_41040 = "Lcom/chess/features/puzzles/rated/r\$n0;"
private const val STATS_LOADED_41040 = "Lcom/chess/features/puzzles/rated/r\$s0;"
private const val PATH_STATS_41040 = "Lcom/chess/features/path/ui/q3;"
private const val UNIT = "sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;\nreturn-object v0"
private const val NOTHING = "const/4 v0, 0x0\nreturn-object v0"

private val lichessPuzzlesResourcePatch = patch(
    description = "Adds the Puzzles tab button's text.",
) {
    execute {
        document("res/values/strings.xml").use { document ->
            document.documentElement.appendChild(
                document.createElement("string").apply {
                    setAttribute("name", "morphe_lichess_puzzles")
                    textContent = "Puzzles from Lichess"
                },
            )
        }
    }
}

private val Instruction.methodReference get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.fieldReference get() = (this as? ReferenceInstruction)?.reference as? FieldReference

/** "Lcom/x/Y;" as Class.forName wants it. */
private fun String.javaName() = substring(1, length - 1).replace('/', '.')

@Suppress("unused")
val lichessPuzzlesPatch = bytecodePatch(
    name = "Lichess Puzzles",
    description = "Puzzles from Lichess becomes the Puzzles tab's big button, with chess.com's Solve " +
        "Puzzles above it. Lichess's puzzles play in chess.com's own puzzle screen (board, coach, sounds), " +
        "rated on the phone the way Lichess rates them; nothing is sent to chess.com.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, lichessPuzzlesResourcePatch)

    execute {
        markFeaturePatched("lichessPuzzlesPatched")
        val names = mutableClassDefBy(PUZZLES).methods
        fun name(stub: String, value: String) = names.first { it.name == stub }.returnString(value)

        // 4.10.27 renamed several obfuscated puzzle models; its Classic layout state (l0$a) is the
        // marker, since the hub's short names overlap the older builds' unrelated classes.
        val v41027 = classDefByOrNull(CLASSIC_STATE_41027) != null
        // 4.10.28 keeps the 4.10.27 puzzle models but turns the hub state into an interface, so
        // the 4.10.27 marker above stays true there. Only the data class tells the builds apart.
        val v41028 = classDefByOrNull(HUB_STATE_41028)?.methods?.any { method ->
            method.name == "<init>" && method.parameterTypes.size == 14 &&
                method.parameterTypes[5].toString() == HUB_USER_41028 &&
                method.parameterTypes[6].toString() == HUB_PATH_41028
        } == true
        // 4.10.29 keeps j0 and the 4.10.27 puzzle models, but the hub state grew to 17 parameters
        // and the path and user models moved to m0 and n0.
        val v41029 = classDefByOrNull(HUB_STATE_41029)?.methods?.any { method ->
            method.name == "<init>" && method.parameterTypes.size == 17 &&
                method.parameterTypes[6].toString() == HUB_USER_41029 &&
                method.parameterTypes[7].toString() == HUB_PATH_41029
        } == true
        // 4.10.31 keeps the 4.10.29 hub state and the 4.10.27 puzzle models, but renumbered the
        // Rated puzzles screens: t$m0/t$r0 replace r$m0/r$r0, and the Classic layout moved to o0$a
        // (which in 4.10.29 was the screen state). The short names collide across builds, so the
        // settings state is identified by its exact constructor: settings, coach, mode, Rive.
        val v41031 = classDefByOrNull(SETTINGS_LOADED_41031)?.methods?.any { method ->
            method.name == "<init>" &&
                method.parameterTypes.map(CharSequence::toString) ==
                listOf(PUZZLE_SETTINGS, "Lcom/chess/coach/Coach;", MODE, "Lapp/rive/RiveFileSource;")
        } == true
        // 4.10.40+ moved the settings state to r$n0 and grew the hub state to 19 parameters
        // (g0/k0/j0 on build 280190, h0/l0/k0 on build 280191). Resolve hub state and PathUserStats
        // dynamically by their toString() markers so R8 renumbering across hotfixes keeps working.
        fun findByToString(pkgPrefix: String, marker: String): String? {
            var found: String? = null
            classDefForEach { classDef ->
                if (found != null || !classDef.type.startsWith(pkgPrefix)) return@classDefForEach
                if (classDef.methods.any { m ->
                        m.name == "toString" && m.implementation?.instructions?.any { ins ->
                            ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains(marker) == true
                        } == true
                    }
                ) found = classDef.type
            }
            return found
        }
        val hubPath41040 = findByToString("Lcom/chess/features/puzzles/home/ui/", "PathUiModel(tierList=")
        var hubState41040: String? = null
        var hubUser41040: String? = null
        var hubArity41040 = 19
        var hubPathIndex41040 = 7
        var hubUserIndex41040 = 6
        if (hubPath41040 != null) {
            classDefForEach { classDef ->
                if (hubState41040 != null || !classDef.type.startsWith("Lcom/chess/features/puzzles/home/ui/")) return@classDefForEach
                val ctor = classDef.methods.firstOrNull { method ->
                    method.name == "<init>" && method.parameterTypes.size >= 18 &&
                        method.parameterTypes.any { it.toString() == hubPath41040 }
                } ?: return@classDefForEach
                val params = ctor.parameterTypes.map(CharSequence::toString)
                val pIdx = params.indexOf(hubPath41040)
                if (pIdx > 0) {
                    hubState41040 = classDef.type
                    hubUser41040 = params[pIdx - 1]
                    hubArity41040 = params.size
                    hubPathIndex41040 = pIdx
                    hubUserIndex41040 = pIdx - 1
                }
            }
        }
        val v41040 = classDefByOrNull(SETTINGS_LOADED_41040)?.methods?.any { method ->
            method.name == "<init>" &&
                method.parameterTypes.map(CharSequence::toString) ==
                listOf(PUZZLE_SETTINGS, "Lcom/chess/coach/Coach;", MODE, "Lapp/rive/RiveFileSource;")
        } == true && hubState41040 != null
        val pathStats41040 = if (v41040) {
            findByToString("Lcom/chess/features/path/ui/", "PathUserStats(xp=") ?: PATH_STATS_41040
        } else PATH_STATS_41040
        val classicStateType = when {
            v41040 -> CLASSIC_STATE_41040
            v41031 -> CLASSIC_STATE_41031
            v41027 -> CLASSIC_STATE_41027
            else -> CLASSIC_STATE
        }
        val ratingHistoryType = when {
            v41040 -> RATING_HISTORY_41040
            v41031 -> RATING_HISTORY_41031
            v41027 -> RATING_HISTORY_41027
            else -> RATING_HISTORY
        }
        val ratingPointType = when {
            v41040 -> RATING_POINT_41040
            v41031 -> RATING_POINT_41031
            v41027 -> RATING_POINT_41027
            else -> RATING_POINT
        }
        val solutionType = if (v41040 || v41031 || v41027) SOLUTION_41027 else SOLUTION
        val ratingStatsType = if (v41040 || v41031 || v41027) RATING_STATS_41027 else RATING_STATS
        val pathStatsType = when {
            v41040 -> pathStats41040
            v41031 -> PATH_STATS_41031
            v41029 -> PATH_STATS_41029
            v41028 -> PATH_STATS_41028
            v41027 -> PATH_STATS_41027
            classDefByOrNull(PATH_STATS) != null -> PATH_STATS
            else -> "Lcom/chess/features/path/ui/o2;"
        }
        // The extension constructs the rating summary and the graph's points, so it needs the
        // obfuscated model names of this build.
        name("ratingStatsClass", ratingStatsType.javaName())
        name("ratingPointClass", ratingPointType.javaName())

        // An enum constant's field, from the name its static initialiser gives it.
        fun enumField(type: String, constant: String): String {
            val instructions = mutableClassDefBy(type).methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
            val at = instructions.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == constant }
            return instructions.drop(at).firstNotNullOfOrNull { instruction ->
                instruction.fieldReference?.takeIf { instruction.opcode == Opcode.SPUT_OBJECT && it.type == type }?.name
            } ?: throw PatchException("$type.$constant was not found")
        }

        // The big button calls the menu listener's method that chess.com's own click lambda calls.
        val click = mutableClassDefBy(BIG_BUTTON_CLICK).methods
            .filter { it.name == "invoke" && it.parameterTypes.isEmpty() }
            .firstNotNullOfOrNull { method ->
                method.implementation?.instructions?.firstNotNullOfOrNull { instruction ->
                    instruction.methodReference?.takeIf {
                        instruction.opcode == Opcode.INVOKE_INTERFACE && it.definingClass == MENU_LISTENER
                    }?.name
                }
            } ?: throw PatchException("The big button's click was not found")
        name("solveMethod", click)

        // The Puzzles tab's listener: remembered when made, and its big-button click opens chess.com's
        // puzzle screen in guest mode, as Solve Puzzles does for a guest (or settings, with no
        // puzzles downloaded yet).
        fun findListeners(prefix: String): List<String> {
            val found = mutableListOf<String>()
            classDefForEach { classDef ->
                if (classDef.type.startsWith(prefix) && classDef.interfaces.isNotEmpty() &&
                    classDef.methods.any { it.name == click && it.parameterTypes.isEmpty() && it.returnType == "V" }
                ) found += classDef.type
            }
            return found
        }
        // 4.10.18 has the menu screen listener; 4.10.23 moved it to home/ui.
        val listeners = findListeners("Lcom/chess/features/puzzles/home/menu/HomePuzzlesMenuScreenKt\$")
            .takeIf { it.size == 1 } ?: findListeners(PUZZLES_MENU_SCREEN)
        val listener = mutableClassDefBy(listeners.singleOrNull() ?: throw PatchException("Puzzles tab listeners: $listeners"))
        val solvePuzzles = listener.methods.single { it.name == click && it.parameterTypes.isEmpty() && it.returnType == "V" }
        val solveCode = solvePuzzles.implementation!!.instructions.toList()
        val navigate = solveCode.firstNotNullOfOrNull { instruction ->
            instruction.methodReference?.takeIf {
                instruction.opcode == Opcode.INVOKE_INTERFACE && it.parameterTypes.size == 2 &&
                    it.parameterTypes[0] == "Landroidx/fragment/app/FragmentActivity;" &&
                    it.parameterTypes[1] == "Lcom/chess/navigationinterface/NavigationDirections;"
            }
        } ?: throw PatchException("Solve Puzzles' navigation was not found")
        // The interface that navigation goes through: the runtime finds the router by it, which
        // works whether the listener keeps the router in its own fields or in a holder.
        name("routerClass", navigate.definingClass.javaName())
        val directions = solveCode.firstNotNullOfOrNull { instruction ->
            instruction.methodReference?.takeIf {
                val params = it.parameterTypes.map(CharSequence::toString)
                instruction.opcode == Opcode.INVOKE_DIRECT && it.name == "<init>" &&
                    (params == listOf(MODE) || params == listOf(MODE, "I"))
            }?.definingClass
        } ?: throw PatchException("Solve Puzzles' screen was not found")
        // The click is handled in Java: the listener's router and activity are found with their
        // public fields at runtime, so the two versions' different listener layouts (4.10.18 keeps
        // them on the listener, 4.10.23 delegates to a holder) do not need separate smali.
        val guestMode = enumField(MODE, "GUEST")
        solvePuzzles.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                const-string v2, "$directions"
                const-string v3, "$guestMode"
                invoke-static { v0, v2, v3 }, $PUZZLES->interceptBigButton(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Z
                move-result v1
                if-eqz v1, :morphe_solve_puzzles
                return-void
            """,
            ExternalLabel("morphe_solve_puzzles", solvePuzzles.getInstruction(0)),
        )
        listener.methods.filter { it.name == "<init>" }.forEach { constructor ->
            constructor.implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.sortedDescending()
                .forEach { index ->
                    constructor.addInstructions(index, "invoke-static { p0 }, $PUZZLES->onListener(Ljava/lang/Object;)V")
                }
        }

        val guestSource = enumField(SOURCE, "RATED_GUEST")

        // The repository: guest puzzles are Lichess's, and their results are scored here. Chess.com's
        // guest refill shows how puzzles are converted and stored.
        // 4.10.23 merged RatedPuzzleRepositoryImpl into an obfuscated class; the one that
        // converts guest tactics problems is the repository.
        val repository = mutableClassDefByOrNull(REPOSITORY) ?: mutableClassDefBy(classDefByOrNull { classDef ->
            classDef.type.startsWith("Lcom/chess/internal/puzzles/") &&
                classDef.methods.any { method ->
                    val instructions = method.implementation?.instructions ?: return@any false
                    val converts = instructions.any { instruction ->
                        instruction.methodReference?.let { reference ->
                            reference.parameterTypes.size == 3 &&
                                reference.parameterTypes[0].toString() == TACTICS_PROBLEM &&
                                reference.parameterTypes[1].toString() == SOURCE &&
                                reference.parameterTypes[2].toString() == "J"
                        } == true
                    }
                    converts && instructions.any {
                        it.opcode == Opcode.SGET_OBJECT && it.fieldReference?.let { field ->
                            field.definingClass == SOURCE && field.name == guestSource
                        } == true
                    }
                }
        } ?: throw PatchException("The rated puzzle repository was not found"))
        val refill = repository.methods.singleOrNull { method ->
            method.parameterTypes.size == 1 && method.returnType == "Ljava/lang/Object;" &&
                method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.SGET_OBJECT && instruction.fieldReference?.let {
                        it.definingClass == SOURCE && it.name == guestSource
                    } == true
                } == true
        } ?: throw PatchException("The guest refill was not found")
        val refillCode = refill.implementation!!.instructions.toList()
        val converter = refillCode.firstNotNullOfOrNull { instruction ->
            instruction.methodReference?.takeIf {
                instruction.opcode == Opcode.INVOKE_STATIC && it.parameterTypes.map(CharSequence::toString) == listOf(TACTICS_PROBLEM, SOURCE, "J")
            }
        } ?: throw PatchException("The problem converter was not found")
        val daoInsert = refillCode.firstNotNullOfOrNull { instruction ->
            instruction.methodReference?.takeIf { reference ->
                (instruction.opcode == Opcode.INVOKE_INTERFACE || instruction.opcode == Opcode.INVOKE_VIRTUAL) &&
                    reference.returnType == "V" &&
                    reference.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") &&
                    repository.fields.any { it.type == reference.definingClass }
            }
        } ?: throw PatchException("The problem insert was not found")
        name("converterClass", converter.definingClass.javaName())
        name("converterMethod", converter.name)
        name("daoField", repository.fields.single { it.type == daoInsert.definingClass }.name)
        name("daoInsert", daoInsert.name)
        // Chess.com's own guest puzzles (a signed-out user has them) share the guest queue with ours
        // and come first, oldest first: a session clears the queue with the puzzle database's own
        // "delete every puzzle of a source" before it stores its first Lichess puzzles.
        var clear: Pair<String, String>? = null
        classDefForEach { classDef ->
            if (clear != null) return@classDefForEach
            classDef.methods.firstOrNull { method ->
                method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(SOURCE) &&
                    method.implementation?.instructions?.any { instruction ->
                        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                            "DELETE FROM tactics_problem WHERE source = ?"
                    } == true
            }?.let { clear = classDef.type to it.name }
        }
        // 4.10.23 runs the delete in a coroutine lambda, so it cannot be found this way; the seeded
        // puzzles still work there (the queue holds none of chess.com's own guest puzzles).
        val clearFound = clear
        if (clearFound != null) {
            val (clearClass, clearMethod) = clearFound
            // The repository's field holding that database: a type the class or one it extends implements.
            val clearTypes = generateSequence(clearClass) { type -> classDefByOrNull { it.type == type }?.superclass }
                .flatMap { type -> sequenceOf(type) + (classDefByOrNull { it.type == type }?.interfaces?.asSequence() ?: emptySequence()) }
                .toSet()
            name("puzzleDbField", repository.fields.singleOrNull { it.type in clearTypes }?.name
                ?: throw PatchException("The repository's puzzle database was not found"))
            name("puzzleDbClear", clearMethod)
        }
        // The puzzle screen's guest puzzles: the refill above is only called by Home for real guests.
        val guestPuzzles = repository.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType != "V" &&
                method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.SGET_OBJECT && instruction.fieldReference?.let {
                        it.definingClass == SOURCE && it.name == guestSource
                    } == true
                } == true
        }
        var modernGuestFlow = false
        if (guestPuzzles != null) {
            guestPuzzles.addInstructions(0, "invoke-static/range { p0 .. p0 }, $PUZZLES->onGuestPuzzles(Ljava/lang/Object;)V")
        } else {
            // 4.10.18 keeps the repository class; 4.10.23 merges it into an obfuscated class and
            // inlines the guest flow into the view model, so the refill hook never runs on a
            // fresh account. Seed the guest store from the view model there instead.
            val guestFlow =
                "Lcom/chess/internal/puzzles/RatedPuzzleRepositoryImpl\$nextGuestProblem\$\$inlined\$flatMapLatest\$1;"
            val repositoryType = mutableClassDefByOrNull(guestFlow)
                ?.fields?.firstOrNull { it.name == "this\$0" }?.type
            if (repositoryType != null && repositoryType != "Lcom/chess/internal/puzzles/RatedPuzzleRepositoryImpl;") {
                modernGuestFlow = true
                name("guestRepositoryClass", repositoryType.javaName())
                mutableClassDefBy(VIEW_MODEL).methods.filter { it.name == "<init>" }.forEach { constructor ->
                    constructor.implementation!!.instructions.withIndex()
                        .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.sortedDescending()
                        .forEach { index ->
                            constructor.addInstructions(
                                index,
                                "invoke-static/range { p0 .. p0 }, $PUZZLES->onGuestPuzzlesFrom(Ljava/lang/Object;)V",
                            )
                        }
                }
            } else {
                refill.addInstructions(0, "invoke-static/range { p0 .. p0 }, $PUZZLES->onGuestPuzzles(Ljava/lang/Object;)V")
            }
        }

        // A Lichess session supplies puzzles, solutions and rating locally; skip server calls.
        fun MutableMethod.skipIf(condition: String, result: String = UNIT) = addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PUZZLES->$condition()Z
                move-result v0
                if-eqz v0, :morphe_continue
                $result
            """,
            ExternalLabel("morphe_continue", getInstruction(0)),
        )
        fun MutableMethod.fetchesPuzzle() = implementation?.instructions?.any { instruction ->
            instruction.methodReference?.let { it.definingClass == PUZZLE_SERVICE && it.name == "b" } == true
        } == true
        // Next puzzle and prefetch; the prefetch returns its error, the update methods Unit.
        repository.methods.filter { it.returnType == "Ljava/lang/Object;" && it.fetchesPuzzle() }
            .forEach { method ->
                val result = if (method.parameterTypes.firstOrNull()?.toString() == "J") NOTHING else UNIT
                method.skipIf("session", result)
            }
        // Don't mix chess.com's guest puzzles into the Lichess database.
        refill.skipIf("session")
        // The screen also refreshes chess.com's puzzle, friends and stats data, which need an
        // account and either raise the app's "something went wrong" snackbar or close the screen
        // in a session. Hook the suspend body: the invoke() bridge has no local registers to spare.
        listOf(
            "Lcom/chess/features/puzzles/rated/RatedPuzzlesGameViewModel\$updatePuzzleData\$2;",
            "Lcom/chess/features/puzzles/rated/RatedPuzzlesGameViewModel\$updateFriendsData\$2;",
            "Lcom/chess/features/puzzles/rated/RatedPuzzlesGameViewModel\$updateUserStatsData\$2;",
        ).forEach { type ->
            mutableClassDefByOrNull(type)?.methods
                ?.filter { it.name == "invokeSuspend" }
                ?.forEach { it.skipIf("session") }
        }
        // The Lichess screen must not refresh the hub's path; the hub does that on resume.
        val pathRepository = mutableClassDefByOrNull(PATH_REPOSITORY) ?: mutableClassDefBy(
            classDefByOrNull { classDef ->
                classDef.type.startsWith("Lcom/chess/features/path/data/") &&
                    classDef.fields.count() >= 3 &&
                    classDef.methods.any { it.parameterTypes.size == 1 && it.returnType == "Ljava/lang/Object;" }
            } ?: throw PatchException("The path repository was not found")
        )
        pathRepository.methods.filter {
            it.parameterTypes.size == 1 && it.returnType == "Ljava/lang/Object;"
        }.forEach { it.skipIf("onPuzzleScreen") }

        // The hub only refreshes its daily puzzle on resume; also refresh its path.
        fun MutableMethod.createsType(type: String) = implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type == type
        } == true
        val homePuzzles = mutableClassDefBy(HOME_PUZZLES_VM)
        val refreshData = homePuzzles.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "V" && method.createsType(HOME_PUZZLES_REFRESH)
        }
        val refreshOnResume = homePuzzles.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "V" && method.createsType(HOME_PUZZLES_RESUME)
        }
        // 4.10.23 inlines the refresh into the view model's constructor; the hub's resume already
        // refreshes what it needs there.
        if (refreshData != null && refreshOnResume != null) {
            refreshOnResume.addInstructions(0, "invoke-direct { p0 }, $HOME_PUZZLES_VM->${refreshData.name}()V")
        }

        // Keep the hub's map and XP on the pre-session values while Lichess closes: the guest
        // path and user data would otherwise jump the map to puzzle 1. 4.10.18 keeps the state
        // in y1 with (user, path) at 5/6; 4.10.23 renamed it o0 and added a parameter before
        // them, so path and user sit at 5/6 the other way round.
        fun hookHubState(
            stateType: String,
            pathType: String,
            userType: String,
            arity: Int,
            pathIndex: Int,
            userIndex: Int,
        ) {
            val constructor = mutableClassDefBy(stateType).methods.singleOrNull { method ->
                method.name == "<init>" && method.parameterTypes.size == arity &&
                    method.parameterTypes[pathIndex].toString() == pathType &&
                    method.parameterTypes[userIndex].toString() == userType
            } ?: throw PatchException("The Puzzles hub state constructor was not found in $stateType")
            val path = "p${pathIndex + 1}"
            val user = "p${userIndex + 1}"
            constructor.addInstructions(
                1,
                """
                    invoke-static/range { $user .. $user }, $PUZZLES->userForHub(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object $user
                    check-cast $user, $userType
                    invoke-static/range { $path .. $path }, $PUZZLES->pathForHub(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object $path
                    check-cast $path, $pathType
                """,
            )
        }
        when {
            v41040 ->
                hookHubState(
                    hubState41040!!, hubPath41040!!, hubUser41040!!,
                    arity = hubArity41040, pathIndex = hubPathIndex41040, userIndex = hubUserIndex41040,
                )
            v41029 ->
                hookHubState(HUB_STATE_41029, HUB_PATH_41029, HUB_USER_41029, arity = 17, pathIndex = 7, userIndex = 6)
            v41028 ->
                hookHubState(HUB_STATE_41028, HUB_PATH_41028, HUB_USER_41028, arity = 14, pathIndex = 6, userIndex = 5)
            v41027 ->
                hookHubState(HUB_STATE_41027, HUB_PATH_41027, HUB_USER_41027, arity = 13, pathIndex = 4, userIndex = 5)
            classDefByOrNull(HUB_STATE) != null ->
                hookHubState(HUB_STATE, HUB_PATH, HUB_USER, arity = 12, pathIndex = 6, userIndex = 5)
            classDefByOrNull(HUB_STATE_41023) != null ->
                hookHubState(HUB_STATE_41023, HUB_PATH_41023, HUB_USER_41023, arity = 13, pathIndex = 5, userIndex = 6)
            else -> throw PatchException("The puzzles hub state was not found for this version")
        }

        val score: MutableMethod = repository.methods.singleOrNull { method ->
            method.parameterTypes.size == 4 && method.parameterTypes[0].toString() == "Ljava/util/List;" &&
                method.parameterTypes[1].toString() == solutionType && method.parameterTypes[2].toString() == "Z"
        } ?: throw PatchException("The solution scoring was not found")
        val scoreCode = score.implementation!!.instructions.toList()
        fun constructed(parameters: List<String>) = scoreCode.firstNotNullOfOrNull { instruction ->
            instruction.methodReference?.takeIf { reference ->
                reference.name == "<init>" && reference.parameterTypes.size == parameters.size &&
                    reference.parameterTypes.map(CharSequence::toString).zip(parameters).all { (actual, expected) ->
                        actual == expected ||
                            (expected == PATH_RESULT && actual == PATH_RESULT_WRAPPER) ||
                            (expected == "Ljava/lang/Throwable;" && actual.endsWith("ApiException;"))
                    }
            }?.definingClass
        } ?: throw PatchException("Nothing in the scoring is made from $parameters")
        name("resultClass", constructed(listOf(solutionType, "Ljava/lang/Object;")).javaName())
        name("scoreClass", constructed(listOf(PATH_RESULT, RATING, "Ljava/lang/Throwable;")).javaName())
        val logged = scoreCode.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Scoring puzzle "
        }
        // "Scoring puzzle " + solution.problemId() + " exceeded ...": the id is read just before.
        // 4.10.18 reads the id through a getter; 4.10.23 through a public field.
        val problemId = scoreCode.take(logged.coerceAtLeast(0)).lastOrNull { instruction ->
            instruction.methodReference?.let {
                it.definingClass == solutionType && it.returnType == "J" && it.parameterTypes.isEmpty()
            } == true || instruction.fieldReference?.let {
                it.definingClass == solutionType && it.type == "J"
            } == true
        }?.takeIf { logged >= 0 } ?: throw PatchException("The solution's problem id was not found")
        name("problemIdGetter", problemId.methodReference?.name ?: problemId.fieldReference!!.name)
        score.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p2
                invoke-static { v0, v1 }, $PUZZLES->solved(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :morphe_score
                return-object v0
            """,
            ExternalLabel("morphe_score", score.getInstruction(0)),
        )

        // During a Lichess session chess.com's puzzle screen plays it as rated and online: the
        // guest mode stays the data source, but "local mode" is off (solutions get scored, rating
        // stats load), the layout is Classic, and the rating it shows is the Lichess one. The
        // server calls that come with it are skipped above.
        fun MutableMethod.whileSession(value: String) = addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PUZZLES->session()Z
                move-result v0
                if-eqz v0, :morphe_no_session
                $value
            """,
            ExternalLabel("morphe_no_session", getInstruction(0)),
        )
        // Wait for the background Lichess insert instead of ending the guest flow.
        mutableClassDefByOrNull(GUEST_STORE)?.methods
            ?.singleOrNull { it.parameterTypes.isEmpty() && it.returnType == "Z" }
            ?.whileSession("const/4 v0, 0x0\nreturn v0")
        // 4.10.23 reads the same flag inline in the puzzle flow instead of a store method. A
        // fresh account has it false, so the guest screen ends before the Lichess puzzles
        // arrive; treat it as started while a session is active.
        var guestStartedHooks = 0
        // Find the checks on the immutable classes and make mutable only those that get a hook:
        // making a class mutable rewrites it into a new DEX file, and this scan visits every class.
        val guestStartedUsers = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val implementation = method.implementation ?: return@forEach
                if (implementation.instructions.none { instruction ->
                        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "is_guest_mode_started"
                    }) return@forEach
                guestStartedUsers += classDef.type to method
            }
        }
        guestStartedUsers.forEach { (type, user) ->
            mutableClassDefBy(type).methods.first {
                it.name == user.name && it.parameterTypes == user.parameterTypes &&
                    it.returnType == user.returnType
            }.apply {
                val snapshot = implementation!!.instructions.toList()
                snapshot.indices.filter { index ->
                    val instruction = snapshot[index]
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    instruction.opcode == Opcode.INVOKE_STATIC &&
                        reference?.definingClass?.startsWith("Lcom/chess/utils/android/preferences/") == true &&
                        reference.returnType == "Z" &&
                        reference.parameterTypes.map(CharSequence::toString) == listOf(
                            "Landroid/content/SharedPreferences;", "Ljava/lang/String;",
                            "Ljava/lang/String;", "Z",
                        ) &&
                        snapshot.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT
                }.sortedDescending().forEach { index ->
                    val register = (snapshot[index + 1] as OneRegisterInstruction).registerA
                    addInstructions(
                        index + 2,
                        """
                            invoke-static/range { v$register .. v$register }, $PUZZLES->guestStarted(Z)Z
                            move-result v$register
                        """,
                    )
                    guestStartedHooks++
                }
            }
        }
        if (guestStartedHooks == 0 && modernGuestFlow) throw PatchException("The guest started check was not found")
        val regularMode = enumField(MODE, "REGULAR")
        mutableClassDefBy(MODE).methods.single { it.parameterTypes.isEmpty() && it.returnType == "Z" }
            .whileSession("const/4 v0, 0x0\nreturn v0")
        // 4.10.40 moved this state to r$n0; 4.10.31 used t$m0.
        val settingsLoaded = when {
            v41040 -> mutableClassDefBy(SETTINGS_LOADED_41040)
            v41031 -> mutableClassDefBy(SETTINGS_LOADED_41031)
            else -> mutableClassDefByOrNull(SETTINGS_LOADED)
                ?: mutableClassDefByOrNull(SETTINGS_LOADED_41029)
                ?: mutableClassDefBy("Lcom/chess/features/puzzles/rated/t\$l0;")
        }
        // 4.10.18 has a mode getter; 4.10.23 inlines it, so set the constructor's mode instead.
        val modeGetter = runCatching { settingsLoaded.getterForLabel(", mode=") }.getOrNull()
        if (modeGetter != null) {
            modeGetter.whileSession("sget-object v0, $MODE->$regularMode:$MODE\nreturn-object v0")
        } else {
            settingsLoaded.methods.first { method ->
                method.name == "<init>" && method.parameterTypes.any { it.toString() == MODE }
            }.apply {
                val mode = parameterTypes.indexOfFirst { it.toString() == MODE }
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $PUZZLES->session()Z
                        move-result v0
                        if-eqz v0, :morphe_mode
                        sget-object p${mode + 1}, $MODE->$regularMode:$MODE
                    """,
                    ExternalLabel("morphe_mode", getInstruction(0)),
                )
            }
        }
        val puzzleSettings = mutableClassDefBy(PUZZLE_SETTINGS)
        val collectPoints = runCatching { puzzleSettings.getterForLabel("PuzzleSettings(collectPoints=") }.getOrNull()
        if (collectPoints != null) {
            collectPoints.whileSession("const/4 v0, 0x0\nreturn v0")
        } else {
            puzzleSettings.methods.first { method ->
                method.name == "<init>" && method.parameterTypes.size == 7 &&
                    method.parameterTypes.count { it.toString() == "Z" } == 6
            }.apply {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $PUZZLES->session()Z
                        move-result v0
                        if-eqz v0, :morphe_points
                        const/4 p1, 0x0
                    """,
                    ExternalLabel("morphe_points", getInstruction(0)),
                )
            }
        }
        val ratingValue = "invoke-static { }, $PUZZLES->rating()I\nmove-result v0\nreturn v0"
        val pathStats = mutableClassDefBy(pathStatsType)
        val pathStatsConstructor = pathStats.methods.first { method ->
            method.name == "<init>" && method.parameterTypes.size == 12 &&
                method.parameterTypes[1].toString() == "I"
        }
        // The app reads userRating straight from this field, so the empty stats need its name.
        val userRatingField = pathStatsConstructor.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
            if (instruction.opcode != Opcode.IPUT) return@firstNotNullOfOrNull null
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            if (reference == null || reference.type != "I") return@firstNotNullOfOrNull null
            val register = (instruction as? OneRegisterInstruction)?.registerA ?: return@firstNotNullOfOrNull null
            if (register == pathStatsConstructor.implementation!!.registerCount - pathStatsConstructor.parameterTypes.size + 1) reference.name else null
        } ?: throw PatchException("The path stats' rating field was not found")
        mutableClassDefBy(PUZZLES).methods.first { it.name == "userRatingField" }.returnString(userRatingField)

        val userRating = runCatching { pathStats.getterForLabel(", userRating=") }.getOrNull()
        if (userRating != null) {
            userRating.whileSession(ratingValue)
        } else {
            // 4.10.23 inlines the getter; userRating is the second constructor parameter.
            pathStatsConstructor.apply {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $PUZZLES->session()Z
                        move-result v0
                        if-eqz v0, :morphe_rating
                        invoke-static { }, $PUZZLES->rating()I
                        move-result p2
                    """,
                    ExternalLabel("morphe_rating", getInstruction(0)),
                )
            }
        }

        // The Classic layout needs path stats, which guest mode never loads.
        val statsLoaded = when {
            v41040 -> mutableClassDefBy(STATS_LOADED_41040)
            v41031 -> mutableClassDefBy(STATS_LOADED_41031)
            else -> mutableClassDefByOrNull(STATS_LOADED)
                ?: mutableClassDefByOrNull(STATS_LOADED_41029)
                ?: mutableClassDefBy("Lcom/chess/features/puzzles/rated/t\$q0;")
        }
        val withStats = statsLoaded.methods.singleOrNull { method ->
            method.returnType == pathStats.type && method.parameterTypes.map { it.toString() } == listOf(pathStats.type)
        } ?: throw PatchException("The puzzle screen's stats were not found")
        withStats.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PUZZLES->session()Z
                move-result v0
                if-eqz v0, :morphe_stats
                if-nez p1, :morphe_stats
                new-instance v0, ${pathStats.type}
                invoke-direct { v0 }, ${pathStats.type}-><init>()V
                invoke-static { v0 }, $PUZZLES->withRating(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, ${pathStats.type}
                return-object v0
            """,
            ExternalLabel("morphe_stats", withStats.getInstruction(0)),
        )
        val ratingStatsClass = mutableClassDefBy(ratingStatsType)
        val currentRating = runCatching { ratingStatsClass.getterForLabel(", current=") }.getOrNull()
        if (currentRating != null) {
            currentRating.whileSession(ratingValue)
        } else {
            // 4.10.23 inlines the current getter. The constructor is (JIIIIIJII): the first long
            // is user_id, the first int is current, so hook the int, not the long.
            ratingStatsClass.methods.first { method ->
                method.name == "<init>" && method.parameterTypes.size == 9 &&
                    method.parameterTypes[0].toString() == "J" &&
                    method.parameterTypes[1].toString() == "I"
            }.apply {
                addInstructions(
                    0,
                    "invoke-static { p3 }, $PUZZLES->currentRating(I)I\nmove-result p3",
                )
            }
        }
        // The stats event carries the rating summary. Guest stats have none (the flow emits
        // null), so the Classic rating box is never built even though path stats were filled
        // above. Supply an empty summary during a session; its constructor above sets current.
        // 4.10.29's StatsAndFriendsLoaded adds a worlds parameter after the friends list.
        val statsEvent = statsLoaded.methods.singleOrNull { method ->
            method.name == "<init>" && method.parameterTypes.size >= 3 &&
                method.parameterTypes[1].toString() == ratingStatsType
        } ?: throw PatchException("The puzzle stats event was not found")
        statsEvent.addInstructions(
            0,
            """
                invoke-static { p2 }, $PUZZLES->ratingStats(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p2
                check-cast p2, $ratingStatsType
            """,
        )
        // The rating chip also needs stats, which guest mode gives as flowOf(null).
        val ratingStats = mutableClassDefBy(VIEW_MODEL).methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() && method.annotations.any { annotation ->
                annotation.type == "Ldalvik/annotation/Signature;" && annotation.elements.any { element ->
                    (element.value as? ArrayEncodedValue)?.value?.any { (it as? StringEncodedValue)?.value == RATING_STATS } == true
                }
            }
        }
        // 4.10.23 no longer annotates the rating-stats getter; its chip falls back to guest mode.
        if (ratingStats != null) {
        val flowOf = ratingStats.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
            instruction.methodReference?.takeIf {
                instruction.opcode == Opcode.INVOKE_STATIC && it.returnType == ratingStats.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;")
            }
        } ?: throw PatchException("The rating stats' flowOf was not found")
        ratingStats.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PUZZLES->session()Z
                move-result v0
                if-eqz v0, :morphe_rating_stats
                new-instance v0, $RATING_STATS
                invoke-direct { v0 }, $RATING_STATS-><init>()V
                invoke-static { v0 }, $flowOf
                move-result-object v0
                return-object v0
            """,
            ExternalLabel("morphe_rating_stats", ratingStats.getInstruction(0)),
        )
        }
        // The rating chip in 4.10.23 is fed by the review state's own Integer, which the guest flow
        // leaves null; keeping it in step with the Lichess rating is enough for the chip.
        val ratingState = mutableClassDefByOrNull { classDef ->
            classDef.methods.any { method ->
                method.name == "<init>" &&
                    method.parameterTypes.map(CharSequence::toString) ==
                    listOf("Ljava/lang/Integer;", "Ljava/util/List;", "I", "Z")
            }
        } ?: throw PatchException("The puzzle rating state was not found")
        val ratingField = ratingState.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Ljava/lang/Integer;"
        } ?: throw PatchException("The puzzle rating state's rating was not found")
        ratingField.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PUZZLES->session()Z
                move-result v0
                if-eqz v0, :morphe_rating_state
                invoke-static { }, $PUZZLES->ratingBox()Ljava/lang/Integer;
                move-result-object v0
                return-object v0
            """,
            ExternalLabel("morphe_rating_state", ratingField.getInstruction(0)),
        )

        // 4.10.23's Classic layout: the rating box and its graph. The box's value comes from the
        // path stats captured when the session started, and the graph from chess.com's rating
        // history; show the live Lichess rating and a local history instead.
        if (classDefByOrNull(classicStateType) != null) {
            val classicState = mutableClassDefBy(classicStateType).methods.singleOrNull { method ->
                // (timer, rating, ratingChange, ratingHistory): the hook reads p2, so only the two
                // ints after the timer and the graph's type have to be what it expects.
                val parameters = method.parameterTypes.map(CharSequence::toString)
                method.name == "<init>" && parameters.size == 4 &&
                    parameters[1] == "I" && parameters[2] == "I" && parameters[3] == ratingHistoryType
            }
            if (classicState != null) {
                classicState.addInstructions(0, "invoke-static { p2 }, $PUZZLES->displayRating(I)I\nmove-result p2")
                val ratingGraph = mutableClassDefBy(ratingHistoryType).methods.singleOrNull { method ->
                    method.name == "<init>" && method.parameterTypes.map(CharSequence::toString) ==
                        listOf(ratingPointType, "Ljava/util/List;", "I")
                }
                if (ratingGraph != null) {
                    ratingGraph.addInstructions(
                        0,
                        """
                            invoke-static { p1 }, $PUZZLES->liveRatingPoint(Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object p1
                            check-cast p1, $ratingPointType
                            invoke-static { p2 }, $PUZZLES->ratingHistory(Ljava/util/List;)Ljava/util/List;
                            move-result-object p2
                        """,
                    )
                }
            }
        }
        // The in-game settings dialog: drop the rows that do nothing in a Lichess session.
        mutableClassDefByOrNull(SETTINGS_COMBINE)?.let { settings ->
            fun Instruction.handsOffSettingsList(): Boolean {
                val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
                // The hand-off lives in the obfuscated Compose runtime (vb6.j in 4.10.23, renamed
                // in 4.10.27); (state, value) -> value identifies it.
                return opcode == Opcode.INVOKE_INTERFACE &&
                    reference.parameterTypes.size == 2 &&
                    reference.parameterTypes[0].toString().startsWith("Lcom/google/android/") &&
                    reference.parameterTypes[1].toString() == "Ljava/lang/Object;" &&
                    reference.returnType == "Ljava/lang/Object;"
            }
            val emit = settings.methods.firstOrNull { method ->
                method.returnType == "Ljava/lang/Object;" &&
                    method.implementation?.instructions?.any { it.handsOffSettingsList() } == true
            } ?: return@let
            val handoff = emit.implementation!!.instructions.indexOfFirst { it.handsOffSettingsList() }
            if (handoff < 0) return@let
            // The settings list is the hand-off's last argument: three register operands, the
            // list in the third. A different shape leaves this cosmetic filter out rather than
            // hooking a register that may hold something else.
            val invoke = emit.getInstruction(handoff) as? FiveRegisterInstruction ?: return@let
            if (invoke.registerCount != 3) return@let
            val list = "v${invoke.registerE}"
            emit.addInstructions(
                handoff,
                "invoke-static/range { $list .. $list }, $PUZZLES->withoutUnusedSettings(Ljava/util/List;)Ljava/util/List;\n" +
                    "move-result-object $list",
            )
        }

        // The next button: chess.com would fetch a rated puzzle from its server and hit the free
        // daily limit; during a session the extension reopens the Lichess flow instead.
        // 4.10.40 added a trailing boolean parameter: (J, Z) -> V.
        val onNext = mutableClassDefBy(VIEW_MODEL).methods.singleOrNull { method ->
            method.parameterTypes.size in 1..2 && method.parameterTypes[0].toString() == "J" && method.returnType == "V" &&
                method.implementation?.instructions?.any { instruction ->
                    ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type
                        ?.contains("onNextClicked\$2") == true
                } == true
        } ?: throw PatchException("The puzzle next button was not found")
        onNext.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PUZZLES->onNext()Z
                move-result v0
                if-eqz v0, :morphe_next
                return-void
            """,
            ExternalLabel("morphe_next", onNext.getInstruction(0)),
        )

        // The Puzzles tab's menu is PathRootMenuState(expanded, big button text, button above it,
        // buttons, ...). The button above is empty unless there is a next lesson. Ours takes the big
        // button and Solve Puzzles goes above it, or first in the menu's list when Next Lesson has the spot.
        mutableClassDefBy(PUZZLES_TAB).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            val index = instructions.indexOfFirst { instruction ->
                val reference = instruction.methodReference
                instruction.opcode == Opcode.INVOKE_DIRECT_RANGE && reference != null && reference.name == "<init>" &&
                    reference.parameterTypes.size >= 7 && reference.parameterTypes[1] == "I" &&
                    reference.parameterTypes[3] == "Ljava/util/List;" && reference.parameterTypes[5] == BUTTON_SIZE
            }
            if (index < 0) return@forEach
            val constructor = instructions[index].methodReference!!
            val state = constructor.definingClass
            val created = (index - 1 downTo 0).firstOrNull { i ->
                instructions[i].opcode == Opcode.NEW_INSTANCE &&
                    ((instructions[i] as ReferenceInstruction).reference as TypeReference).type == state
            } ?: throw PatchException("The Puzzles tab menu is never created")
            val first = (instructions[index] as RegisterRangeInstruction).startRegister
            val text = "v${first + 2}"
            val secondary = "v${first + 3}"
            val buttons = "v${first + 4}"
            method.addInstructions(
                created,
                """
                    invoke-static/range { $text .. $buttons }, $PUZZLES->buttons(ILjava/lang/Object;Ljava/util/List;)Ljava/util/List;
                    move-result-object $buttons
                    invoke-static/range { $text .. $buttons }, $PUZZLES->secondary(ILjava/lang/Object;Ljava/util/List;)Ljava/lang/Object;
                    move-result-object $secondary
                    check-cast $secondary, ${constructor.parameterTypes[2]}
                    invoke-static/range { $text .. $text }, $PUZZLES->bigButtonText(I)I
                    move-result $text
                """,
            )
            return@execute
        }
        throw PatchException("The Puzzles tab menu was not found")
    }
}
