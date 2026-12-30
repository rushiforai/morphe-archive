package app.template.patches.scores365.lists

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.scores365.controls.SCORES365_EXTENSION
import app.template.patches.scores365.controls.Scores365ControlsCategory
import app.template.patches.scores365.controls.scores365Controls
import app.template.patches.shared.Constants.COMPATIBILITY_365SCORES
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val LIST_FILTERS = "Lapp/template/extension/scores365/ListFilters;"
private const val GAMES_OBJ = "Lcom/scores365/entitys/GamesObj;"
private const val COMPETITION_OBJ = "Lcom/scores365/entitys/CompetitionObj;"
private const val GAME_OBJ = "Lcom/scores365/entitys/GameObj;"
private const val COUNTRY_OBJ = "Lcom/scores365/entitys/CountryObj;"
private const val LINKED_HASH_MAP = "Ljava/util/LinkedHashMap;"
internal const val COMPETITIONS_HELPER = "morpheListedCompetitions"
internal const val COUNTRIES_HELPER = "morpheListedCountries"

/** The collection "All scores" builds its rows from, a data class whose toString is kept. */
private object GameCollectionFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("GameCollection(games="),
)

/** GameCollection.plus(games, response) (15.0.4: e88.a): returns the collection as it is when there are no games. */
internal object AddGamesFingerprint : Fingerprint(
    classFingerprint = GameCollectionFingerprint,
    parameters = listOf("Ljava/util/List;", GAMES_OBJ),
)

internal val HIDDEN_COMPETITIONS = HevalListFeature(
    id = "scores365.hidden_competitions",
    name = "Hide competitions",
    description = "Hides the matches of the competitions you pick from every match list, My Scores, team and " +
        "competition pages included. A competition shows up here once the app has shown it.",
    category = Scores365ControlsCategory.LEAGUES,
    icon = "trophy",
)

internal val HIDDEN_COUNTRIES = HevalListFeature(
    id = "scores365.hidden_countries",
    name = "Hide countries",
    description = "Hides the matches of the countries you pick from every match list, My Scores, team and " +
        "competition pages included. A country shows up here once the app has shown it.",
    category = Scores365ControlsCategory.LEAGUES,
    icon = "globe",
)

internal val ONLY_SHOW_COUNTRIES = HevalFeature(
    id = "scores365.hidden_countries_only",
    name = "Only show picked countries",
    description = "Shows only the countries you pick, plus international competitions.",
    category = Scores365ControlsCategory.LEAGUES,
    default = false,
    icon = "globe",
)

internal val HIDDEN_COUNTRIES_IN_SPORT = HevalListFeature(
    id = "scores365.hidden_countries_sport",
    name = "Hide countries in one sport",
    description = "Hides a country in the sport you pick it under, in My Scores too. It is listed once the app has shown it.",
    category = Scores365ControlsCategory.LEAGUES,
    icon = "globe",
)

/** Hide competition types (ListFilters.WOMEN, YOUTH, RESERVES, FRIENDLIES and LOWER). */
internal val COMPETITION_TYPE_FEATURES: List<HevalFeature> = listOf(
    Triple("women", "Women's", "women's"),
    Triple("youth", "Youth", "youth"),
    Triple("reserves", "Reserves", "reserve"),
    Triple("friendlies", "Friendlies", "friendly"),
    Triple("lower", "Lower leagues", "lower league"),
).map { (key, label, what) ->
    HevalFeature(
        id = "scores365.hide_$key",
        name = "Hide $what competitions",
        description = "Hides $what competitions from every match list, My Scores, team and competition pages included.",
        category = Scores365ControlsCategory.LEAGUES,
        default = false,
        icon = "trophy",
        checklist = "Hide competition types",
        label = label,
    )
}

internal val HIDDEN_NAMES = HevalListFeature(
    id = "scores365.hide_names",
    name = "Hide competitions by name",
    description = "Competitions with one of your words in their name are hidden from every match list, My Scores, " +
        "team and competition pages included.",
    category = Scores365ControlsCategory.LEAGUES,
    icon = "trophy",
    keywords = "filter words friendlies women youth",
    kind = HevalFeatureKind.WORDS,
)

/** The model names the extension calls by reflection: a rename fails the patch instead of the hook. */
private fun BytecodePatchContext.requireModel() {
    fun requireMethod(type: String, name: String, returnType: String) {
        val found = classDefBy(type).methods.any { it.name == name && it.returnType == returnType && it.parameterTypes.isEmpty() }
        if (!found) throw PatchException("$type has no $name()$returnType (the 365Scores list filters call it by name)")
    }
    requireMethod(GAME_OBJ, "getCompetitionID", "I")
    requireMethod(COMPETITION_OBJ, "getCid", "I")
    // The picker's sports and kinds.
    requireMethod(COMPETITION_OBJ, "getSid", "I")
    requireMethod(COMPETITION_OBJ, "isCompetitorTypeNational", "Z")
    requireMethod(COUNTRY_OBJ, "isInternational", "Z")
    requireMethod(COUNTRY_OBJ, "isCountryNotReal", "Z")
    requireMethod(COMPETITION_OBJ, "isFemale", "Z")
    // getName is declared on the base class of the entities.
    var current = classDefByOrNull(COMPETITION_OBJ)
    var hasName = false
    while (current != null && !hasName) {
        hasName = current.methods.any { it.name == "getName" && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() }
        current = current.superclass?.let { classDefByOrNull(it) }
    }
    if (!hasName) throw PatchException("$COMPETITION_OBJ has no getName() (the 365Scores list filters call it by name)")
    var countryName = false
    current = classDefByOrNull(COUNTRY_OBJ)
    while (current != null && !countryName) {
        countryName = current.methods.any { it.name == "getName" && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty() }
        current = current.superclass?.let { classDefByOrNull(it) }
    }
    if (!countryName) throw PatchException("$COUNTRY_OBJ has no getName() (the 365Scores list filters call it by name)")
    val fields = classDefBy(GAMES_OBJ).fields.map { it.name to it.type }.toSet()
    for (field in listOf("competitions" to LINKED_HASH_MAP, "countries" to LINKED_HASH_MAP, "games" to LINKED_HASH_MAP)) {
        if (field !in fields) throw PatchException("$GAMES_OBJ has no field ${field.first}:${field.second} (the 365Scores list filters read it by name)")
    }
}

private fun Instruction.readsField(name: String) = opcode == Opcode.IGET_OBJECT &&
    ((this as ReferenceInstruction).reference as FieldReference).let { it.definingClass == GAMES_OBJ && it.name == name && it.type == LINKED_HASH_MAP }

/**
 * getGames(): the filter gets the response and its games before the stock code, which reads the field
 * into the register that holds the response. Without games the stock code answers (an empty map).
 */
private fun MutableMethod.filterGames() {
    val receiver = implementation!!.registerCount - 1
    if (receiver == 0 || !instructions.first().readsField("games")) throw PatchException("$GAMES_OBJ->getGames() is not the known getter")
    addInstructionsWithLabelsChecked(
        0,
        """
            iget-object v0, p0, $GAMES_OBJ->games:$LINKED_HASH_MAP
            if-eqz v0, :stock
            invoke-static { p0, v0 }, $LIST_FILTERS->filterGames(Ljava/lang/Object;Ljava/util/Map;)Ljava/util/Map;
            move-result-object v0
            return-object v0
        """,
        ExternalLabel("stock", getInstruction(0)),
    )
}

/**
 * getCompetitions() and getCountries() have one register, so a helper with room for the response and the map
 * reads [field] and hands both to ListFilters.[filter].
 */
private fun MutableClass.filterMap(getter: MutableMethod, field: String, helper: String, filter: String) {
    val stock = getter.instructions.toList()
    if (stock.size != 2 || !stock[0].readsField(field) || stock[1].opcode != Opcode.RETURN_OBJECT) {
        throw PatchException("$GAMES_OBJ->${getter.name}() is not the known getter")
    }
    methods.add(
        ImmutableMethod(
            type, helper, listOf(ImmutableMethodParameter(type, null, null)), LINKED_HASH_MAP,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
            null, null, MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructionsChecked(
                0,
                """
                    iget-object v0, p0, $GAMES_OBJ->$field:$LINKED_HASH_MAP
                    invoke-static { p0, v0 }, $LIST_FILTERS->$filter(Ljava/lang/Object;$LINKED_HASH_MAP)$LINKED_HASH_MAP
                    move-result-object v0
                    return-object v0
                """,
            )
        },
    )
    getter.addInstructionsChecked(
        0,
        """
            invoke-static { p0 }, $GAMES_OBJ->$helper($GAMES_OBJ)$LINKED_HASH_MAP
            move-result-object p0
            return-object p0
        """,
    )
}

/** Asks ListFilters.noGames after the stock isEmpty(), whose answer it overwrites. */
private fun MutableMethod.keepRowsWithoutGames() {
    val at = instructions.indexOfFirst { it.opcode == Opcode.INVOKE_INTERFACE && it.isListIsEmpty() }
    val answer = instructions.toList().getOrNull(at + 1)
    val next = instructions.toList().getOrNull(at + 2)
    // The parameters are still in their registers this early.
    if (at !in 0..2 || answer?.opcode != Opcode.MOVE_RESULT || next?.opcode != Opcode.IF_EQZ) {
        throw PatchException("$definingClass->$name does not start with games.isEmpty()")
    }
    val register = (answer as OneRegisterInstruction).registerA
    if (register == implementation!!.registerCount - 2 || register == implementation!!.registerCount - 1) {
        throw PatchException("$definingClass->$name reuses a parameter for games.isEmpty()")
    }
    addInstructionsChecked(
        at + 2,
        """
            invoke-static/range { p1 .. p2 }, $LIST_FILTERS->noGames(Ljava/util/List;Ljava/lang/Object;)Z
            move-result v$register
        """,
    )
}

private fun Instruction.isListIsEmpty() =
    ((this as ReferenceInstruction).reference as MethodReference).let { it.definingClass == "Ljava/util/List;" && it.name == "isEmpty" }

/**
 * The hook shared by "Hide competitions", "Hide countries", "Hide competition types" and "Hide
 * competitions by name" (unnamed; the feature patches depend on it): GamesObj.getGames(), getCompetitions()
 * and getCountries() (since 2026-12-24: the country rows of "All scores") hand their map to ListFilters before
 * returning it. The filter reads the picks at run time, so with no pick it returns the stock map. What
 * it returns only lists fewer entries: 86 methods use getGames(), and some look a match up by its id or
 * write updates into the map (the daily check of the followed matches unfollows every id it can't find
 * there), so those still work on the stock map (2026-12-23). Until then the hooks sat at the returns, where
 * the register of the response already held the map: the filter failed on every call and hid nothing.
 * "All scores" builds no country rows when it has no games, and it only has the first country's: noGames
 * keeps the rows when the games are there but hidden.
 */
internal val scores365ListFiltersPatch = bytecodePatch(
    description = "Hooks the 365Scores games response for the competition filters.",
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    extendWith(SCORES365_EXTENSION)

    execute {
        classDefBy(LIST_FILTERS)
        requireModel()
        val games = mutableClassDefBy(GAMES_OBJ).methods.singleOrNull {
            it.name == "getGames" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/Map;"
        } ?: throw PatchException("$GAMES_OBJ has no single getGames()Ljava/util/Map;")
        fun mapGetter(name: String) = mutableClassDefBy(GAMES_OBJ).methods.singleOrNull {
            it.name == name && it.parameterTypes.isEmpty() && it.returnType == LINKED_HASH_MAP
        } ?: throw PatchException("$GAMES_OBJ has no single $name()$LINKED_HASH_MAP")
        val competitions = mapGetter("getCompetitions")
        val countries = mapGetter("getCountries")
        games.filterGames()
        mutableClassDefBy(GAMES_OBJ).apply {
            filterMap(competitions, "competitions", COMPETITIONS_HELPER, "filterCompetitions")
            filterMap(countries, "countries", COUNTRIES_HELPER, "filterCountries")
        }
        AddGamesFingerprint.method.keepRowsWithoutGames()
    }
}

// Hidden competitions / hidden countries (2026-11-09, owner request: 365Scores lacked what Sofascore
// and FotMob have). The picks are Patch settings lists; keys are competition ids and country ids,
// labels "country · name" and the country name, learned from the responses the app loads (the
// competitions getter reports them). Filtered: every match list built from GamesObj.getGames() /
// getCompetitions(), which includes the match lists of team and competition pages, and the country rows of
// "All scores" (getCountries()). Not filtered:
// standings, news, search results, favourites' own pages, widgets and notifications.
@Suppress("unused")
val hideCompetitionsPatch = scores365Controls.featurePatch(
    HIDDEN_COMPETITIONS,
    name = "Hide competitions",
    description = "Hides the competitions you pick in Patch settings from the match lists.",
    default = true,
    dependencies = setOf(scores365ListFiltersPatch),
) {
    // The hook patch does the editing; this patch only registers the list.
}

@Suppress("unused")
val hideCountriesPatch = scores365Controls.featurePatch(
    HIDDEN_COUNTRIES,
    name = "Hide countries",
    description = "Hides every competition of the countries you pick in Patch settings from the match lists.",
    default = true,
    dependencies = setOf(scores365ListFiltersPatch),
) {
    scores365Controls.register(ONLY_SHOW_COUNTRIES)
    scores365Controls.register(HIDDEN_COUNTRIES_IN_SPORT)
}

// 2026-12-24, 15.0.4: two more rules of the same filter. Women's is the app's own CompetitionObj.isFemale()
// (so WTA tennis counts); youth, reserves and friendlies have no mark and go by the competition's name, as the user's words do.
@Suppress("unused")
val hideCompetitionTypes365Patch = bytecodePatch(
    name = "Hide competition types",
    description = "Adds switches that hide women's, youth, reserve, friendly and lower league competitions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    dependsOn(scores365Controls.patch, scores365ListFiltersPatch)

    execute {
        COMPETITION_TYPE_FEATURES.forEach { scores365Controls.register(it) }
    }
}

@Suppress("unused")
val hideCompetitionsByName365Patch = scores365Controls.featurePatch(
    HIDDEN_NAMES,
    name = "Hide competitions by name",
    description = "Hides competitions whose name has one of your words.",
    default = true,
    dependencies = setOf(scores365ListFiltersPatch),
) {
}
