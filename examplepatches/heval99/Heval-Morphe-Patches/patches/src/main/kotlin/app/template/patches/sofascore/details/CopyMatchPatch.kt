package app.template.patches.sofascore.details

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_COPY_MATCH
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.spoiler.EVENT_ACTIVITY
import com.android.tools.smali.dexlib2.AccessFlags

private const val MODEL = "Lcom/sofascore/model/mvvm/model/"
private const val MENU = "Landroid/view/Menu;"

internal val COPY_MATCH = HevalFeature(
    id = "sofascore.copy_match",
    name = "Copy match details",
    description = "Adds a menu item to the match page that copies the match as text.",
    category = SofascoreControlsCategory.MATCH_PAGE,
    default = false,
    icon = "share",
)

/** The getters CopyMatch calls by name through reflection; a rename fails here. */
private val COPY_REFLECTED = mapOf(
    "${MODEL}Event;" to listOf(
        "getHomeTeam", "getAwayTeam", "getHomeScore", "getAwayScore", "getStatusType", "getStartTimestamp", "getTournament",
        "getVenue", "getWebUrl",
    ),
    "${MODEL}Team;" to listOf("getName"),
    "${MODEL}Score;" to listOf("getDisplay"),
    "${MODEL}Tournament;" to listOf("getUniqueTournament", "getName"),
    "${MODEL}UniqueTournament;" to listOf("getName"),
    "${MODEL}Venue;" to listOf("getStadium", "getName"),
    "${MODEL}Stadium;" to listOf("getName"),
)

internal fun BytecodePatchContext.requireGetters(what: String, getters: Map<String, List<String>>) = getters.forEach { (type, names) ->
    val present = classDefBy(type).methods.filter { it.parameterTypes.isEmpty() }.map { it.name }.toSet()
    names.filterNot(present::contains).takeIf { it.isNotEmpty() }?.let { throw PatchException("$what: $type no longer has the getters $it") }
}

/**
 * The match page's menu builder and its method that takes the match. The page keeps its class name, onCreateOptionsMenu is
 * the framework's, and the page has one (Event)V method: it refreshes the menu with every update of the match
 * (Spoiler-free mode, Copy match details and Copy match statistics hook the same two; each works alone).
 */
internal fun BytecodePatchContext.matchPageMethods(what: String): Pair<MutableMethod, MutableMethod> {
    val page = mutableClassDefBy(EVENT_ACTIVITY)
    fun hook(returnType: String, parameter: String, method: String, matches: (MutableMethod) -> Boolean = { true }): MutableMethod {
        val found = page.methods.filter {
            it.returnType == returnType && it.parameterTypes.map(CharSequence::toString) == listOf(parameter) &&
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null && matches(it)
        }
        return (found.singleOrNull() ?: throw PatchException("$EVENT_ACTIVITY has ${found.size} $method methods, expected one"))
            .also { it.requireNoBranchTargetAt(0, what) }
    }
    return hook("Z", MENU, "onCreateOptionsMenu") { it.name == "onCreateOptionsMenu" } to hook("V", "${MODEL}Event;", "(Event)V")
}

@Suppress("unused")
val copyMatchPatch = sofascoreControls.featurePatch(
    COPY_MATCH,
    description = "Adds a menu item to the match page that copies the match as text.",
    default = true,
) {
    classDefBy(SOFASCORE_COPY_MATCH)
    requireGetters("Copy match details", COPY_REFLECTED)
    val (menu, match) = matchPageMethods("Copy match details")
    menu.addHevalGate(COPY_MATCH.id) {
        "invoke-static/range { p0 .. p1 }, $SOFASCORE_COPY_MATCH->addItem(Ljava/lang/Object;$MENU)V"
    }
    match.addHevalGate(COPY_MATCH.id) {
        "invoke-static/range { p0 .. p1 }, $SOFASCORE_COPY_MATCH->onMatch(Ljava/lang/Object;Ljava/lang/Object;)V"
    }
}
