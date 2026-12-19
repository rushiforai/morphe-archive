package app.template.patches.sofascore.countries

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal const val SPORT_CATEGORIES_RESPONSE = "Lcom/sofascore/model/newNetwork/SportCategoriesResponse;"
internal const val CATEGORIES_FOR_DATE_RESPONSE = "Lcom/sofascore/model/newNetwork/CategoriesForDateResponse;"
internal const val SEARCH_RESPONSE = "Lcom/sofascore/model/network/response/SearchResponse;"
internal const val COUNTRY = "Lcom/sofascore/model/Country;"
internal const val UNIQUE_TOURNAMENT_GROUP_RESPONSE = "Lcom/sofascore/model/newNetwork/UniqueTournamentGroupResponse;"

/** A kept response model's `List` getter (`iget-object` + `return-object`). */
private fun listGetter(type: String, getter: String) = object : Fingerprint(
    definingClass = type,
    name = getter,
    returnType = "Ljava/util/List;",
    parameters = listOf(),
) {}

/** The leagues list of a sport (`api/v1/sport/{sport}/categories`), List<Category>. */
internal val SportCategoriesGetterFingerprint = listGetter(SPORT_CATEGORIES_RESPONSE, "getCategories")

/**
 * The date feed's country rows (`api/v1/sport/{sport}/{date}/{offset}/categories` and the
 * category query), List<CategoryWrapper>.
 */
internal val CategoriesForDateGetterFingerprint = listGetter(CATEGORIES_FOR_DATE_RESPONSE, "getCategories")

/** Search results (`/api/v1/search/all` and `/api/v1/search/{entityType}`), List<SearchEntity>. */
internal val SearchResultsGetterFingerprint = listGetter(SEARCH_RESPONSE, "getResults")

/**
 * A country's competitions, one group each (`api/v1/category/{id}/unique-tournaments`,
 * CategoryUniqueTournamentResponse.groups), List<UniqueTournament>. 26.10.19: read only through
 * CategoryUniqueTournamentResponse (Leagues and two league pickers).
 */
internal val UniqueTournamentGroupGetterFingerprint = listGetter(UNIQUE_TOURNAMENT_GROUP_RESPONSE, "getUniqueTournaments")

/** The string values of a method's annotations (a Retrofit service method's HTTP path among them). */
internal fun Method.annotationStrings(): List<String> =
    annotations.flatMap { annotation -> annotation.elements.mapNotNull { (it.value as? StringEncodedValue)?.value } }

/**
 * The Retrofit service method (an abstract interface method, suspend: Object return) whose HTTP
 * annotation holds [path]. Until 26.11.30 the service was NetworkCoroutineAPI with kept method names
 * (sportLiveEvents, getIndexedEventsPage, ...); 26.12.07 renames the interface (shg), its methods
 * and Retrofit's own annotation types, but the endpoint path strings stay.
 */
private fun endpoint(path: String) = object : Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, classDef ->
        method.implementation == null && AccessFlags.INTERFACE.isSet(classDef.accessFlags) &&
            path in method.annotationStrings()
    },
) {}

/** The Live tab's events (EventListResponse; 26.11.30 sportLiveEvents, 26.12.07 shg.K7). */
internal const val SPORT_LIVE_EVENTS_PATH = "api/v1/sport/{sport}/events/live"

/** The chronological view's pages (EventListResponse; 26.11.30 getIndexedEventsPage, 26.12.07 shg.j8). */
internal const val INDEXED_EVENTS_PAGE_PATH = "api/v1/sport/{sport}/{date}/events/{page}"

/** The matches of an expanded country in the date feed (EventListResponse; 26.11.30 categoryScheduledEvents, 26.12.07 shg.Q2). */
internal const val CATEGORY_SCHEDULED_EVENTS_PATH = "api/v1/category/{cid}/scheduled-events/{date}"

/**
 * The popular matches at the top of a date in the Matches tab (EventListResponse; 26.11.30
 * getPopularEvents(sport, countryCode, date, continuation), 26.12.07 shg.G4). The other
 * popular-events paths (sport/all, league, the head-to-head overload) are different requests.
 */
internal const val DATE_POPULAR_EVENTS_PATH = "api/v1/sport/{sport}/{countryCode}/popular-events/{date}"

/** A league's matches of a date (pinned leagues, a league's page): not filtered, checked by the smoke test. */
internal const val UNIQUE_TOURNAMENT_SCHEDULED_EVENTS_PATH = "api/v1/unique-tournament/{uid}/scheduled-events/{date}"

internal val SportLiveEventsEndpointFingerprint = endpoint(SPORT_LIVE_EVENTS_PATH)
internal val IndexedEventsPageEndpointFingerprint = endpoint(INDEXED_EVENTS_PAGE_PATH)
internal val CategoryScheduledEventsEndpointFingerprint = endpoint(CATEGORY_SCHEDULED_EVENTS_PATH)
internal val DatePopularEventsEndpointFingerprint = endpoint(DATE_POPULAR_EVENTS_PATH)

private fun ReferenceInstruction.isCountryInit() =
    (reference as? MethodReference)?.let { it.definingClass == COUNTRY && it.name == "<init>" } == true

/**
 * The app's static country list (a <clinit> that builds ~234 Country objects; 26.10.19: zi4). Read
 * at patch time for the picker's options.
 */
internal object CountryListFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    filters = listOf(string("Afghanistan"), string("Zimbabwe")),
    custom = { method, _ ->
        (method.implementation?.instructions ?: emptyList()).count {
            (it.opcode == Opcode.INVOKE_DIRECT_RANGE || it.opcode == Opcode.INVOKE_DIRECT) &&
                (it as ReferenceInstruction).isCountryInit()
        } >= 100
    },
)
