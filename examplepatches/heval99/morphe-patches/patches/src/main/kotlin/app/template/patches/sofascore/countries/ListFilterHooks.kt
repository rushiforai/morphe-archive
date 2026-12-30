package app.template.patches.sofascore.countries

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.misc.animations.ReleaseAppOnCreateFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

internal const val COUNTRY_FILTER = "Lapp/template/extension/sofascore/CountryFilter;"
internal const val COMPETITION_FILTER = "Lapp/template/extension/sofascore/CompetitionFilter;"

private const val MODEL = "Lcom/sofascore/model/mvvm/model/"

internal const val EVENT_LIST_RESPONSE = "Lcom/sofascore/model/newNetwork/EventListResponse;"

/**
 * The getters CountryFilter and CompetitionFilter call by name through reflection. Sofascore's
 * models are kotlinx-serialization classes whose names and getters R8 keeps, but the patch checks
 * them so a rename fails here, not silently at runtime.
 */
internal val REFLECTED_METHODS = mapOf(
    "${MODEL}Category;" to listOf("getAlpha2", "getSlug", "getName", "getSport"),
    "${MODEL}Sport;" to listOf("getSlug"),
    "Lcom/sofascore/model/newNetwork/CategoryWrapper;" to listOf("getCategory", "getUniqueTournamentIds"),
    "Lcom/sofascore/model/network/response/SearchEntity;" to listOf("getType", "getEntity"),
    "${MODEL}Event;" to listOf("getTournament", "getHomeTeam", "getAwayTeam"),
    "${MODEL}Tournament;" to listOf("getCategory", "getUniqueTournament", "getCompetitionType"),
    "${MODEL}UniqueTournament;" to listOf("getCategory", "getId", "getName", "getSlug", "getGender", "getCompetitionType"),
    "${MODEL}UniqueStage;" to listOf("getCategory"),
    "${MODEL}Team;" to listOf("getCategory", "getCountry", "getId", "getNational"),
    "${MODEL}Country;" to listOf("getAlpha2", "getSlug", "getName"),
    "${MODEL}Player;" to listOf("getTeam"),
    EVENT_LIST_RESPONSE to listOf("getEvents"),
)

/** The getter return filters: fingerprint, CountryFilter helper. */
private val GETTER_FILTERS = listOf(
    SportCategoriesGetterFingerprint to "filterCategories",
    CategoriesForDateGetterFingerprint to "filterCategoryWrappers",
    SearchResultsGetterFingerprint to "filterSearchResults",
    UniqueTournamentGroupGetterFingerprint to "filterUniqueTournaments",
)

/** The event list requests whose result is filtered: the Retrofit service method's fingerprint (by path), CountryFilter helper. */
internal val EVENT_LIST_REQUESTS = listOf(
    SportLiveEventsEndpointFingerprint to "filterEventList",
    IndexedEventsPageEndpointFingerprint to "filterEventList",
    CategoryScheduledEventsEndpointFingerprint to "filterCategoryEvents",
    DatePopularEventsEndpointFingerprint to "filterEventList",
)

/** Same method: class, name, parameter types and return type. */
internal fun MethodReference.sameMethod(other: MethodReference) =
    definingClass == other.definingClass && name == other.name && returnType == other.returnType &&
        parameterTypes.map(CharSequence::toString) == other.parameterTypes.map(CharSequence::toString)

/**
 * The request lambda of each service method in [apis]: the single method (Object return) that calls
 * it. In 26.10.19 to 26.12.07 these are R8-merged invokeSuspend switches, one case per request; each
 * request's case returns its result, directly or after resuming, through one return-object.
 */
internal fun BytecodePatchContext.requestCallers(apis: List<MethodReference>): List<MutableMethod> {
    val found = apis.map { mutableListOf<Pair<String, Method>>() }
    classDefForEach { classDef ->
        classDef.methods.forEach { m ->
            if (m.returnType != "Ljava/lang/Object;") return@forEach
            val insns = m.implementation?.instructions ?: return@forEach
            apis.forEachIndexed { i, api ->
                if (insns.any { it.methodReference()?.sameMethod(api) == true }) found[i] += classDef.type to m
            }
        }
    }
    return apis.mapIndexed { i, api ->
        val (type, caller) = found[i].singleOrNull()
            ?: throw PatchException("${found[i].size} callers of ${api.definingClass}->${api.name}, expected one")
        mutableClassDefBy(type).methods.single { MethodUtil.methodSignaturesMatch(it, caller) }
    }
}

private fun BytecodePatchContext.requireReflectedMethods() {
    REFLECTED_METHODS.forEach { (type, names) ->
        val methods = classDefBy(type).methods.map { it.name }.toSet()
        names.filterNot(methods::contains).takeIf { it.isNotEmpty() }?.let { missing ->
            throw PatchException("Hide countries/competitions: $type no longer has the methods $missing")
        }
    }
    classDefBy(EVENT_LIST_RESPONSE).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;")
    } ?: throw PatchException("Hide countries/competitions: $EVENT_LIST_RESPONSE has no <init>(List)")
}

internal fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The single return-object of a model getter. */
private fun MutableMethod.getterReturn(): Int {
    val returns = instructions.indices.filter { getInstruction(it).opcode == Opcode.RETURN_OBJECT }
    return returns.singleOrNull() ?: throw PatchException("$definingClass->$name has ${returns.size} return-object")
}

private val MOVE_OBJECTS = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * The return-object of the request lambda's [api] case: the first one after the call, and the
 * register it returns. That is the call's result register (bnk, t93), or a register the result is
 * copied into before it (ro3 in 26.10.19: `move-object v0, v1; return-object v0`, where the
 * suspended path returns the suspend marker in v0 and the resumed path copies p1 into v0, all
 * through the same return).
 */
internal fun MutableMethod.requestReturn(api: MethodReference): Pair<Int, Int> {
    val calls = instructions.indices.filter { getInstruction(it).methodReference()?.sameMethod(api) == true }
    val call = calls.singleOrNull()
        ?: throw PatchException("$definingClass->$name calls $api ${calls.size} times")
    val move = getInstruction(call + 1)
    if (move.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$api's result is not moved right after the call")
    val result = (move as OneRegisterInstruction).registerA
    val ret = (call + 2 until instructions.size).firstOrNull { getInstruction(it).opcode == Opcode.RETURN_OBJECT }
        ?: throw PatchException("$definingClass->$name has no return-object after $api")
    val returned = (getInstruction(ret) as OneRegisterInstruction).registerA
    if (returned != result && (call + 2 until ret).none { i ->
            getInstruction(i).let {
                it.opcode in MOVE_OBJECTS && (it as TwoRegisterInstruction).registerA == returned && it.registerB == result
            }
        }
    ) {
        throw PatchException("$definingClass->$name does not return $api's result")
    }
    return ret to returned
}

/** `vX = CountryFilter.<helper>(vX)` before instruction [index]. */
private fun filterSmali(register: Int, helper: String) =
    "invoke-static/range {v$register .. v$register}, $COUNTRY_FILTER->$helper\nmove-result-object v$register"

// The hook sites of "Hide countries" and "Hide competitions" (2026-11-03): both feature patches
// depend on this unnamed patch, so the sites are edited once whichever of them is selected, and each
// CountryFilter hook runs the lists of the patches that are in (CountryFilter.patched(),
// CompetitionFilter.patched(), rewritten to true by their patch). The sites:
//  1. the leagues list: SportCategoriesResponse.getCategories (countries; never emptied),
//  2. the date feed's country rows: CategoriesForDateResponse.getCategories (the categories of a
//     date and the category query; a row also goes when all its uniqueTournamentIds are hidden
//     competitions),
//  3. search: SearchResponse.getResults (events, competitions, teams and players),
//  4. a country's competitions in Leagues: UniqueTournamentGroupResponse.getUniqueTournaments (only
//     read from CategoryUniqueTournamentResponse, `api/v1/category/{id}/unique-tournaments`;
//     competitions only, may be emptied: the app skips empty groups),
//  5. the Live tab: the sportLiveEvents request's result (a new EventListResponse),
//  6. the chronological view: the getIndexedEventsPage request's result (the same),
//  7. an expanded country of the date feed: the categoryScheduledEvents request's result
//     (`api/v1/category/{cid}/scheduled-events/{date}`, the same; 26.10.19: ro3, which returns the
//     result through `move-object v0, v1`),
//  8. the popular matches at the top of a date in the Matches tab: the getPopularEvents(sport,
//     countryCode, date) request's result (`api/v1/sport/{sport}/{countryCode}/popular-events/{date}`,
//     the same; 2026-11-22, 26.11.09: the default case of cil, which returns it through its own
//     return-object, so the other case, queryCategoriesForData, is untouched),
// 5-8 are found by the request's endpoint path on its Retrofit service method (2026-12-18: 26.12.07
// renamed NetworkCoroutineAPI and its methods, so the kept names above are the 26.11.30 ones), then
// the single method calling that service method.
// plus CountryFilter.init before every return of ReleaseApp.onCreate (country seeds and the
// pickers' icons), and (2026-11-23, owner request) the "Hide from pages" switch sofascore.quick_hide
// (off by default; QuickHideHooks.kt): LeagueActivity's onCreateOptionsMenu and (UniqueTournament)V
// method get "Hide this competition" / "Hide country: <name>" overflow items, and the Leagues tab's
// country row binder gives the row a long press that hides its country, each after a confirmation.
// Not covered: the Matches tab's Compose country headers (their row model carries no category id)
// and the competition rows inside an expanded country of the Leagues tab (a multi-case holder).
// Not hooked on purpose: the pinned leagues section of the Matches tab. It loads each pinned
// league's matches with uniqueTournamentScheduledEvents (`api/v1/unique-tournament/{uid}/
// scheduled-events/{date}`; 26.11.09: fcc, from the pinned_tournaments_table query), the same
// request a league's own page uses (kl7, u9d). Pinned leagues are the user's explicit choice and the
// patch rows say they stay, so neither that request nor EventListResponse.getEvents is filtered.
internal val sofascoreListFiltersPatch = bytecodePatch(
    description = "Routes Sofascore's match, league and search lists through the hidden countries and competitions.",
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        classDefBy(COUNTRY_FILTER)
        classDefBy(COMPETITION_FILTER)
        requireReflectedMethods()

        // Validate every site before the first edit.
        val getters = GETTER_FILTERS.map { (fingerprint, helper) ->
            val method = fingerprint.method
            val ret = method.getterReturn()
            method.requireNoBranchTargetAt(ret, "List filter $helper")
            Triple(method, ret, helper)
        }
        // Read-only: the service interface itself is not edited.
        val apis = EVENT_LIST_REQUESTS.map { (fingerprint, _) -> fingerprint.originalMethod }
        val requests = requestCallers(apis).mapIndexed { i, method ->
            val (ret, register) = method.requestReturn(apis[i])
            Triple(method, ret, register) to EVENT_LIST_REQUESTS[i].second
        }
        if (requests.map { it.first.first }.toSet().size != requests.size) {
            throw PatchException("Hide countries/competitions: two event list requests share a method")
        }
        val onCreate = ReleaseAppOnCreateFingerprint.method
        val onCreateReturns = onCreate.instructions.indices.filter { onCreate.getInstruction(it).opcode == Opcode.RETURN_VOID }
        if (onCreateReturns.isEmpty()) throw PatchException("ReleaseApp.onCreate has no return-void")
        val quickHide = quickHideSites()

        // 0. Country seeds and picker icons, registered at startup.
        onCreateReturns.sortedDescending().forEach { ret ->
            onCreate.addInstructionsAtControlFlowLabelChecked(ret, "invoke-static {}, $COUNTRY_FILTER->init()V")
        }

        // 1-4. vX = helper(vX); return-object vX in the model getters.
        for ((method, ret, helper) in getters) {
            val register = (method.getInstruction(ret) as OneRegisterInstruction).registerA
            method.addInstructionsChecked(ret, filterSmali(register, "$helper(Ljava/util/List;)Ljava/util/List;"))
        }

        // 5-8. The request lambdas' return: labels move to the filter, so the direct and the resumed
        //      path both pass through it.
        for ((site, helper) in requests) {
            val (method, ret, register) = site
            method.addInstructionsAtControlFlowLabelChecked(ret, filterSmali(register, "$helper(Ljava/lang/Object;)Ljava/lang/Object;"))
        }

        // 9. Hide from pages (QuickHideHooks.kt): the competition page's items and the Leagues tab's
        //    country row long press. Registered here, once, whichever list patch is in.
        quickHide.apply()
        sofascoreControls.register(QUICK_HIDE)
    }
}
