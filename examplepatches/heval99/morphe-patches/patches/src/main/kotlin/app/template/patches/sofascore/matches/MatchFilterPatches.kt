package app.template.patches.sofascore.matches

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.sofascore.controls.SOFASCORE_MATCH_FILTER
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.countries.EVENT_LIST_RESPONSE
import app.template.patches.sofascore.countries.SportLiveEventsEndpointFingerprint
import app.template.patches.sofascore.countries.methodReference
import app.template.patches.sofascore.countries.requestCallers
import app.template.patches.sofascore.countries.requestReturn
import app.template.patches.sofascore.countries.sameMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val MODEL = "Lcom/sofascore/model/mvvm/model/"

internal val HIDE_FINISHED_MATCHES = HevalFeature(
    id = "sofascore.hide_finished",
    name = "Hide finished matches",
    description = "Hides today's finished matches in the Matches tab.",
    category = SofascoreControlsCategory.LEAGUES,
    default = false,
    restartRequired = true,
    icon = "eye_off",
)

internal val KICKOFF_HOURS = HevalListFeature(
    id = "sofascore.kickoff_hours",
    name = "Only show matches between two times",
    description = "Hides every other match in the Matches tab until you turn it off, but never live ones.",
    category = SofascoreControlsCategory.LEAGUES,
    restartRequired = true,
    kind = HevalFeatureKind.HOURS,
    icon = "clock",
    keywords = "kickoff kick-off start time missing matches empty filter hours",
)

private fun competitionType(id: String, label: String, description: String, what: String = label.lowercase()) = HevalFeature(
    id = "sofascore.$id",
    name = "Hide $what",
    description = description,
    category = SofascoreControlsCategory.LEAGUES,
    default = false,
    restartRequired = true,
    icon = "eye_off",
    checklist = "Hide competition types",
    label = label,
)

internal val HIDE_COMPETITION_TYPES = listOf(
    competitionType("hide_women", "Women's", "Hides women's matches in the Matches and Live tabs, but not in your pinned leagues at the top.", "women's matches"),
    competitionType("hide_youth", "Youth", "Hides youth matches in the Matches and Live tabs, but not in your pinned leagues at the top.", "youth matches"),
    competitionType("hide_friendlies", "Friendlies", "Hides friendlies in the Matches and Live tabs, but not in your pinned leagues at the top."),
    competitionType("hide_lower", "Lower leagues", "Hides second and lower leagues in the Matches and Live tabs, but not your pinned leagues at the top."),
)

/** The getters MatchFilter calls by name through reflection; a rename fails here. */
private val REFLECTED = mapOf(
    "${MODEL}Event;" to listOf("getStatusType", "getStartTimestamp", "getEventFilters", "getTournament", "getHomeTeam", "getAwayTeam"),
    "${MODEL}Tournament;" to listOf("getCompetitionType", "getUniqueTournament", "getName", "getSlug", "getCategory"),
    "${MODEL}UniqueTournament;" to listOf("getGender", "getName", "getSlug", "getCompetitionType"),
    "${MODEL}Team;" to listOf("getGender", "getName", "getNational"),
    "${MODEL}Category;" to listOf("getAlpha2", "getSlug"),
    EVENT_LIST_RESPONSE to listOf("getEvents"),
)

/** Text the rules compare with, in the static initializer of the enum that holds it. */
private val REFLECTED_VALUES = mapOf(
    "${MODEL}Gender;" to listOf("Male", "Female"),
    "${MODEL}TournamentType;" to listOf("FRIENDLY"),
)

private fun Method.holds(value: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
} == true

private fun BytecodePatchContext.requireReflected() {
    REFLECTED.forEach { (type, names) ->
        val present = classDefBy(type).methods.filter { it.parameterTypes.isEmpty() }.map { it.name }.toSet()
        names.filterNot(present::contains).takeIf { it.isNotEmpty() }?.let {
            throw PatchException("Match filter: $type no longer has the getters $it")
        }
    }
    REFLECTED_VALUES.forEach { (type, values) ->
        val init = classDefBy(type).methods.single { it.name == "<clinit>" }
        values.filterNot(init::holds).takeIf { it.isNotEmpty() }?.let {
            throw PatchException("Match filter: $type no longer names $it")
        }
    }
}

/** The names of the day check's replacements for the match lists of the Matches tab. */
internal const val SHOWS_MATCH = "hevalShowsMatch"
internal const val SHOWS_PINNED_MATCH = "hevalShowsPinnedMatch"

/** The Matches tab's lists: pinned leagues, an opened country, the popular matches and the list by time. */
internal const val DAY_LIST_SITES = 4

/**
 * The calls of the day check [check] that decide whether a match is shown in one of the Matches tab's lists: the day
 * comes straight from a field of the page's view model, a class that reads its day from the "ARG_TIMESTAMP" argument
 * (26.12.07: ax0, cb and j36 for the page by country, m44 for the page by time). The other calls compute their day
 * (the calendar's dots, the favourites) and stay stock.
 */
private fun BytecodePatchContext.dayListSites(check: MethodReference): List<Pair<Method, Int>> {
    val calls = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            method.implementation?.instructions?.forEachIndexed { i, instruction ->
                if (instruction.methodReference()?.sameMethod(check) == true) calls += method to i
            }
        }
    }
    val pages = mutableMapOf<String, Boolean>()
    val sites = calls.filter { (method, index) ->
        val before = method.implementation!!.instructions.elementAtOrNull(index - 1) ?: return@filter false
        if (before.opcode != Opcode.IGET_WIDE) return@filter false
        val owner = ((before as ReferenceInstruction).reference as FieldReference).definingClass
        pages.getOrPut(owner) { classDefBy(owner).methods.any { it.name == "<init>" && it.holds("ARG_TIMESTAMP") } }
    }
    if (sites.size != DAY_LIST_SITES) {
        throw PatchException("${sites.size} of ${calls.size} day checks belong to a list of the Matches tab, expected $DAY_LIST_SITES")
    }
    return sites
}

/** Only the pinned leagues' list also leaves out tennis qualifications, right after its day check. */
private fun Pair<Method, Int>.isPinnedLeagues() = first.implementation!!.instructions.drop(second + 1).take(20)
    .any { it.methodReference()?.name == "getQualificationOrPreliminary" }

// The Matches tab asks one static method whether a match belongs to the shown day before it lists the match. Each
// list's call goes to a new method beside it with the same registers instead: the stock answer first, then, for a
// match of the day, MatchFilter.keeps. With every switch off that answers true, so the lists are stock. Pinned
// leagues are the user's own choice: there MatchFilter.keepsPinned only looks for finished matches and the two times.
private val matchDayFilterPatch = bytecodePatch(
    description = "Asks Patch settings about the matches of the Matches tab.",
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        classDefBy(SOFASCORE_MATCH_FILTER)
        requireReflected()
        val check = MatchDayCheckFingerprint.method
        val sites = dayListSites(check)

        val parameters = check.parameterTypes.map(CharSequence::toString)
        val stock = ImmutableMethodReference(check.definingClass, check.name, parameters, "Z")
        if (sites.count { it.isPinnedLeagues() } != 1) throw PatchException("The day check of the pinned leagues is not known")
        fun addHelper(name: String, filter: String) {
            val helper = ImmutableMethod(
                check.definingClass, name, parameters.map { ImmutableMethodParameter(it, null, null) }, "Z",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
                null, null, MutableMethodImplementation(4),
            ).toMutable()
            helper.addInstructionsWithLabelsChecked(
                0,
                """
                    invoke-static { p0, p1, p2 }, $stock
                    move-result v0
                    if-eqz v0, :heval_stock
                    invoke-static { p0, p1, p2 }, $SOFASCORE_MATCH_FILTER->$filter(Ljava/lang/Object;J)Z
                    move-result v0
                    :heval_stock
                    return v0
                """.trimIndent(),
            )
            mutableClassDefBy(check.definingClass).methods.add(helper)
        }
        addHelper(SHOWS_MATCH, "keeps")
        addHelper(SHOWS_PINNED_MATCH, "keepsPinned")

        sites.forEach { place ->
            val (site, index) = place
            val name = if (place.isPinnedLeagues()) SHOWS_PINNED_MATCH else SHOWS_MATCH
            val shows = ImmutableMethodReference(check.definingClass, name, parameters, "Z")
            val method = mutableClassDefBy(site.definingClass).methods.single { MethodUtil.methodSignaturesMatch(it, site) }
            val call = method.instructions[index] as? FiveRegisterInstruction
                ?: throw PatchException("${site.definingClass}->${site.name}: the day check is not a plain call")
            method.implementation!!.replaceInstruction(
                index,
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC, call.registerCount,
                    call.registerC, call.registerD, call.registerE, call.registerF, call.registerG, shows,
                ),
            )
        }
    }
}

@Suppress("unused")
val hideFinishedMatchesPatch = sofascoreControls.featurePatch(
    HIDE_FINISHED_MATCHES,
    description = "Adds a switch that hides today's finished matches in the Matches tab.",
    default = true,
    dependencies = setOf(matchDayFilterPatch),
) {}

// The same question of the same lists: live matches, matches of an unknown status and the other tabs stay.
@Suppress("unused")
val kickoffHoursPatch = sofascoreControls.featurePatch(
    KICKOFF_HOURS,
    description = "Adds a setting that only shows matches between two times in the Matches tab.",
    default = true,
    dependencies = setOf(matchDayFilterPatch),
) {}

// The types also leave the Live tab: its request's answer passes through MatchFilter.filterLive at the return of the
// request, the place "Hide countries" uses too (either patch works without the other, in any order).
@Suppress("unused")
val hideCompetitionTypesPatch = bytecodePatch(
    name = "Hide competition types",
    description = "Adds a list to hide women's, youth and friendly matches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(matchDayFilterPatch)

    execute {
        val api = SportLiveEventsEndpointFingerprint.originalMethod
        val live = requestCallers(listOf(api)).single()
        val (ret, register) = live.requestReturn(api)
        live.addInstructionsAtControlFlowLabelChecked(
            ret,
            """
                invoke-static/range { v$register .. v$register }, $SOFASCORE_MATCH_FILTER->filterLive(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$register
            """.trimIndent(),
        )
        HIDE_COMPETITION_TYPES.forEach(sofascoreControls::register)
    }
}
