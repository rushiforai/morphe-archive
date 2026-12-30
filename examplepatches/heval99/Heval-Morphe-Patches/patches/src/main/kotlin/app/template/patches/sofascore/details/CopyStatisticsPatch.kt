package app.template.patches.sofascore.details

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_COPY_STATISTICS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val MODEL = "Lcom/sofascore/model/mvvm/model/"
private const val STATISTICS = "Lcom/sofascore/model/network/response/EventStatistics"
private const val TEAM_SIDES = "${MODEL}TeamSides;"
private const val CONTEXT = "Landroid/content/Context;"
internal const val STATISTICS_PERIOD = "${STATISTICS}Period;"

internal val COPY_STATISTICS = HevalFeature(
    id = "sofascore.copy_statistics",
    name = "Copy match statistics",
    description = "Adds a menu item to the match page that copies the statistics you opened as a text table.",
    category = SofascoreControlsCategory.MATCH_PAGE,
    default = false,
    icon = "share",
    keywords = "stats table share text clipboard",
)

/** The getters CopyStatistics calls by name through reflection; a rename fails here. Event's getId comes from an interface. */
private val STATISTICS_REFLECTED = mapOf(
    "${MODEL}Event;" to listOf("getHomeTeam", "getAwayTeam", "getHomeScore", "getAwayScore", "getStatusType", "getTournament"),
    "${MODEL}Team;" to listOf("getName"),
    "${MODEL}Score;" to listOf("getDisplay"),
    "${MODEL}Tournament;" to listOf("getCategory"),
    "${MODEL}Category;" to listOf("getSport"),
    "${MODEL}Sport;" to listOf("getSlug"),
    STATISTICS_PERIOD to listOf("getPeriod", "getGroups"),
    "${STATISTICS}Group;" to listOf("getGroupName", "getStatisticsItems"),
    "${STATISTICS}Item;" to listOf("getName"),
)

/** Fills the list of the match page's statistics tab with one period: after loading, on an update and for a picked period. */
internal object StatisticsListFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("Shots on target"), string("DISTANCE_COVERED_SEEN_COUNTER"), string("statisticsList")),
)

/** The translated name of a statistic: static (Context, name, sport)String, the given name when it knows none. */
internal object StatisticNameFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf(CONTEXT, "Ljava/lang/String;", "Ljava/lang/String;"),
    strings = listOf("Accumulated Fouls", "Comeback to win", "Service errors"),
)

/** The translated short name of a period ("ALL", "ET1"): static (Context, period, sport)String. */
internal object PeriodNameFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf(CONTEXT, "Ljava/lang/String;", "Ljava/lang/String;"),
    strings = listOf("ALL_PERIODS", "OT5", "ET1"),
)

/** Where the statistics list has the period it is about to show. */
internal class ShownPeriod(val index: Int, val adapter: Int, val period: Int, val scratch: Int)

/**
 * The start of the list: the period is cast, a missing one leaves the method, and then the new list is created. Its
 * register holds nothing yet, so the hook may use it. [Method] reads the adapter's fields through one register before.
 */
internal fun Method.shownPeriod(): ShownPeriod {
    val code = implementation!!.instructions.toList()
    fun type(index: Int) = ((code[index] as? ReferenceInstruction)?.reference as? TypeReference)?.type
    val cast = code.indices.filter { code[it].opcode == Opcode.CHECK_CAST && type(it) == STATISTICS_PERIOD }.singleOrNull()
        ?: throw PatchException("$definingClass->$name does not cast one statistics period")
    val period = (code[cast] as OneRegisterInstruction).registerA
    val left = code[cast + 1]
    if (left.opcode != Opcode.IF_EQZ || (left as OneRegisterInstruction).registerA != period ||
        code[cast + 2].opcode != Opcode.NEW_INSTANCE || type(cast + 2) != "Ljava/util/ArrayList;"
    ) throw PatchException("$definingClass->$name does not start its list after the statistics period")
    val adapter = code.take(cast).filter { it.opcode == Opcode.IGET_OBJECT || it.opcode == Opcode.IGET }
        .map { (it as TwoRegisterInstruction).registerB }.distinct().singleOrNull()
        ?: throw PatchException("$definingClass->$name does not read its fields through one register")
    val scratch = (code[cast + 2] as OneRegisterInstruction).registerA
    if (setOf(adapter, period, scratch).size != 3) throw PatchException("$definingClass->$name has no free register for the period")
    return ShownPeriod(cast + 2, adapter, period, scratch)
}

/** The adapter's Context field, as the list itself reads it. */
internal fun Method.contextField(): FieldReference = implementation!!.instructions.filter { it.opcode == Opcode.IGET_OBJECT }
    .map { (it as ReferenceInstruction).reference as FieldReference }.filter { it.type == CONTEXT }.distinctBy { "${it.definingClass}->${it.name}" }
    .singleOrNull() ?: throw PatchException("$definingClass->$name does not read one Context")

private fun BytecodePatchContext.requireStatistics() {
    requireGetters("Copy match statistics", STATISTICS_REFLECTED)
    val sides = classDefBy("${STATISTICS}Item;").methods.filter {
        it.name in setOf("getHome", "getAway") && it.returnType == "Ljava/lang/String;" && it.parameterTypes.map(CharSequence::toString) == listOf(TEAM_SIDES)
    }
    if (sides.size != 2 || classDefBy(TEAM_SIDES).fields.none { it.name == "ORIGINAL" }) {
        throw PatchException("Copy match statistics: a statistic no longer gives the value of each side")
    }
}

// 2026-12-26. The item sits in the same menu as "Copy match details" and learns the match from the same method; both
// patches work alone. The statistics come from the tab's own list, at the moment it is filled. The app's two
// translation methods take the place of the bodies of CopyStatistics' stand-ins, which return the English name.
@Suppress("unused")
val copyStatisticsPatch = sofascoreControls.featurePatch(COPY_STATISTICS, default = true) {
    classDefBy(SOFASCORE_COPY_STATISTICS)
    requireStatistics()
    val (menu, match) = matchPageMethods("Copy match statistics")
    val list = StatisticsListFingerprint.method
    val shown = list.shownPeriod()
    list.requireNoBranchTargetAt(shown.index, "Copy match statistics")
    val context = list.contextField()
    val translations = mapOf("statisticName" to StatisticNameFingerprint.method, "periodName" to PeriodNameFingerprint.method)

    list.addHevalGate(COPY_STATISTICS.id, shown.index, shown.scratch) { v ->
        """
            iget-object $v, v${shown.adapter}, ${context.definingClass}->${context.name}:$CONTEXT
            invoke-static { $v, v${shown.period} }, $SOFASCORE_COPY_STATISTICS->onShown(${CONTEXT}Ljava/lang/Object;)V
        """.trimIndent()
    }
    val helper = mutableClassDefBy(SOFASCORE_COPY_STATISTICS)
    translations.forEach { (name, app) ->
        helper.methods.single { it.name == name }.addInstructionsChecked(
            0,
            """
                invoke-static { p0, p1, p2 }, ${app.definingClass}->${app.name}(${CONTEXT}Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object p0
                return-object p0
            """.trimIndent(),
        )
    }
    menu.addHevalGate(COPY_STATISTICS.id) {
        "invoke-static/range { p0 .. p1 }, $SOFASCORE_COPY_STATISTICS->addItem(Ljava/lang/Object;Landroid/view/Menu;)V"
    }
    match.addHevalGate(COPY_STATISTICS.id) {
        "invoke-static/range { p0 .. p1 }, $SOFASCORE_COPY_STATISTICS->onMatch(Ljava/lang/Object;Ljava/lang/Object;)V"
    }
}
