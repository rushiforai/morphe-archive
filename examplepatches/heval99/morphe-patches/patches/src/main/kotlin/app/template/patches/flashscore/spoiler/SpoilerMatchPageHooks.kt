package app.template.patches.flashscore.spoiler

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.flashscore.competitions.FEED_HEADER_ID
import app.template.patches.flashscore.competitions.FEED_NAME
import app.template.patches.flashscore.competitions.FEED_NAME_PART_1
import app.template.patches.flashscore.competitions.FEED_NAME_PART_2
import app.template.patches.flashscore.competitions.FEED_TEMPLATE_ID
import app.template.patches.flashscore.competitions.FEED_TOURNAMENT_ID
import app.template.patches.flashscore.competitions.LEAGUE_MODEL_TO_STRING
import app.template.patches.flashscore.competitions.leagueFeedFields
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val STRING = "Ljava/lang/String;"
private const val VIEW = "Landroid/view/View;"
private const val TEXT_VIEW = "Landroid/widget/TextView;"
private const val CONTEXT = "Landroid/content/Context;"
private const val OBJECT = "Ljava/lang/Object;"
internal const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
internal const val BUNDLE = "Landroid/os/Bundle;"
internal val ON_CREATE_VIEW_PARAMS = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", BUNDLE)

private const val WIDGETS = "Leu/livesport/LiveSport_cz/fragment/detail/event/widget/"

/** The match page's tabs (kept Hilt fragment names): a placeholder while their match is hidden. */
internal val MATCH_TAB_FRAGMENTS = listOf(
    "eventSummary/EventSummaryTabFragment", "eventStatistics/EventStatisticsTabFragment",
    "lineups/LineupsTabFragment", "matchCommentary/MatchCommentaryFragment",
    "eventPlayersStats/tab/EventPlayersStatsTabFragment", "eventPlayersStats/detail/EventPlayerStatsDetailFragment",
    "eventPlayerStatsCard/EventPlayerStatsCardFragment", "playerStatistics/PlayerStatisticsTabFragment",
    "matchHighlights/MatchHighlightsTabFragment", "matchReport/MatchReportTabFragment",
    "matchHistory/RoundByRoundTabFragment", "eventH2H/EventH2HTabFragment", "eventOdds/EventOddsTabFragment",
    "eventNews/EventNewsTabFragment",
).map { "$WIDGETS$it;" }

/** The standings screens: the match page's Standings tab, a competition's and a team's standings. */
internal val STANDINGS_FRAGMENTS = listOf(
    "Leu/livesport/eventstandings/EventStandingsTabFragment;",
    "Leu/livesport/leaguestandingslegacy/LeagueStandingsFragment;",
    "Leu/livesport/participantstandings/ParticipantStandingsTabFragment;",
)

/** The match page fragments (duel and no-duel); their views map header binds to an event id. */
internal val DETAIL_FRAGMENTS = listOf(
    "Leu/livesport/LiveSport_cz/fragment/detail/event/duel/DetailDuelEventFragment;",
    "Leu/livesport/LiveSport_cz/fragment/detail/event/noDuel/DetailNoDuelEventFragment;",
)

/** The match page header's view holder (kept name); list rows share its base class and fillers. */
internal const val DETAIL_HEADER_HOLDER = "Leu/livesport/LiveSport_cz/view/event/detail/header/duel/DuelViewHolder;"

/** The header views SpoilerFree.headerView answers, in SpoilerFree.HEADER_VIEWS order (kept field names). */
internal val HEADER_VIEW_FIELDS = listOf(
    "homeResult", "awayResult",
    "homeResultPenalties", "awayResultPenalties", "totalResultPenalties", "resultBox",
    "homeDrawWinnerIndicator", "awayDrawWinnerIndicator",
)

/** The app's stage-type enum names; Finished must have id 3 (SpoilerMarks.FINISHED). */
internal val STAGE_TYPE_NAMES = listOf("Scheduled", "Live", "Finished")
internal const val FINISHED_STAGE_TYPE = 3

private fun Method.params() = parameterTypes.map(CharSequence::toString)
private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/**
 * A planned onCreateView hook: SpoilerFree.enterView(this) at entry, and each returned view goes through
 * SpoilerFree.[hook](view) (which takes the fragment back off enterView's stack). p0 is not live at the
 * returns (the methods reuse its register), hence the entry call.
 */
internal class FragmentViewHook(val type: String, val method: MutableMethod, val hook: String)

/** The onCreateView(LayoutInflater, ViewGroup, Bundle)View of [type] for [hook]; every return must fit a move-result. */
internal fun BytecodePatchContext.fragmentViewHook(type: String, hook: String): FragmentViewHook {
    val found = mutableClassDefBy(type).methods.filter {
        it.name == "onCreateView" && it.params() == ON_CREATE_VIEW_PARAMS && it.returnType == VIEW && it.implementation != null
    }
    val method = found.singleOrNull() ?: throw PatchException("$type: ${found.size} onCreateView methods, expected one")
    val insns = method.implementation!!.instructions.toList()
    val returns = insns.filter { it.opcode == Opcode.RETURN_OBJECT }
    if (returns.isEmpty()) throw PatchException("$type->onCreateView has no return-object")
    returns.forEach {
        val v = (it as OneRegisterInstruction).registerA
        if (v > 255) throw PatchException("$type->onCreateView returns v$v (above v255)")
    }
    method.requireNoBranchTargetAt(0, "Spoiler-free fragment entry hook")
    return FragmentViewHook(type, method, hook)
}

/**
 * Before each return-object vX: vX = SpoilerFree.[hook](vX) (branches to the return run it too, the labels
 * move); then SpoilerFree.enterView(p0) at index 0, while p0 still holds this.
 */
internal fun FragmentViewHook.apply() {
    val code = method.implementation!!
    val returns = code.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
    returns.sortedDescending().forEach { at ->
        val v = (code.instructions[at] as OneRegisterInstruction).registerA
        method.addInstructionsAtControlFlowLabelChecked(
            at,
            """
                invoke-static/range { v$v .. v$v }, $SPOILER_FREE->$hook($VIEW)$VIEW
                move-result-object v$v
            """,
        )
    }
    val p0 = code.registerCount - 4
    method.addInstructionsChecked(0, "invoke-static/range { v$p0 .. v$p0 }, $SPOILER_FREE->enterView($OBJECT)V")
}

/** A planned header filler hook: SpoilerFree.onHeader(holder) before each return-void. */
internal class HeaderFillerHook(val method: MutableMethod, val holderRegister: Int)

/** Everything the match page and standings surfaces need, found before the first edit. */
internal class MatchPageSites(
    val tabs: List<FragmentViewHook>,
    val standings: List<FragmentViewHook>,
    val details: List<FragmentViewHook>,
    val fillers: List<HeaderFillerHook>,
    val headerHolder: String,
    val headerFields: List<FieldReference>,
    val model: ClassDef,
    val stageField: FieldReference,
    val holderField: FieldReference,
    val leagueField: FieldReference,
    val league: ClassDef,
    val feedFields: Map<String, FieldReference>,
)

/**
 * The header fillers: the D(Context, Object, Object)V methods that read the holder's kept homeResult
 * TextView (26.12.1: af4, f33, jok, w64). The holder (p2) must never be written.
 */
private fun BytecodePatchContext.headerFillers(): Pair<String, List<HeaderFillerHook>> {
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { m ->
            if (m.returnType == "V" && !m.isStatic() && m.params() == listOf(CONTEXT, OBJECT, OBJECT) && m.implementation != null &&
                m.implementation!!.instructions.any { insn ->
                    insn.opcode == Opcode.IGET_OBJECT && insn.fieldRef()?.let { it.name == "homeResult" && it.type == TEXT_VIEW } == true
                }
            ) found += classDef.type to m
        }
    }
    if (found.isEmpty()) throw PatchException("no (Context, Object, Object)V header filler reads homeResult")
    val holders = found.flatMap { (_, m) ->
        m.implementation!!.instructions.mapNotNull { insn -> insn.fieldRef()?.takeIf { it.name == "homeResult" && it.type == TEXT_VIEW }?.definingClass }
    }.toSet()
    val holder = holders.singleOrNull() ?: throw PatchException("the header fillers read homeResult of $holders, expected one holder class")
    val hooks = found.map { (type, m) ->
        val method = mutableClassDefBy(type).methods.single { it.name == m.name && it.params() == m.params() && it.returnType == "V" }
        val code = method.implementation!!
        val p2 = code.registerCount - 2
        // p2 is the holder (the filler casts it to the holder class); its register is reused later, so
        // the holder is handed over at entry (SpoilerFree.enterHeader) and taken back at each return.
        method.requireNoBranchTargetAt(0, "Spoiler-free header entry hook")
        if (code.instructions.none { it.opcode == Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA == p2 && (it as ReferenceInstruction).reference.toString() == holder }) {
            throw PatchException("$type->${m.name} does not cast p2 to $holder")
        }
        if (code.instructions.none { it.opcode == Opcode.RETURN_VOID }) throw PatchException("$type->${m.name} has no return-void")
        HeaderFillerHook(method, p2)
    }
    return holder to hooks
}

internal fun BytecodePatchContext.findMatchPageSites(): MatchPageSites {
    val tabs = MATCH_TAB_FRAGMENTS.map { fragmentViewHook(it, "tabView") }
    val standings = STANDINGS_FRAGMENTS.map { fragmentViewHook(it, "standingsView") }
    val details = DETAIL_FRAGMENTS.map { fragmentViewHook(it, "detailView") }

    // The header: the fillers' holder class, the header holder must be one, and the kept view fields.
    val (holder, fillers) = headerFillers()
    val headerClass = classDefBy(DETAIL_HEADER_HOLDER)
    var superType: String? = headerClass.superclass
    while (superType != null && superType != holder) superType = classDefByOrNull(superType)?.superclass
    if (superType != holder) throw PatchException("$DETAIL_HEADER_HOLDER does not extend the fillers' holder $holder")
    val holderClass = classDefBy(holder)
    val headerFields = HEADER_VIEW_FIELDS.map { name ->
        val field = holderClass.fields.singleOrNull { it.name == name && !AccessFlags.STATIC.isSet(it.accessFlags) }
            ?: throw PatchException("$holder no longer has the view field $name")
        if (!field.type.startsWith("Landroid/widget/")) throw PatchException("$holder.$name is ${field.type}, expected a widget")
        field
    }

    // The event model's stage type: the int field an EventModel ()Z method passes to the static
    // (I)<stage enum> lookup, the enum whose <clinit> names Scheduled, Live and Finished (Finished = 3).
    val model = classByToString(EVENT_MODEL_TO_STRING)
    val stageEnums = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.superclass == "Ljava/lang/Enum;") {
            val strings = classDef.methods.firstOrNull { it.name == "<clinit>" }?.implementation?.instructions
                ?.mapNotNull { it.stringRef() }?.toList() ?: return@classDefForEach
            if (strings.take(3) == STAGE_TYPE_NAMES) stageEnums += classDef
        }
    }
    // Two enums start with those names (26.12.1: u48 and another); the stage-type one is the one EventModel looks up.
    val modelLookups = model.methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() && !it.isStatic() && it.implementation != null }
        .flatMap { m -> m.implementation!!.instructions.mapNotNull { insn -> insn.methodRef()?.takeIf { insn.opcode == Opcode.INVOKE_STATIC } } }
        .filter { ref -> ref.parameterTypes.map(CharSequence::toString) == listOf("I") }
        .map { it.returnType }.toSet()
    val lookedUp = stageEnums.filter { it.type in modelLookups }
    val stageEnum = lookedUp.singleOrNull()
        ?: throw PatchException("${lookedUp.size} of the ${stageEnums.size} enums starting with ${STAGE_TYPE_NAMES.joinToString()} are looked up by ${model.type}, expected one (the stage types)")
    val clinit = stageEnum.methods.single { it.name == "<clinit>" }.implementation!!.instructions.toList()
    val finishedAt = clinit.indexOfFirst { it.stringRef() == "Finished" }
    val finishedId = clinit.drop(finishedAt + 1).takeWhile { it.methodRef()?.name != "<init>" }
        .mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }.lastOrNull()
    if (finishedId != FINISHED_STAGE_TYPE) throw PatchException("${stageEnum.type}: Finished has id $finishedId, expected $FINISHED_STAGE_TYPE")
    val stageReads = model.methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() && !it.isStatic() && it.implementation != null }
        .mapNotNull { m ->
            val insns = m.implementation!!.instructions.toList()
            val lookup = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC && insn.methodRef()?.let { it.returnType == stageEnum.type && it.parameterTypes.map(CharSequence::toString) == listOf("I") } == true
            }
            if (lookup < 0) null else insns.take(lookup).lastOrNull { it.opcode == Opcode.IGET }?.fieldRef()
                ?.takeIf { it.definingClass == model.type && it.type == "I" }
        }.distinctBy { it.name }
    val stageField = stageReads.singleOrNull()
        ?: throw PatchException("${model.type}: ${stageReads.size} int fields go to the ${stageEnum.type} lookup, expected one (the stage type)")

    // The league: EventModel -> league holder -> LeagueModel, and the feed fields of its stage, season and template ids.
    val league = classByToString(LEAGUE_MODEL_TO_STRING)
    val holderFields = model.fields.filter { field ->
        !AccessFlags.STATIC.isSet(field.accessFlags) && field.type.startsWith("L") && !field.type.startsWith("Ljava/") &&
            field.type != league.type && classDefByOrNull(field.type)?.fields?.count {
                it.type == league.type && !AccessFlags.STATIC.isSet(it.accessFlags)
            } == 1
    }
    val holderField = holderFields.singleOrNull()
        ?: throw PatchException("${model.type} has ${holderFields.size} fields holding one ${league.type}, expected one (the league)")
    val leagueField = classDefBy(holderField.type).fields.single { it.type == league.type && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val feedFields = leagueFeedFields(
        holderField.type, league.type,
        listOf(FEED_NAME, FEED_NAME_PART_1, FEED_NAME_PART_2, FEED_TEMPLATE_ID, FEED_HEADER_ID, FEED_TOURNAMENT_ID),
    )
    val distinct = listOf(FEED_HEADER_ID, FEED_TOURNAMENT_ID, FEED_TEMPLATE_ID).map { feedFields.getValue(it).name }.toSet()
    if (distinct.size != 3) throw PatchException("${league.type}: the stage, season and template ids share fields $distinct")

    return MatchPageSites(
        tabs, standings, details, fillers, holder, headerFields, model, stageField, holderField, leagueField, league, feedFields,
    )
}

/** Writes the stubs and adds every match page, standings and header hook. */
internal fun BytecodePatchContext.applyMatchPageSites(sites: MatchPageSites) {
    val extension = mutableClassDefBy(SPOILER_FREE).methods
    val model = sites.model.type
    val league = sites.league.type
    extension.stub(SPOILER_FREE, "stageType").rewriteStub(
        """
            check-cast p0, $model
            iget p0, p0, $model->${sites.stageField.name}:I
            return p0
        """,
    )
    extension.stub(SPOILER_FREE, "eventLeague").rewriteStub(
        """
            check-cast p0, $model
            iget-object p0, p0, $model->${sites.holderField.name}:${sites.holderField.type}
            if-eqz p0, :none
            iget-object p0, p0, ${sites.holderField.type}->${sites.leagueField.name}:$league
            :none
            return-object p0
        """,
    )
    fun leagueRead(stub: String, key: String) {
        val field = sites.feedFields.getValue(key)
        extension.stub(SPOILER_FREE, stub).rewriteStub(
            """
                check-cast p0, $league
                iget-object p0, p0, $league->${field.name}:$STRING
                return-object p0
            """,
        )
    }
    leagueRead("leagueStage", FEED_HEADER_ID)
    leagueRead("leagueTournament", FEED_TOURNAMENT_ID)
    leagueRead("leagueTemplate", FEED_TEMPLATE_ID)
    extension.stub(SPOILER_FREE, "fragmentArguments").rewriteStub(
        """
            check-cast p0, $FRAGMENT
            invoke-virtual { p0 }, $FRAGMENT->getArguments()$BUNDLE
            move-result-object p0
            return-object p0
        """,
    )
    extension.stub(SPOILER_FREE, "isDetailHeader").rewriteStub(
        """
            instance-of p0, p0, $DETAIL_HEADER_HOLDER
            return p0
        """,
    )
    // headerView(holder, which): one branch per field, null for any other index. The stub has no free
    // register (2 registers: p0 = v0 the holder, p1 = v1 the index), so it counts p1 down in place instead of
    // loading each index into a scratch register, and reuses p0 for the field read and the null answer.
    val holder = sites.headerHolder
    val branches = sites.headerFields.withIndex().joinToString("\n") { (i, field) ->
        """
            ${if (i == 0) "" else "add-int/lit8 p1, p1, -0x1"}
            if-nez p1, :not_$i
            iget-object p0, p0, $holder->${field.name}:${field.type}
            return-object p0
            :not_$i
        """
    }
    extension.stub(SPOILER_FREE, "headerView").rewriteStub(
        """
            check-cast p0, $holder
            $branches
            const/4 p0, 0x0
            return-object p0
        """,
    )

    (sites.tabs + sites.standings + sites.details).forEach { it.apply() }
    sites.fillers.forEach { filler ->
        val code = filler.method.implementation!!
        val returns = code.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        returns.sortedDescending().forEach { at ->
            filler.method.addInstructionsAtControlFlowLabelChecked(at, "invoke-static { }, $SPOILER_FREE->onHeader()V")
        }
        filler.method.addInstructionsChecked(
            0,
            "invoke-static/range { v${filler.holderRegister} .. v${filler.holderRegister} }, $SPOILER_FREE->enterHeader($OBJECT)V",
        )
    }
}
