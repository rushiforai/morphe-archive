package app.morphe.patches.yahoofantasy.players

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.yahoofantasy.misc.settings.settingsPatch
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/yahoofantasy/patches/PlayersFiltersPatch;"

private const val PLAYERS_VIEW_MODEL =
    "Lcom/yahoo/mobile/client/android/fantasyfootball/playerstab/PlayersTabViewModel;"
private const val LEAGUE_SETTINGS = "Lcom/yahoo/mobile/client/android/fantasyfootball/data/model/LeagueSettings;"
private const val STATUS_FILTER = "Lcom/yahoo/mobile/client/android/fantasyfootball/data/StatusFilter;"
private const val DISPLAY_STAT_FILTER = "Lcom/yahoo/mobile/client/android/fantasyfootball/data/DisplayStatFilter;"
private const val PLAYER_FILTER = "Lcom/yahoo/mobile/client/android/fantasyfootball/draft/models/PlayerFilter;"
private const val SET_PENDING_FILTERS =
    "Lcom/yahoo/mobile/client/android/fantasyfootball/playerstab/PlayersTabViewModel\$setPendingFilters\$1;"

private const val CLASSIC_PRESENTER =
    "Lcom/yahoo/mobile/client/android/fantasyfootball/ui/controllers/NameAndFilterSearchPresenter;"
private const val SIMPLE_STAT_FILTER =
    "Lcom/yahoo/mobile/client/android/fantasyfootball/data/FilterSearchDefaultStatFilter;"
private const val SEARCH_PLAYERS_REQUEST =
    "Lcom/yahoo/mobile/client/android/fantasyfootball/api/SearchPlayersByPositionRequest;"

private val Instruction.methodReference
    get() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The default filters of the Players tab, for a league. Found by its null check text. */
internal object DefaultPlayersFiltersFingerprint : Fingerprint(
    definingClass = PLAYERS_VIEW_MODEL,
    parameters = listOf(LEAGUE_SETTINGS),
    filters = listOf(string("getDefaultFilter(...)")),
)

/** The classic players list's request for a page of players, made with its current filters. */
internal object ClassicPlayersRequestFingerprint : Fingerprint(
    definingClass = CLASSIC_PRESENTER,
    parameters = listOf(LEAGUE_SETTINGS, "L"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.NEW_INSTANCE &&
                ((it as ReferenceInstruction).reference as TypeReference).type == SEARCH_PLAYERS_REQUEST
        } == true
    },
)

@Suppress("unused")
val playersFiltersPatch = bytecodePatch(
    name = "Remember Players filters",
    description = "Opens the Players tab with the filters last used for each sport, such as " +
        "the stats period and position, instead of the defaults. Also works with the Classic players list.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(settingsPatch)

    execute {
        val defaults = DefaultPlayersFiltersFingerprint.method
        val filtersClass = defaults.returnType

        // The defaults: replace the status, stats and position values before the filters are built.
        val instructions = defaults.instructions.toList()
        fun resultRegister(returnType: String): Int {
            val index = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == returnType
            }
            check(index >= 0 && instructions[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
                "Default $returnType not found"
            }
            return (instructions[index + 1] as OneRegisterInstruction).registerA
        }
        val statRegister = resultRegister(DISPLAY_STAT_FILTER)
        val positionRegister = resultRegister(PLAYER_FILTER)
        val statusIndex = instructions.indexOfFirst {
            it.opcode == Opcode.SGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == STATUS_FILTER
        }
        check(statusIndex >= 0) { "Default status not found" }
        val statusRegister = (instructions[statusIndex] as OneRegisterInstruction).registerA
        val leagueRegister = defaults.implementation!!.registerCount - 1 // p1
        check(listOf(statRegister, positionRegister, statusRegister, leagueRegister).all { it < 16 }) {
            "Unexpected default filters registers"
        }

        // After the last of the three values, and before any is used.
        val positionIndex = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == PLAYER_FILTER
        }
        check(positionIndex > statusIndex) { "Unexpected default filters order" }
        defaults.addInstructions(
            positionIndex + 2,
            """
                invoke-static { v$statusRegister, v$leagueRegister }, $EXTENSION_CLASS->defaultStatus(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$statusRegister
                check-cast v$statusRegister, $STATUS_FILTER
                invoke-static { v$statRegister, v$leagueRegister }, $EXTENSION_CLASS->defaultStatFilter(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$statRegister
                check-cast v$statRegister, $DISPLAY_STAT_FILTER
                invoke-static { v$positionRegister, v$leagueRegister }, $EXTENSION_CLASS->defaultPosition(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$positionRegister
                check-cast v$positionRegister, $PLAYER_FILTER
            """
        )

        val viewModel = mutableClassDefBy(PLAYERS_VIEW_MODEL)

        // Each change of the filters goes through the method that fits the sorting to them:
        // (filters, screen data) returns the filters. Remember them there.
        val fitSorting = viewModel.methods.filter { method ->
            method.returnType == filtersClass &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == filtersClass &&
                method.parameterTypes[1].toString() != LEAGUE_SETTINGS &&
                method.instructions.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "isPointsUsed"
                }
        }
        check(fitSorting.size == 1) { "Expected one filters sorting method, found ${fitSorting.size}" }
        fitSorting.single().addInstruction(
            0,
            "invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->onFiltersChanged(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        // The filter sheet's Apply and Reset: (state, screen data, pending filters or null for a reset).
        val setPendingFilters = viewModel.methods.filter { method ->
            method.instructions.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference as TypeReference).type == SET_PENDING_FILTERS
            }
        }
        check(setPendingFilters.size == 1) { "Expected one set pending filters method, found ${setPendingFilters.size}" }
        setPendingFilters.single().addInstruction(
            0,
            "invoke-static/range { p2 .. p3 }, $EXTENSION_CLASS->onFiltersSet(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        // The classic players list (see the Classic players list patch). Remember its filters with
        // each page it loads.
        ClassicPlayersRequestFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->onClassicFiltersLoad(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        // Its defaults, set when its first page loads: the stats filter (and the sorting made
        // from it), then the position.
        val classicDefaults = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { method ->
                    method.implementation?.instructions?.any { it.methodReference?.returnType == SIMPLE_STAT_FILTER &&
                        it.methodReference?.parameterTypes?.isEmpty() == true } == true &&
                        method.implementation?.instructions?.any {
                            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == CLASSIC_PRESENTER
                        } == true
                }
            ) classicDefaults += classDef
        }
        var classicHooks = 0
        classicDefaults.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach methods@{ method ->
                val methodInstructions = method.instructions.toList()
                val statIndex = methodInstructions.indexOfFirst {
                    it.methodReference?.returnType == SIMPLE_STAT_FILTER && it.methodReference?.parameterTypes?.isEmpty() == true
                }
                if (statIndex < 0) return@methods
                // new i6(leagueSettings), then .a(), then the field of the presenter is set.
                val leagueRegister = (methodInstructions[statIndex - 1] as FiveRegisterInstruction).registerD
                val statRegister = (methodInstructions[statIndex + 1] as OneRegisterInstruction).registerA
                // Only where the default goes to the presenter's stats filter.
                val setStat = methodInstructions[statIndex + 2]
                val setField = (setStat as? ReferenceInstruction)?.reference as? FieldReference
                if (setStat.opcode != Opcode.IPUT_OBJECT || setField?.definingClass != CLASSIC_PRESENTER ||
                    setField.type != DISPLAY_STAT_FILTER
                ) return@methods
                val presenterRegister = (setStat as TwoRegisterInstruction).registerB
                val classicPositionIndex = (statIndex until methodInstructions.size).firstOrNull {
                    methodInstructions[it].methodReference?.returnType == PLAYER_FILTER &&
                        methodInstructions[it].opcode == Opcode.INVOKE_VIRTUAL
                } ?: return@methods // The list's reset, which sets the position first: keep the app's defaults.
                val classicPositionRegister = (methodInstructions[classicPositionIndex + 1] as OneRegisterInstruction).registerA
                check(listOf(leagueRegister, statRegister, presenterRegister, classicPositionRegister).all { it < 16 }) {
                    "Unexpected classic defaults registers"
                }

                method.addInstructions(
                    classicPositionIndex + 2,
                    """
                        invoke-static { v$classicPositionRegister, v$leagueRegister, v$presenterRegister }, $EXTENSION_CLASS->classicDefaultPosition(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$classicPositionRegister
                        check-cast v$classicPositionRegister, $PLAYER_FILTER
                    """
                )
                method.addInstructions(
                    statIndex + 2,
                    """
                        invoke-static { v$statRegister, v$leagueRegister, v$presenterRegister }, $EXTENSION_CLASS->classicDefaults(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$statRegister
                        check-cast v$statRegister, $SIMPLE_STAT_FILTER
                    """
                )
                classicHooks++
            }
        }
        check(classicHooks == 1) { "Expected one classic players list defaults, found $classicHooks" }

        // The list's filter buttons show a filter as applied only when the presenter's flag for it
        // is false. Find those flags from the buttons' constructor: its 12th to 15th parameters
        // are the flags of the status, team, position and stats filters.
        val classicFlags = mutableClassDefBy(CLASSIC_PRESENTER).methods.firstNotNullOfOrNull { method ->
            val methodInstructions = method.instructions.toList()
            val buttonsIndex = methodInstructions.indexOfFirst { instruction ->
                val reference = instruction.methodReference
                instruction.opcode == Opcode.INVOKE_DIRECT_RANGE && reference?.name == "<init>" &&
                    reference.parameterTypes.count { it.toString() == CLASSIC_PRESENTER } == 2 &&
                    reference.parameterTypes.getOrNull(11)?.toString() == "Z"
            }
            if (buttonsIndex < 0) return@firstNotNullOfOrNull null
            val call = methodInstructions[buttonsIndex] as RegisterRangeInstruction
            (12..15).map { parameter -> // + 1 for the object being made.
                val register = call.startRegister + parameter
                val read = methodInstructions.subList(0, buttonsIndex).last {
                    it.opcode == Opcode.IGET_BOOLEAN && (it as TwoRegisterInstruction).registerA == register
                }
                ((read as ReferenceInstruction).reference as FieldReference).name
            }
        } ?: throw PatchException("Classic players list filter flags not found")
        mutableClassDefBy(EXTENSION_CLASS).methods.single { it.name == "classicDefaultFlags" }.addInstructions(
            0,
            """
                const-string v0, "${classicFlags.joinToString(",")}"
                return-object v0
            """
        )

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
