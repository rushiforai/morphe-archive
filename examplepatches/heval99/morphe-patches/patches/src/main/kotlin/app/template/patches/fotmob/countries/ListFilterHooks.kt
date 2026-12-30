package app.template.patches.fotmob.countries

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.fotmob.controls.fotMobActivityHooksPatch
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.fotmob.models.FILTER_NAMES_STUB
import app.template.patches.fotmob.models.ModelSource
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.resolveFilterFields
import app.template.patches.fotmob.models.toStringField
import app.template.patches.fotmob.models.writeModelNames
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val COUNTRY_FILTER = "Lapp/template/extension/fotmob/CountryFilter;"
internal const val COMPETITION_FILTER = "Lapp/template/extension/fotmob/CompetitionFilter;"

/**
 * Suggestion's list fields (found by their toString labels, which keep the pre-R8 names) and the
 * CountryFilter helper that filters each (players and referees stay).
 */
internal val SUGGESTION_FILTER_LABELS = mapOf(
    ", leagueSuggestions=" to "filterLeagueSuggestions",
    ", teamSuggestions=" to "filterTeamSuggestions",
    ", matchesSuggestions=" to "filterMatchSuggestions",
)

/** Suggestion's field name (R8 renamed it in 243) to the helper that filters it; every label must resolve to its own field. */
internal fun suggestionFilters(source: ModelSource): Map<String, String> {
    val suggestion = source.cls(SUGGESTION)
    val byField = SUGGESTION_FILTER_LABELS.entries.associate { (label, helper) ->
        val field = toStringField(suggestion, label, source)
        if (field.type != "Ljava/util/List;") throw PatchException("Suggestion$label is ${field.type}, expected a List")
        field.name to helper
    }
    if (byField.size != SUGGESTION_FILTER_LABELS.size) throw PatchException("Suggestion: two search labels resolved to one field")
    return byField
}

/** Passes register [register] through `CountryFilter.<helper>(Ljava/lang/Object;)...` before [index]. */
private fun MutableMethod.filterBefore(index: Int, register: Int, helper: String, castTo: String? = null) {
    val cast = castTo?.let { "\ncheck-cast v$register, $it" } ?: ""
    addInstructionsAtControlFlowLabelChecked(
        index,
        "invoke-static/range {v$register .. v$register}, $COUNTRY_FILTER->$helper\nmove-result-object v$register$cast",
    )
}

/**
 * Resolves every model field CountryFilter/CompetitionFilter read by reflection (R8 renames them in
 * 243), writes the names into FotMobModels and returns them with Suggestion's field-to-helper map.
 * Any field with no or several candidates fails the patch.
 */
private fun BytecodePatchContext.resolveFilterModels(): Pair<Map<String, String>, Map<String, String>> {
    val source = modelSource()
    val names = resolveFilterFields(source)
    writeModelNames(FILTER_NAMES_STUB, names)
    val suggestions = suggestionFilters(source)
    // CountryFilter rebuilds trimmed lists through these constructors (CountryFilter.constructor).
    REFLECTED_CONSTRUCTORS.forEach { (type, shape) ->
        if (classDefBy(type).methods.none { method ->
                method.name == "<init>" && method.parameterTypes.map { it.toString() }.let { p -> p == shape || (type.contains("/search/") && p == listOf("I") + shape) }
            }
        ) {
            throw PatchException("Hide countries/competitions: $type has no $shape constructor")
        }
    }
    return names to suggestions
}

/**
 * Where a favourites index stores its id set, as (constructor, index, register). [id] is the resolved
 * name of the model's id field: the set must be filled from exactly that field.
 */
private fun BytecodePatchContext.followedStore(fingerprint: Fingerprint, id: String?): Triple<MutableMethod, Int, Int> {
    val index = fingerprint.method
    val (read, _, store) = fingerprint.instructionMatches.map { it.index }
    val field = (index.instructions[read] as ReferenceInstruction).reference as FieldReference
    if (field.name != id) throw PatchException("${index.definingClass}: the favourites index reads ${field.name}, expected the id field $id")
    return Triple(index, store, (index.instructions[store] as TwoRegisterInstruction).registerA)
}

/**
 * The constructors CountryFilter calls through reflection: LiveMatches(List), the three search
 * holders (List) and LeagueMatches(Collator, League, List, int) (242, Kotlin classes).
 */
internal val REFLECTED_CONSTRUCTORS = listOf(
    LIVE_MATCHES to listOf("Ljava/util/List;"),
    "Lcom/fotmob/models/search/LeagueSuggestions;" to listOf("Ljava/util/List;"),
    "Lcom/fotmob/models/search/TeamSuggestions;" to listOf("Ljava/util/List;"),
    "Lcom/fotmob/models/search/MatchSuggestions;" to listOf("Ljava/util/List;"),
    "Lcom/fotmob/models/LeagueMatches;" to listOf("Ljava/text/Collator;", "Lcom/fotmob/models/League;", "Ljava/util/List;", "I"),
)

// The hook sites of "Hide countries" and "Hide competitions" (2026-11-03): both feature patches
// depend on this unnamed patch, so each site is edited once whichever of them is selected, and each
// CountryFilter hook runs the lists of the patches that are in (CountryFilter.patched(),
// CompetitionFilter.patched(), rewritten to true by their patch). Since 2026-12-24 "Hide competition types",
// "Hide competitions by name" and "Hide finished matches" use it too: CompetitionRules asks their registered
// switches, so those patches only register them. CountryFilter in extensions/fotmob
// does the filtering; the patch only routes three data paths through it:
//  1. match lists: the LiveMatches stored by LiveMatchesAndLeagueRank.<init> (a new LiveMatches
//     without hidden leagues; matches of favourite teams stay),
//  2. the leagues list: every List<League> LeagueConverter.convert returns (Leagues tab and
//     onboarding's league picker); it also reports the countries and competitions seen to the pickers,
//  3. search: Suggestion's leagueSuggestions/teamSuggestions/matchesSuggestions in every
//     constructor that stores them (players and referees are not filtered).
// Followed leagues and the matches of followed teams always stay. Which ones those are comes from
// FotMob's own favourites indexes: each hands its id set to CountryFilter right before storing it.
// The pickers are seeded from FotMobApp.onCreate through ActivityHooks.register (CountryFilter.init,
// which also calls CompetitionFilter.init), from fotMobActivityHooksPatch.
internal val fotMobListFiltersPatch = bytecodePatch(
    description = "Routes FotMob's match, league and search lists through the filters picked in Patch settings.",
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch, fotMobActivityHooksPatch)

    execute {
        classDefBy(COUNTRY_FILTER)
        classDefBy(COMPETITION_FILTER)
        val (names, suggestionFilters) = resolveFilterModels()

        // Find every site before the first edit.
        val holder = LiveMatchesAndLeagueRankInitFingerprint.method
        val store = LiveMatchesAndLeagueRankInitFingerprint.instructionMatches.single().index
        val liveMatches = holder.instructions[store].let { (it as TwoRegisterInstruction).registerA }

        val convert = LeagueConverterFingerprint.method
        val returns = convert.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
        if (returns.isEmpty()) throw PatchException("LeagueConverter.convert has no return-object")

        val hooked = mutableSetOf<String>()
        val searchSites = mutableClassDefBy(SUGGESTION).methods.filter { it.name == "<init>" && it.implementation != null }.map { constructor ->
            constructor to constructor.instructions.withIndex().mapNotNull { (index, instruction) ->
                if (instruction.opcode != Opcode.IPUT_OBJECT) return@mapNotNull null
                val field = (instruction as ReferenceInstruction).reference as FieldReference
                val helper = suggestionFilters[field.name]?.takeIf { field.definingClass == SUGGESTION } ?: return@mapNotNull null
                hooked += field.name
                Triple(index, (instruction as TwoRegisterInstruction).registerA, helper)
            }
        }
        if (hooked != suggestionFilters.keys) {
            throw PatchException("Suggestion: no constructor stores ${suggestionFilters.keys - hooked}")
        }

        val followed = listOf(
            followedStore(FollowedLeaguesIndexFingerprint, names["League.id"]) to "followedLeagues",
            followedStore(FollowedTeamsIndexFingerprint, names["Team.id"]) to "followedTeams",
        )

        // 1. Match lists: filter the LiveMatches right before the constructor stores it.
        holder.filterBefore(store, liveMatches, "filterLiveMatches(Ljava/lang/Object;)Ljava/lang/Object;", LIVE_MATCHES)

        // 2. Leagues list: filter every returned list.
        for (index in returns.reversed()) {
            val register = (convert.instructions[index] as OneRegisterInstruction).registerA
            convert.filterBefore(index, register, "filterLeagues(Ljava/util/List;)Ljava/util/List;")
        }

        // 3. Search: every store of the three filtered lists in every Suggestion constructor.
        for ((constructor, sites) in searchSites) {
            for ((index, register, helper) in sites.reversed()) {
                constructor.filterBefore(index, register, "$helper(Ljava/util/List;)Ljava/util/List;")
            }
        }

        // 4. Favourites: FotMob's two id sets, right before each index stores its own.
        for ((site, helper) in followed) {
            val (constructor, index, register) = site
            constructor.addInstructionsAtControlFlowLabelChecked(
                index,
                "invoke-static/range {v$register .. v$register}, $COUNTRY_FILTER->$helper(Ljava/util/Set;)V",
            )
        }
    }
}
