package app.template.patches.fotmob.spoiler

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.fotmob.models.SPOILER_NAMES_STUB
import app.template.patches.fotmob.models.key
import app.template.patches.fotmob.models.matchStatusConstants
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.resolveSpoilerFields
import app.template.patches.fotmob.models.writeModelNames
import app.template.patches.fotmob.matchtabs.matchTabsHookPatch
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.ReferenceType
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.methodCall
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val SPOILER_FREE ="Lapp/template/extension/fotmob/SpoilerFree;"
internal const val LIVE_SCORE_WIDGET = "Lcom/mobilefootie/appwidget/LiveScoreAppWidget\$Companion;"
private const val MATCH = "Lcom/fotmob/models/Match;"
internal const val MATCH_STATUS = "Lcom/fotmob/models/Match\$MatchStatus;"
private const val MATCH_AGGREGATE_STATUS = "Lcom/fotmob/models/Match\$AggregateStatus;"
private const val LEAGUE = "Lcom/fotmob/models/League;"
private const val MATCH_ACTIVITY = "Lcom/fotmob/android/feature/match/ui/MatchActivity;"
private const val LIVE_UPDATE_WORKER = "Lcom/fotmob/android/feature/liveupdate/worker/LiveUpdateWorker;"
private const val REMOTE_MESSAGE = "Lcom/google/firebase/messaging/RemoteMessage;"
private const val BUNDLE = "Landroid/os/Bundle;"

internal val SPOILER_FREE_MODE = HevalFeature(
    id = "fotmob.spoiler_free",
    calm = true,
    name = "Spoiler-free mode",
    description = "Hides live scores and alerts for matches and competitions you mark.",
    category = FotMobControlsCategory.SPOILER_FREE,
    icon = "eye_off",
)

/** The matches marked on their match page (FotMob match ids); the user can un-mark them here. */
internal val SPOILER_FREE_MATCHES = HevalListFeature(
    id = "fotmob.spoiler_matches",
    name = "Marked matches",
    description = "Matches you marked on their match page; remove one to show its score again.",
    category = FotMobControlsCategory.SPOILER_FREE,
    icon = "eye_off",
    dependencies = listOf(SPOILER_FREE_MODE.id),
)

/** The competitions marked on their page (league ids, like "Hidden competitions"). */
internal val SPOILER_FREE_COMPETITIONS = HevalListFeature(
    id = "fotmob.spoiler_competitions",
    name = "Marked competitions",
    description = "Competitions you marked on their page; remove one to show its scores again.",
    category = FotMobControlsCategory.SPOILER_FREE,
    icon = "eye_off",
    dependencies = listOf(SPOILER_FREE_MODE.id),
)

// One switch per surface, each default on and each off while the master switch is off, so the user
// chooses what gets hidden. A hook checks its own surface (SpoilerFree.hidesScoreIn* / blocksPush).
private fun spoilerSurface(id: String, name: String, description: String, default: Boolean = true) = HevalFeature(
    id = id,
    // The Calm mode preset turns spoiler protection on; keeping final scores hidden stays the user's call.
    calm = default,
    name = name,
    description = description,
    category = FotMobControlsCategory.SPOILER_FREE,
    default = default,
    icon = "eye_off",
    dependencies = listOf(SPOILER_FREE_MODE.id),
)

internal val SPOILER_FREE_NOTIFICATIONS = spoilerSurface(
    "fotmob.spoiler_notifications", "Hide alerts for marked matches",
    "Blocks alerts and hides the live notification score until a marked match is over.",
)
internal val SPOILER_FREE_LISTS = spoilerSurface(
    "fotmob.spoiler_lists", "Hide scores in match lists",
    "Hides the score in match lists and the league table while a marked match is live.",
)
internal val SPOILER_FREE_MATCH_PAGE = spoilerSurface(
    "fotmob.spoiler_match_page", "Hide scores on the match page",
    "Hides the score and the tabs that show it for a marked match while it is live.",
)
internal val SPOILER_FREE_WIDGET = spoilerSurface(
    "fotmob.spoiler_widget", "Hide scores in the widget",
    "Hides the score in the live score and team widgets while a marked match is live.",
)

/**
 * Off by default (2026-11-22, owner): a marked match shows its score again once it is over; with
 * this on it stays hidden after full time too, on every surface and for the full-time alert.
 */
internal val SPOILER_FREE_KEEP_FINAL = spoilerSurface(
    "fotmob.spoiler_keep_final", "Keep final scores hidden",
    "Keeps the score of a marked match hidden after full time too.",
    default = false,
)

/**
 * FotMob's Match.MatchStatus constants after which a match is over (SpoilerRules.FINISHED in the
 * extension, which reads them by name). The patch checks they still exist, so a rename fails here
 * instead of leaving finished matches hidden.
 */
internal val FINISHED_STATUSES = listOf("Finished", "AfterExtraTime", "AfterPenalties", "AwardedWin", "Aborted", "Cancelled")

/** The live statuses the rule relies on being separate constants (they keep the score hidden). */
private val LIVE_STATUSES = listOf("FirstHalf", "Pause", "SecondHalf", "FirstExtraHalf", "SecondExtraHalf", "PauseExtraTime",
    "PenaltiesAreHappening", "After90Minutes", "WaitingForExtratime", "WaitingForPenalties", "Interrupted", "Started", "NotStarted")

/**
 * The MenuProvider.onCreateMenu(Menu, MenuInflater) that inflates [menu] (R8 renames the provider
 * and the method, so it is found by the menu resource id and the inflate call). Exactly one.
 */
internal fun BytecodePatchContext.menuBuilder(menu: String): MutableMethod {
    val id = resourceId(ResourceType.MENU, menu).toInt()
    val matches = Fingerprint(
        returnType = "V",
        parameters = listOf("Landroid/view/Menu;", "Landroid/view/MenuInflater;"),
        filters = listOf(
            literal(id),
            methodCall(definingClass = "Landroid/view/MenuInflater;", name = "inflate"),
        ),
    ).matchAllOrNull().orEmpty()
    if (matches.size != 1) {
        throw PatchException("menu/$menu: expected one (Menu, MenuInflater) builder inflating it, found ${matches.size}")
    }
    val method = matches.single().method
    if (AccessFlags.STATIC.isSet(method.accessFlags)) throw PatchException("$method is static")
    return method
}

/** The one field of the provider's own class the builder reads with iget-object: its activity. */
internal fun MutableMethod.hostField(): FieldReference {
    val fields = instructions
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .filter { it.definingClass == definingClass }
        .distinctBy { "${it.name}:${it.type}" }
    return fields.singleOrNull()
        ?: throw PatchException("$definingClass->$name reads ${fields.size} object fields of its own class, expected one (the activity)")
}

private val FieldReference.smali get() = "$definingClass->$name:$type"

internal fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/**
 * Behind the switch at entry: `SpoilerFree.<helper>(menu, activity)`, then the stock builder. The
 * scratch v0 holds the activity; when p1 (the menu) is above v15 the 4-bit iget/invoke cannot name
 * the parameters, so they are copied into v0 and v1 first (that needs a second local).
 */
private fun MutableMethod.addMenuItemHook(host: FieldReference, helper: String) {
    val registers = implementation!!.registerCount
    val locals = registers - (parameterTypes.size + 1)
    val call = "$SPOILER_FREE->$helper(Landroid/view/Menu;Ljava/lang/Object;)V"
    val compact = locals + 1 <= 15 // p1's real index (p0 = v<locals>)
    if (!compact && locals < 2) throw PatchException("$definingClass->$name has $locals local registers, the menu hook needs two")
    addHevalGate(SPOILER_FREE_MODE.id) { v ->
        if (compact) {
            """
                iget-object $v, p0, ${host.smali}
                invoke-static { p1, $v }, $call
            """
        } else {
            """
                move-object/from16 $v, p0
                iget-object v1, $v, ${host.smali}
                move-object/from16 $v, p1
                invoke-static { $v, v1 }, $call
            """
        }
    }
}

/**
 * What the patch resolved from the (R8-renamed, 243) models: [names] are the FotMobModels keys
 * ("Match.id") written into the extension, [statusFields] the MatchStatus constants' static field
 * by their runtime name ("NotStarted" -> "a"; a constant R8 left without a field is not in it).
 */
internal class SpoilerModels(val names: Map<String, String>, val statusFields: Map<String, String>) {
    fun name(key: String) = names[key] ?: throw PatchException("$key was not resolved")
}

/**
 * Resolves the fields SpoilerFree reads (Match.id/league/status/aggregate status, League.id/parentId),
 * writes them into FotMobModels.spoilerNames and checks the MatchStatus constants its finished rule
 * compares with by their runtime NAME (the enum's constant names are still the original ones, the
 * static fields are not). Any field with no or several candidates fails the patch.
 */
private fun BytecodePatchContext.resolveSpoilerModels(): SpoilerModels {
    val names = resolveSpoilerFields(modelSource())
    writeModelNames(SPOILER_NAMES_STUB, names)
    val statuses = matchStatusConstants(classDefBy(MATCH_STATUS))
    // Postponed: SpoilerRules.NOT_PLAYED (the match page tabs stay for it).
    val missing = (FINISHED_STATUSES + LIVE_STATUSES + listOf("KickOffDelayed", "Postponed")).filterNot(statuses.names::contains)
    if (missing.isNotEmpty()) throw PatchException("$MATCH_STATUS no longer has the constants $missing")
    return SpoilerModels(names, statuses.fields)
}

internal fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference

/**
 * Match's "has the match started" check (243: i()Z): the instance ()Z that compares the status field
 * with the NotStarted and KickOffDelayed constants and calls nothing. Its siblings (live, finished)
 * call it, take a status or read it through WhenMappings.
 */
internal fun BytecodePatchContext.startedCheck(models: SpoilerModels): Method {
    fun constant(name: String) = models.statusFields[name]
        ?: throw PatchException("$MATCH_STATUS: the constant $name has no static field to compare with")
    val notStarted = constant("NotStarted")
    val kickOffDelayed = constant("KickOffDelayed")
    fun Method.readsStatus(field: String) = implementation?.instructions?.any {
        it.opcode == Opcode.SGET_OBJECT && it.fieldRef()?.let { f -> f.definingClass == MATCH_STATUS && f.name == field } == true
    } == true
    val candidates = classDefBy(MATCH).methods.filter { m ->
        m.returnType == "Z" && m.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.readsStatus(notStarted) && m.readsStatus(kickOffDelayed) &&
            m.implementation!!.instructions.none { it.opcode.referenceType == ReferenceType.METHOD }
    }
    return candidates.singleOrNull()
        ?: throw PatchException("$MATCH: ${candidates.size} \"has started\" checks, expected one")
}

/**
 * The home-screen live score widget. LiveScoreAppWidget.Companion's match row builder (static
 * (Context, Match, ...)RemoteViews; 242 added float and flag parameters, so only the first two are
 * matched) hands the match to a model builder, static (Context, Match, String) that returns the row's
 * state. That builder asks the Match whether it has started several times: the first result is stored
 * as the state's "show the score" flag and the others pick the status text. Each started check
 * answers "not started" for a marked match, so the row shows the kickoff time and no score or status.
 * (241 had the checks and the status label inside the row builder itself.)
 */
private fun BytecodePatchContext.widgetScoreHook(models: SpoilerModels): () -> Unit {
    val rows = mutableClassDefBy(LIVE_SCORE_WIDGET).methods.filter {
        it.returnType == "Landroid/widget/RemoteViews;" && AccessFlags.STATIC.isSet(it.accessFlags) &&
            !AccessFlags.SYNTHETIC.isSet(it.accessFlags) &&
            it.parameterTypes.take(2).map(CharSequence::toString) == listOf("Landroid/content/Context;", MATCH)
    }
    if (rows.size != 1) throw PatchException("$LIVE_SCORE_WIDGET: ${rows.size} match row builders, expected one")
    val row = rows.single()
    val started = startedCheck(models)

    val builderRefs = row.instructions.mapNotNull { it.methodRef() }.filter {
        it.returnType != "V" && it.returnType != "Landroid/widget/RemoteViews;" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", MATCH, "Ljava/lang/String;")
    }.distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes}" }
    val builderRef = builderRefs.singleOrNull()
        ?: throw PatchException("${row.definingClass}->${row.name}: ${builderRefs.size} widget state builders, expected one")
    val builder = mutableClassDefBy(builderRef.definingClass).methods.single {
        it.name == builderRef.name && it.returnType == builderRef.returnType &&
            it.parameterTypes.map(CharSequence::toString) == builderRef.parameterTypes.map(CharSequence::toString)
    }

    val insns = builder.instructions.toList()
    fun MethodReference.isStarted() = definingClass == MATCH && name == started.name && returnType == "Z" && parameterTypes.isEmpty()
    val calls = insns.indices.filter { insns[it].opcode == Opcode.INVOKE_VIRTUAL && insns[it].methodRef()?.isStarted() == true }
    if (calls.isEmpty()) throw PatchException("${builder.definingClass}->${builder.name}: no started check")
    val sites = calls.map { call ->
        if (insns[call + 1].opcode != Opcode.MOVE_RESULT) {
            throw PatchException("${builder.definingClass}->${builder.name}: a started check has no result move")
        }
        val flag = (insns[call + 1] as OneRegisterInstruction).registerA
        val match = (insns[call] as FiveRegisterInstruction).registerC
        if (flag == match) throw PatchException("${builder.definingClass}->${builder.name}: a result overwrites the match register")
        Triple(call, flag, match)
    }

    // Later sites first, so the earlier indexes stay valid.
    return { sites.reversed().forEach { (call, flag, match) -> builder.applyWidgetHook(call, flag, match) } }
}

private fun MutableMethod.applyWidgetHook(startedCall: Int, flag: Int, startedMatch: Int) {
    // A started, marked match counts as not started, so the state takes the kickoff-time branch.
    addInstructionsWithLabelsChecked(
        startedCall + 2,
        """
            if-eqz v$flag, :spoiler_keep
            invoke-static/range { v$startedMatch .. v$startedMatch }, $SPOILER_FREE->hidesScoreInWidget(Ljava/lang/Object;)Z
            move-result v$flag
            xor-int/lit8 v$flag, v$flag, 0x1
        """,
        ExternalLabel("spoiler_keep", getInstruction(startedCall + 2)),
    )
}

/** The score format the live rows, the match page header and the live-update worker share. */
internal const val SCORE_FORMAT = "%d %s- %d"

/**
 * The match rows: every method that formats the live score ([SCORE_FORMAT]) and asks a Match whether
 * it has started (241: the live row, the fixture row, the match page header, two view-holder methods
 * and the live-update worker). Each started check answers "not started" for a marked match, so the
 * code takes its kickoff-time branch exactly as the widget row does. The fixture row (competition and
 * team pages) draws the score from two other checks instead, see [FixtureRow], the tie row from a
 * parameter, see [tieRow]; the match page header also writes the aggregate, behind the "has an
 * aggregate" flag alone. Methods that format the score without the started check (the form line, the
 * holder-based builders, the shared string helper) cannot be reached this way.
 */
private fun BytecodePatchContext.scoreRowHooks(models: SpoilerModels): () -> Unit {
    val started = startedCheck(models)
    fun MethodReference.isStarted() = definingClass == MATCH && name == started.name && returnType == "Z" && parameterTypes.isEmpty()
    fun Instruction.isScoreFormat() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == SCORE_FORMAT

    // Collect first: the class list must not change while it is walked.
    val targets = mutableListOf<Triple<String, Method, String>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@forEach
            if (insns.any { it.isScoreFormat() } && insns.any { it.methodRef()?.isStarted() == true }) {
                targets += Triple(classDef.type, method, rowHelper(classDef))
            }
        }
    }
    if (targets.isEmpty()) {
        throw PatchException("no method formats the live score (\"$SCORE_FORMAT\") and asks Match whether it started")
    }
    val listRows = targets.filter { it.third == "hidesScoreInLists" }.map { it.second }
    val fixtureRow = fixtureRow(started, listRows)
    val tieRow = tieRow(models, listRows)
    val hasAggregate = MatchRowAggregateFingerprint.method.instructions.single { it.isMatchBooleanRead() }.fieldRef()!!.name
    fun Instruction.isHeaderAggregate(helper: String) =
        helper == "hidesScoreOnMatchPage" && isMatchBooleanRead() && fieldRef()!!.name == hasAggregate
    if (targets.none { (_, method, helper) -> method.implementation!!.instructions.any { it.isHeaderAggregate(helper) } }) {
        throw PatchException("the match page header no longer asks Match whether there is an aggregate")
    }

    return {
        for ((type, found, helper) in targets) {
            val row = mutableClassDefBy(type).methods.single { it.sameAs(found) }
            val insns = row.instructions.toList()
            val isFixtureRow = found.definingClass == fixtureRow.method.definingClass && found.sameAs(fixtureRow.method)
            val checks = if (isFixtureRow) fixtureRow.checks + started.name else setOf(started.name)
            val isTieRow = found.definingClass == tieRow.method.definingClass && found.sameAs(tieRow.method)
            // Later site first, so the earlier indexes stay valid.
            for (site in insns.indices.reversed()) {
                val insn = insns[site]
                when {
                    insn.isMatchCheck(checks) -> row.hideFlagAt(site, insns, helper)
                    insn.isHeaderAggregate(helper) -> row.hideFlagAfterGet(site, helper)
                    (isFixtureRow || isTieRow) && insn.isMatchInt() -> row.hideCountAt(site)
                    isTieRow && insn.isMatchObject(tieRow.aggregateStatus) -> row.replaceMatchReadWith(site, "aggregateStatusInLists")
                    isTieRow && insn.isMatchObject(tieRow.resultWord) -> (insn as TwoRegisterInstruction).let { get ->
                        row.passThroughAt(site, get.registerA, get.registerB, "resultTextInLists(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;")
                    }
                }
            }
            if (isFixtureRow) row.clearFlagAtEntry(match = 1, flag = fixtureRow.resultFlag)
            if (isTieRow) row.clearFlagAtEntry(match = 4, flag = 3)
        }
    }
}

private fun Instruction.isMatchCheck(names: Set<String>) = methodRef()?.let {
    it.definingClass == MATCH && it.name in names && it.returnType == "Z" && it.parameterTypes.isEmpty()
} == true

private fun Instruction.isMatchBooleanRead() = opcode == Opcode.IGET_BOOLEAN && fieldRef()?.definingClass == MATCH

private fun Instruction.isMatchObject(field: String) = opcode == Opcode.IGET_OBJECT &&
    fieldRef()?.let { it.definingClass == MATCH && it.name == field } == true

private fun Instruction.isMatchInt() = opcode == Opcode.IGET && fieldRef()?.let { it.definingClass == MATCH && it.type == "I" } == true

/**
 * The fixture row of competition and team pages (246: k75.z(Match, Z, Z, I, Z)). It asks Match whether
 * it is finished or in progress ([checks]) to draw the score, and whether it started only for the
 * colour of the minute, so until 2026-12-24 the started check alone left the score of a marked match
 * visible there, live ones included. The won/drawn/lost colour of the team page, behind the parameter
 * [resultFlag] that precedes the team id, tells the result too. Without that flag the row draws the red
 * cards that it otherwise leaves out on a team page, so its counts (goals and red cards, its only int
 * reads of Match) are 0 for a hidden match, as in the main row.
 */
private class FixtureRow(val method: Method, val checks: Set<String>, val resultFlag: Int)

private fun BytecodePatchContext.fixtureRow(started: Method, rows: List<Method>): FixtureRow {
    fun Method.matchChecks() = implementation?.instructions?.mapNotNull { it.methodRef() }.orEmpty()
        .filter { it.definingClass == MATCH && it.returnType == "Z" && it.parameterTypes.isEmpty() }.map { it.name }.toSet()
    // In progress: Match's own check that asks "started" and one other check, "finished".
    val inProgress = classDefBy(MATCH).methods.filter {
        it.returnType == "Z" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            started.name in it.matchChecks() && it.matchChecks().size == 2
    }.singleOrNull() ?: throw PatchException("$MATCH: no single \"in progress\" check (started and not finished)")
    val finished = (inProgress.matchChecks() - started.name).single()
    val row = rows.filter { inProgress.name in it.matchChecks() }.let {
        it.singleOrNull() ?: throw PatchException("${it.size} list rows ask Match whether it is in progress, expected one (the fixture row)")
    }
    val where = "${row.definingClass}->${row.name}"
    if (finished !in row.matchChecks()) throw PatchException("$where: the fixture row no longer asks whether the match is finished")
    if (row.parameterTypes.map(CharSequence::toString) != listOf(MATCH, "Z", "Z", "I", "Z")) {
        throw PatchException("$where: the fixture row takes ${row.parameterTypes}, expected (Match, Z, Z, I, Z)")
    }
    // Two goal counts and two red card counts.
    val ints = row.implementation!!.instructions.count { it.isMatchInt() }
    if (ints != 4) throw PatchException("$where: $ints int reads from Match, expected 4 (goals and red cards)")
    return FixtureRow(row, setOf(inProgress.name, finished), resultFlag = 3)
}

/**
 * The row of a team-vs-team list (246: gs8.a, 245: zn8.a: static-like (Context, holder, Z, Match, Z, Z,
 * Z, listener, Z)). Its caller passes "write the score" as the parameter before the Match, from the
 * finished check alone, and the row asks Match whether it started only for a colour. So with "Keep
 * final scores hidden" a marked match still showed its score and winner there until 2026-12-24. The
 * flag is false for a hidden match, and the winner inputs (aggregate status, result word, goal and
 * penalty counts) are empty, so neither name is bold.
 */
private class TieRow(val method: Method, val aggregateStatus: String, val resultWord: String)

private fun BytecodePatchContext.tieRow(models: SpoilerModels, rows: List<Method>): TieRow {
    val found = rows.filter {
        val types = it.parameterTypes.map(CharSequence::toString)
        types.size == 9 && types.first() == "Landroid/content/Context;" && types.drop(2).take(5) == listOf("Z", MATCH, "Z", "Z", "Z")
    }
    val row = found.singleOrNull() ?: throw PatchException("${found.size} list rows take (Context, holder, Z, Match, Z, Z, Z, ...), expected one (the tie row)")
    val where = "${row.definingClass}->${row.name}"
    if (AccessFlags.STATIC.isSet(row.accessFlags)) throw PatchException("$where is static")
    val insns = row.implementation!!.instructions.toList()
    val aggregateStatus = models.name("Match.StatusAggregate")
    val words = insns.filter { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()!!.let { f -> f.definingClass == MATCH && f.type == "Ljava/lang/String;" } }
    val word = words.singleOrNull()?.fieldRef() ?: throw PatchException("$where: ${words.size} String reads from Match, expected one (the result word)")
    val statuses = insns.count { it.isMatchObject(aggregateStatus) }
    val ints = insns.count { it.isMatchInt() }
    if (statuses != 1 || ints != 4) throw PatchException("$where: $statuses aggregate status and $ints int reads from Match, expected 1 and 4 (goals and penalties)")
    return TieRow(row, aggregateStatus, word.name)
}

/** Passes the count read from a Match at [read] through SpoilerFree: 0 while the score is hidden in lists. */
internal fun MutableMethod.hideCountAt(read: Int) {
    val get = getInstruction<TwoRegisterInstruction>(read)
    if (get.registerA == get.registerB) throw PatchException("$definingClass->$name: the count at $read overwrites the Match register")
    addInstructionsAtControlFlowLabelChecked(
        read + 1,
        """
            invoke-static { v${get.registerB}, v${get.registerA} }, $SPOILER_FREE->countInLists(Ljava/lang/Object;I)I
            move-result v${get.registerA}
        """,
    )
}

/** At the start of a list row: the boolean parameter p[flag] is false when the score of the Match p[match] is hidden. */
private fun MutableMethod.clearFlagAtEntry(match: Int, flag: Int) {
    addInstructionsWithLabelsChecked(
        0,
        """
            invoke-static/range { p$match .. p$match }, $SPOILER_FREE->hidesScoreInLists(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :spoiler_keep
            const/16 p$flag, 0x0
        """,
        ExternalLabel("spoiler_keep", getInstruction(0)),
    )
}

private fun Method.sameAs(other: Method) = name == other.name && returnType == other.returnType &&
    parameterTypes.map(CharSequence::toString) == other.parameterTypes.map(CharSequence::toString)

/**
 * The SpoilerFree check a row method uses, so each surface answers to its own Patch settings switch:
 * the match page (MatchActivity itself or one of its lambdas and observers, which R8 names freely but
 * which hold the activity in a field: 242's match header observer e28), the live-update (ongoing)
 * notification, and every other row (the lists).
 */
internal fun rowHelper(classDef: ClassDef) = when {
    classDef.type == MATCH_ACTIVITY ||
        classDef.fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == MATCH_ACTIVITY } -> "hidesScoreOnMatchPage"
    classDef.type == LIVE_UPDATE_WORKER -> "hidesScoreInNotifications"
    else -> "hidesScoreInLists"
}

/**
 * After a Match boolean getter at [call] (the started check, the "has an aggregate" getter): when the
 * flag is true and SpoilerFree.[helper] says the match's score is hidden, the flag becomes false.
 */
internal fun MutableMethod.hideFlagAt(call: Int, insns: List<Instruction>, helper: String) {
    val where = "$definingClass->$name"
    val invoke = insns[call]
    val matchRegister = when (invoke) {
        is FiveRegisterInstruction -> invoke.registerC
        is RegisterRangeInstruction -> invoke.startRegister
        else -> throw PatchException("$where: unexpected started check call ${invoke.opcode}")
    }
    val move = insns.getOrNull(call + 1)
    if (move?.opcode != Opcode.MOVE_RESULT) throw PatchException("$where: the started check has no result move")
    val flag = (move as OneRegisterInstruction).registerA
    if (flag == matchRegister) {
        // The result overwrites the Match register (R8 reuses it once the match is dead), so the answer
        // is asked before the call into a dead local, then clears the flag after it.
        val words = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
        val locals = implementation!!.registerCount - words
        val scratch = findFreeRegister(call)
        if (scratch == matchRegister || scratch !in 0 until locals || scratch > 255) {
            throw PatchException("$where: no dead local register for the started-check hook at $call (got v$scratch)")
        }
        addInstructionsWithLabelsChecked(
            call + 2,
            """
                if-eqz v$scratch, :spoiler_keep
                const/16 v$flag, 0x0
            """,
            ExternalLabel("spoiler_keep", getInstruction(call + 2)),
        )
        addInstructionsAtControlFlowLabelChecked(
            call,
            """
                invoke-static/range { v$matchRegister .. v$matchRegister }, $SPOILER_FREE->$helper(Ljava/lang/Object;)Z
                move-result v$scratch
            """,
        )
        return
    }
    addInstructionsWithLabelsChecked(
        call + 2,
        """
            if-eqz v$flag, :spoiler_keep
            invoke-static/range { v$matchRegister .. v$matchRegister }, $SPOILER_FREE->$helper(Ljava/lang/Object;)Z
            move-result v$flag
            xor-int/lit8 v$flag, v$flag, 0x1
        """,
        ExternalLabel("spoiler_keep", getInstruction(call + 2)),
    )
}

private val MATCH_CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
private val MATCH_GETS = setOf(Opcode.IGET, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN)

private fun Instruction.receiver(): Int = when (this) {
    is FiveRegisterInstruction -> registerC
    is RegisterRangeInstruction -> startRegister
    is TwoRegisterInstruction -> registerB
    else -> -1
}

/** The registers of an invoke's arguments, in order. */
private fun Instruction.argumentRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/**
 * The register that holds a Match at this instruction, or -1: the receiver of a call on Match, the
 * Match argument of a call that takes one (R8 turned Match's getters into plain field reads in 243, so
 * the usual witnesses are those and static helpers like yf8.f(Context, Match, Z)), or the object of a
 * field read on Match whose result does not overwrite it.
 */
private fun Instruction.matchWitness(): Int {
    methodRef()?.let { ref ->
        if (!opcode.key().startsWith("INVOKE_")) return -1
        val instance = !opcode.key().startsWith("INVOKE_STATIC")
        val registers = argumentRegisters()
        if (instance && ref.definingClass == MATCH) return registers.firstOrNull() ?: -1
        val at = ref.parameterTypes.indexOfFirst { it == MATCH }
        if (at >= 0) return registers.getOrNull(at + if (instance) 1 else 0) ?: -1
        return -1
    }
    if (opcode in MATCH_GETS && fieldRef()?.definingClass == MATCH) {
        val get = this as TwoRegisterInstruction
        return if (get.registerA == get.registerB) -1 else get.registerB
    }
    return -1
}

internal fun Instruction.writesRegister(register: Int): Boolean {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
    return registerA == register || (opcode.setsWideRegister() && registerA + 1 == register)
}

/**
 * The register holding the Match at [index]: the receiver of the nearest Match call before it, which
 * nothing in between overwrites (the code between is straight-line in every site this is used for).
 */
private fun List<Instruction>.matchRegisterBefore(index: Int, where: String): Int {
    val call = (index - 1 downTo 0).firstOrNull { this[it].matchWitness() >= 0 }
        ?: throw PatchException("$where: no Match call or field read before $index")
    val register = this[call].matchWitness()
    if ((call + 1 until index).any { this[it].writesRegister(register) }) {
        throw PatchException("$where: the Match register v$register is overwritten before $index")
    }
    return register
}

/**
 * After the `move-result-object` at [move] (a String, a status): `v = SpoilerFree.<helper>(v, match)`,
 * optionally cast back to [castTo]. Both registers must fit the 4-bit invoke (rule 11).
 */
internal fun MutableMethod.passThroughAt(move: Int, value: Int, match: Int, helper: String, castTo: String? = null) {
    val where = "$definingClass->$name"
    if (value > 15 || match > 15) throw PatchException("$where: v$value/v$match do not fit invoke-static at $move")
    requireNoBranchTargetAt(move + 1, "Spoiler-free pass-through")
    val cast = castTo?.let { "\ncheck-cast v$value, $it" } ?: ""
    addInstructionsChecked(
        move + 1,
        "invoke-static { v$value, v$match }, $SPOILER_FREE->$helper\nmove-result-object v$value$cast",
    )
}

/** The thin-space dash of the live-update header text ("2 - 1 • 67'"). */
internal const val THIN_DASH = " - "

internal fun Instruction.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun MethodReference.isStringFormat() = definingClass == "Ljava/lang/String;" && name == "format" &&
    parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Locale;", "Ljava/lang/String;", "[Ljava/lang/Object;")

/**
 * The live-update (ongoing) notification (LiveUpdateWorker's notification builder, the method that
 * formats [SCORE_FORMAT]): its texts are built before the progress bar's started check, so that check
 * alone does not hide them. Three results go through SpoilerFree while the match's score is hidden:
 * the header "2 - 1 • 67'" (the StringBuilder built around [THIN_DASH]: maskLeadingScore keeps the
 * minute) and every String.format of [SCORE_FORMAT] (the score and the penalties: maskScore).
 * Returns the sites as (move-result index, value register, match register, helper), last first.
 */
private fun List<Instruction>.notificationSites(where: String): List<Triple<Int, Pair<Int, Int>, String>> {
    val sites = mutableListOf<Triple<Int, Pair<Int, Int>, String>>()
    // The header: the first StringBuilder.toString after the thin-space dash.
    val dash = indexOfFirst { it.opcode == Opcode.CONST_STRING && it.stringRef() == THIN_DASH }
    if (dash < 0) throw PatchException("$where: no \"$THIN_DASH\" header text")
    val toString = (dash + 1 until size).firstOrNull {
        this[it].methodRef()?.let { r -> r.definingClass == "Ljava/lang/StringBuilder;" && r.name == "toString" } == true
    } ?: throw PatchException("$where: the header text is not built with a StringBuilder")
    sites += headerOrFormatSite(toString, where, "maskLeadingScoreInNotifications(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;")
    // The score formats: String.format(Locale, fmt, args) whose fmt register last got SCORE_FORMAT.
    val formats = indices.filter { i ->
        this[i].methodRef()?.isStringFormat() == true && (this[i] as? FiveRegisterInstruction)?.let { call ->
            val fmt = call.registerD
            val write = (i - 1 downTo 0).firstOrNull { this[it].writesRegister(fmt) }
            write != null && this[write].opcode == Opcode.CONST_STRING && this[write].stringRef() == SCORE_FORMAT
        } == true
    }
    if (formats.isEmpty()) throw PatchException("$where: no String.format of \"$SCORE_FORMAT\"")
    formats.forEach { sites += headerOrFormatSite(it, where, "maskScoreInNotifications(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;") }
    return sites.sortedByDescending { it.first }
}

private fun List<Instruction>.headerOrFormatSite(call: Int, where: String, helper: String): Triple<Int, Pair<Int, Int>, String> {
    val move = this.getOrNull(call + 1)
    if (move?.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$where: no result move after $call")
    return Triple(call + 1, (move as OneRegisterInstruction).registerA to matchRegisterBefore(call, where), helper)
}

private fun BytecodePatchContext.notificationTextHooks(): () -> Unit {
    val builders = classDefBy(LIVE_UPDATE_WORKER).methods.filter { m ->
        m.implementation?.instructions?.any { it.stringRef() == SCORE_FORMAT } == true
    }
    val builder = builders.singleOrNull()
        ?: throw PatchException("$LIVE_UPDATE_WORKER: ${builders.size} methods format \"$SCORE_FORMAT\", expected one (the notification)")
    // Validate now, before the first edit; the indexes are taken again when applying.
    builder.implementation!!.instructions.toList().notificationSites("$LIVE_UPDATE_WORKER->${builder.name}")
    return {
        val method = mutableClassDefBy(LIVE_UPDATE_WORKER).methods.single { it.sameAs(builder) }
        val where = "$LIVE_UPDATE_WORKER->${method.name}"
        for ((move, registers, helper) in method.instructions.toList().notificationSites(where)) {
            method.passThroughAt(move, registers.first, registers.second, helper)
        }
    }
}

/**
 * After the boolean field read at [index] (`iget-boolean vFlag, vMatch, Match->hasAggregate`; R8 inlined
 * Match's getters in 243): when the flag is true and SpoilerFree.[helper] says the match's score is
 * hidden, the flag becomes false. The read must not overwrite the Match register.
 */
private fun MutableMethod.hideFlagAfterGet(index: Int, helper: String) {
    val where = "$definingClass->$name"
    val get = instructions.toList()[index]
    if (get.opcode != Opcode.IGET_BOOLEAN) throw PatchException("$where: the instruction at $index is ${get.opcode}, not iget-boolean")
    get as TwoRegisterInstruction
    if (get.registerA == get.registerB) throw PatchException("$where: the boolean read at $index overwrites the Match register v${get.registerA}")
    addInstructionsWithLabelsChecked(
        index + 1,
        """
            if-eqz v${get.registerA}, :spoiler_keep
            invoke-static/range { v${get.registerB} .. v${get.registerB} }, $SPOILER_FREE->$helper(Ljava/lang/Object;)Z
            move-result v${get.registerA}
            xor-int/lit8 v${get.registerA}, v${get.registerA}, 0x1
        """,
        ExternalLabel("spoiler_keep", getInstruction(index + 1)),
    )
}

/**
 * Replaces the read `iget-object vValue, vMatch, Match->field` at [index] with
 * `SpoilerFree.<helper>(vMatch)` (+ move-result-object, check-cast): the extension reads the field
 * and answers null while the score is hidden. A call instead of a pass-through after the read because
 * R8 often writes `iget-object v3, v3, ...`, which overwrites the Match register.
 */
internal fun MutableMethod.replaceMatchReadWith(index: Int, helper: String) {
    val where = "$definingClass->$name"
    val get = instructions.toList()[index]
    if (get.opcode != Opcode.IGET_OBJECT) throw PatchException("$where: the instruction at $index is ${get.opcode}, not iget-object")
    get as TwoRegisterInstruction
    val type = get.fieldRef()!!.type
    addInstructionsAtControlFlowLabelChecked(
        index,
        """
            invoke-static/range { v${get.registerB} .. v${get.registerB} }, $SPOILER_FREE->$helper(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v${get.registerA}
            check-cast v${get.registerA}, $type
        """,
    )
    // The original read is now three instructions further down.
    removeInstruction(index + 3)
}

/**
 * The main match row (243: fb8, the class of [MatchRowAggregateFingerprint]'s binder). Its started
 * checks are hooked with the other rows; two more things there tell the result:
 * - the aggregate score of a two-legged tie ([AGGREGATE_FORMAT], shown when the binder's one Match
 *   boolean read, the has-aggregate flag, is true): the flag gets the same override, so a hidden match
 *   shows no aggregate;
 * - the bold winner name (the row's (holder)V method that reads Match's aggregate status, and the
 *   match status for "won on penalties"): both reads there answer null while the score is hidden, so
 *   neither team counts as the winner;
 * - the red cards of both teams (since 2026-12-24): the binder's counts are 0 while the score is hidden.
 */
private fun BytecodePatchContext.matchRowHooks(models: SpoilerModels): () -> Unit {
    val binder = MatchRowAggregateFingerprint.method
    val where = "${binder.definingClass}->${binder.name}"
    val booleanReads = binder.instructions.toList().let { insns -> insns.indices.filter { insns[it].isMatchBooleanRead() } }
    if (booleanReads.size != 1) throw PatchException("$where: ${booleanReads.size} Match boolean reads, expected one (has aggregate)")
    val hasAggregate = binder.instructions.toList()[booleanReads.single()].fieldRef()!!
    if (classDefBy(MATCH).fields.none { it.name == hasAggregate.name && it.type == "Z" }) {
        throw PatchException("$where: ${hasAggregate.name} is not a boolean field of $MATCH")
    }
    binder.instructions.toList()[booleanReads.single()].let { read ->
        read as TwoRegisterInstruction
        if (read.registerA == read.registerB) throw PatchException("$where: the has-aggregate read overwrites the Match register")
    }

    val aggregateStatus = models.name("Match.StatusAggregate")
    val status = models.name("Match.StatusOfMatch")
    fun Instruction.winnerHelper(): String? {
        val field = fieldRef()?.takeIf { opcode == Opcode.IGET_OBJECT && it.definingClass == MATCH } ?: return null
        return when (field.name) {
            aggregateStatus -> "aggregateStatusInLists"
            status -> "matchStatusInLists"
            else -> null
        }
    }
    val rowClass = classDefBy(binder.definingClass)
    val bolders = rowClass.methods.filter { m ->
        m.returnType == "V" && m.implementation?.instructions?.any {
            it.fieldRef()?.let { f -> it.opcode == Opcode.IGET_OBJECT && f.definingClass == MATCH && f.name == aggregateStatus } == true
        } == true
    }
    val bolder = bolders.singleOrNull()
        ?: throw PatchException("${rowClass.type}: ${bolders.size} methods read the aggregate status, expected one (the winner names)")
    fun List<Instruction>.winnerSites(label: String) = indices.filter { this[it].winnerHelper() != null }.map { read ->
        val get = this[read] as TwoRegisterInstruction
        if (get.registerA > 255 || get.registerB > 255) throw PatchException("$label: registers of the read at $read do not fit")
        read to this[read].winnerHelper()!!
    }.also { sites ->
        if (sites.none { it.second == "aggregateStatusInLists" }) throw PatchException("$label: no aggregate status read")
    }
    bolder.implementation!!.instructions.toList().winnerSites("${rowClass.type}->${bolder.name}")

    return {
        val row = mutableClassDefBy(rowClass.type)
        // The aggregate text, and every count the binder reads: the red cards have no check of their own (owner,
        // 2026-12-24: hidden with the result). Later sites first.
        val aggregate = row.methods.single { it.sameAs(binder) }
        val insns = aggregate.instructions.toList()
        for (site in insns.indices.reversed()) {
            if (insns[site].isMatchBooleanRead()) aggregate.hideFlagAfterGet(site, "hidesScoreInLists")
            if (insns[site].isMatchInt()) aggregate.hideCountAt(site)
        }
        // The bold winner names, later sites first.
        val names = row.methods.single { it.sameAs(bolder) }
        val label = "${row.type}->${names.name}"
        for ((read, helper) in names.instructions.toList().winnerSites(label).asReversed()) {
            names.replaceMatchReadWith(read, helper)
        }
    }
}

/**
 * The match share text ([MatchShareTextFingerprint]): it returns "Home 2 - 1 Away" only when Match
 * says the match started, so the started check gets the match page override and a hidden match
 * shares its kickoff date and time instead.
 */
private fun BytecodePatchContext.shareTextHook(models: SpoilerModels): () -> Unit {
    val share = MatchShareTextFingerprint.method
    val started = startedCheck(models)
    fun MethodReference.isStarted() = definingClass == MATCH && name == started.name && returnType == "Z" && parameterTypes.isEmpty()
    fun List<Instruction>.startedCalls() = indices.filter { this[it].methodRef()?.isStarted() == true }
    // Validate now, before the first edit; the indexes are taken again when applying.
    if (share.instructions.toList().startedCalls().isEmpty()) {
        throw PatchException("${share.definingClass}->${share.name}: the share text no longer asks whether the match started")
    }
    return {
        val insns = share.instructions.toList()
        for (call in insns.startedCalls().asReversed()) share.hideFlagAt(call, insns, "hidesScoreOnMatchPage")
    }
}

/**
 * The match event share text ([EventShareTextFingerprint]): "Home 1 - 0 Away. 23' Player scores for
 * Home! #FotMob". The method overwrites its Match register at its fourth instruction and keeps every
 * local busy to the end, so it is gated at entry: while the match's score is hidden on the match page it
 * returns "", its own result for a missing match or event (the share then carries only the match link).
 * A masked score alone would still tell who scored.
 */
private fun BytecodePatchContext.eventShareTextHook(): () -> Unit {
    val share = EventShareTextFingerprint.method
    val where = "${share.definingClass}->${share.name}"
    // A static method whose parameters take one register each: the Match is at its place in the list.
    val locals = share.implementation!!.registerCount - share.parameterTypes.size
    val match = locals + share.parameterTypes.indexOfFirst { it.toString() == MATCH }
    val scratch = share.findFreeRegister(0, match)
    if (scratch !in 0 until locals || scratch > 255) throw PatchException("$where: no free local at entry (got v$scratch)")
    return {
        share.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static/range { v$match .. v$match }, $SPOILER_FREE->hidesScoreOnMatchPage(Ljava/lang/Object;)Z
                move-result v$scratch
                if-eqz v$scratch, :spoiler_stock
                const-string v$scratch, ""
                return-object v$scratch
            """,
            ExternalLabel("spoiler_stock", share.getInstruction(0)),
        )
    }
}

/**
 * The match page header before the Match loads ([MatchActivityExtrasFingerprint]): onCreate writes the
 * opening intent's score extras into the header when its "PARAM_HASSCORE" flag is true, so a marked live
 * match opened from a list row, the widget or a notification showed its score until the match data came.
 * The flag goes through SpoilerFree.headerHasScore(flag, extras), which answers false while the match
 * (the same Bundle's "PARAM_MATCHID", or its "PARAM_LEAGUEID" / "PARAM_PARENT_LEAGUE_ID" competition) is
 * marked and the match page switch is on; onCreate then takes its stock "no score" branch. The extras
 * carry no status, so a finished marked match is masked here too; the header observer (item 5) shows
 * the final score as soon as the Match is there. Both registers must fit the 4-bit invoke, and the
 * match id must be read from the same, not overwritten, Bundle register.
 */
private fun BytecodePatchContext.matchHeaderExtrasHook(): () -> Unit {
    val method = MatchActivityExtrasFingerprint.method
    val where = "${method.definingClass}->${method.name}"
    val (_, readIndex, moveIndex) = MatchActivityExtrasFingerprint.instructionMatches.map { it.index }
    val insns = method.instructions.toList()
    val read = insns[readIndex] as? FiveRegisterInstruction
        ?: throw PatchException("$where: the \"$HAS_SCORE_EXTRA\" read is ${insns[readIndex].opcode}, not invoke-virtual")
    val extras = read.registerC
    val flag = (insns[moveIndex] as OneRegisterInstruction).registerA
    if (flag == extras) throw PatchException("$where: the \"$HAS_SCORE_EXTRA\" result overwrites the extras register")
    if (flag > 15 || extras > 15) throw PatchException("$where: v$flag/v$extras do not fit invoke-static")
    // The match id read: getString("PARAM_MATCHID") on the same register, which nothing rewrites before the flag read.
    val idString = insns.indices.singleOrNull { insns[it].stringRef() == MATCH_ID_EXTRA && it < readIndex }
        ?: throw PatchException("$where: no single \"$MATCH_ID_EXTRA\" read before \"$HAS_SCORE_EXTRA\"")
    val idCall = insns.getOrNull(idString + 1) as? FiveRegisterInstruction
    if (idCall == null || idCall.methodRef()?.name != "getString" || idCall.registerC != extras) {
        throw PatchException("$where: \"$MATCH_ID_EXTRA\" is not read with getString from v$extras")
    }
    if ((idString + 2 until readIndex).any { insns[it].writesRegister(extras) }) {
        throw PatchException("$where: v$extras is rewritten between the \"$MATCH_ID_EXTRA\" and \"$HAS_SCORE_EXTRA\" reads")
    }
    return {
        method.requireNoBranchTargetAt(moveIndex + 1, "Spoiler-free header flag")
        method.addInstructionsChecked(
            moveIndex + 1,
            """
                invoke-static { v$flag, v$extras }, $SPOILER_FREE->headerHasScore(ZLandroid/os/Bundle;)Z
                move-result v$flag
            """,
        )
    }
}

/**
 * The team-vs-team row's bold winner name ([WinnerNamesRowFingerprint], 245: a75.A). The row bolds a
 * name when Match's aggregate status says that team won the tie, when the status is "after penalties"
 * and the penalty scores differ (the score comparisons sit only behind that status test), or when the
 * result word is "won" or "lost". Like the main row, the aggregate status and status reads become
 * SpoilerFree.<aggregateStatus|matchStatus>InLists(match) (null while hidden), and the one Match String
 * read (the result word) goes through resultTextInLists (null while hidden), so neither name is bold.
 */
private fun BytecodePatchContext.winnerNamesRowHook(models: SpoilerModels): () -> Unit {
    val row = WinnerNamesRowFingerprint.method
    val where = "${row.definingClass}->${row.name}"
    val aggregateStatus = models.name("Match.StatusAggregate")
    val status = models.name("Match.StatusOfMatch")
    fun List<Instruction>.sites(): List<Pair<Int, String>> = indices.mapNotNull { i ->
        val field = this[i].fieldRef()?.takeIf { this[i].opcode == Opcode.IGET_OBJECT && it.definingClass == MATCH } ?: return@mapNotNull null
        when {
            field.name == aggregateStatus -> i to "aggregateStatusInLists"
            field.name == status -> i to "matchStatusInLists"
            field.type == "Ljava/lang/String;" -> i to "resultTextInLists"
            else -> null
        }
    }
    // Validate now, before the first edit; the indexes are taken again when applying.
    row.instructions.toList().let { insns ->
        val sites = insns.sites()
        for (helper in listOf("aggregateStatusInLists", "matchStatusInLists", "resultTextInLists")) {
            val count = sites.count { it.second == helper }
            if (count != 1) throw PatchException("$where: $count reads for $helper, expected one")
        }
        for ((read, helper) in sites) {
            val get = insns[read] as TwoRegisterInstruction
            if (get.registerA > 255 || get.registerB > 255) throw PatchException("$where: registers of the read at $read do not fit")
            if (helper == "resultTextInLists" && get.registerA == get.registerB) {
                throw PatchException("$where: the result word read overwrites the Match register")
            }
        }
    }
    return {
        val insns = row.instructions.toList()
        for ((read, helper) in insns.sites().asReversed()) {
            if (helper == "resultTextInLists") {
                val get = insns[read] as TwoRegisterInstruction
                row.passThroughAt(read, get.registerA, get.registerB, "$helper(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;")
            } else {
                row.replaceMatchReadWith(read, helper)
            }
        }
    }
}

/**
 * The league table's live overlay (243: i1e.w, [TableRowBinderFingerprint]): the row reads the live Match
 * of its team from one field of its own class, null when no match is live, and when it is there draws
 * the live score and the win/draw/loss colour, checking for null first. The read gets
 * `SpoilerFree.tableOverlayMatch(match)` (the lists switch), which answers null while the match's score
 * is hidden, so the row takes the stock "no live match" path. The read overwrites the row's own register
 * (`iget-object v0, v0, ...` in 243), so the call takes and returns that same register and nothing
 * else is touched; the instruction after the read must be the null check of it.
 */
private fun tableOverlayHook(): () -> Unit {
    val row = TableRowBinderFingerprint.method
    val where = "${row.definingClass}->${row.name}"
    val insns = row.instructions.toList()
    val reads = insns.indices.filter { index ->
        insns[index].opcode == Opcode.IGET_OBJECT &&
            insns[index].fieldRef()?.let { it.definingClass == row.definingClass && it.type == MATCH } == true
    }
    val read = reads.singleOrNull() ?: throw PatchException("$where: ${reads.size} reads of the row's Match field, expected one")
    val register = (insns[read] as TwoRegisterInstruction).registerA
    val check = insns.getOrNull(read + 1)
    if (check?.opcode != Opcode.IF_EQZ || (check as OneRegisterInstruction).registerA != register) {
        throw PatchException("$where: the Match read is not followed by its null check")
    }
    if (register > 255) throw PatchException("$where: v$register does not fit invoke-static/range")
    return {
        row.addInstructionsAtControlFlowLabelChecked(
            read + 1,
            """
                invoke-static/range { v$register .. v$register }, $SPOILER_FREE->tableOverlayMatch(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$register
                check-cast v$register, $MATCH
            """,
        )
    }
}

// Spoiler-free mode (2026-11-08, owner request), phase 1. The user marks a match on its match page or
// a competition on its page ("Spoiler-free: on/off" in the overflow menu); the marks are two Patch
// settings lists that depend on the switch, so turning the switch off restores stock everywhere and
// the lists can be edited in Patch settings. Stored on the phone only (SpoilerFree in
// extensions/fotmob). Read at use time (menu creation, each push), so no restart is needed.
// What gets hidden is the user's choice: besides the master switch there is one switch per surface
// (notifications, match lists, match page header, widget), each depending on the master. Every hook
// calls its own SpoilerFree check, so turning one surface off restores stock there only.
//
// 1. Notifications: PushMessagingService.onMessageReceived returns at entry, behind the switch, when
//    the message bundle's "m" (match id) is marked or its "lid"/"plid" (league, parent league) is a
//    marked competition. The bundle is RemoteMessage's only Bundle field (the data map FotMob copies
//    for its pipeline is built from it). Non-match pushes carry no "m"/"lid" and pass.
// 2. Match page: the MenuProvider inflating menu/activity_match_facts_v2 (its activity field must be
//    MatchActivity) adds the item; the match id is MatchActivity's "PARAM_MATCHID" extra.
// 3. Competition page: the MenuProvider inflating menu/league_info adds the item; the builder is shared
//    with the team and squad member pages, so the extension only acts for LeagueActivity, whose league
//    id is the "leagueId" extra.
// The item is added before the inflate with order 1000 (after the inflated items) and handles its own
// click (MenuItem's click listener runs before the provider's onMenuItemSelected).
// 4. Home-screen widgets (since 242): the widget row state builder, static (Context, Match, String),
//    called by the LiveScoreAppWidget.Companion row builder, its width measurement and the league
//    widget rows. At each of its Match "has started" checks a marked match answers false, so the row
//    shows the kickoff time and no score. A live marked match keeps an empty live-text view, and an
//    aborted match still shows its status label. The Match model and sorting are stock.
// 5. Match rows: every method that formats the live score ("%d %s- %d") and asks Match whether it
//    started (the live row, the fixture row, the match page header, two view-holder methods and the
//    live-update worker, six in 241 and 242) gets the same override at each started check, so a
//    marked match shows its kickoff time (or, in the main row, the minute) there too. The match page
//    header (MatchActivity and its observers, which hold the activity) answers to the match page
//    switch, the worker to the notifications switch, the rest to the lists switch. The fixture row of
//    competition and team pages (2026-12-24) also gets it at its finished and in-progress checks, no
//    goal or red card count and no won/drawn/lost colour. Same date: the tie row (246: gs8.a) gets no
//    "write the score" flag and no winner input, the match page header no aggregate.
//
// Live only (2026-11-22, owner rule of 2026-11-22): every SpoilerFree check also reads the match's
// status (Match.StatusOfMatch, by its enum constant name) and hides only while the match is not over
// (SpoilerRules.FINISHED: Finished, AfterExtraTime, AfterPenalties, AwardedWin,
// Aborted, Cancelled; an unknown or unreadable status counts as live). The hooks run on every bind and
// update, so the score comes back at the next bind once the match is over, with no un-marking. The
// "Keep final scores hidden" switch (off by default) keeps finished marked matches hidden too.
// Same date, more surfaces and fixes:
// 6. The live-update notification's texts are built before its started check, so they get their
//    own pass-throughs: the header "2 - 1 • 67'" and every "%d %s- %d" result (score, penalties).
// 7. The main match row: its aggregate score (after Match's hasAggregate getter) and its bold winner
//    names (the aggregate status and match status getters answer null while hidden).
// 8. The match share text: its started check answers to the match page switch.
// 9. Pushes: blocksPush reads the bundle's "status" (a MatchStatus name), so the full-time push of a
//    marked match goes through unless final scores stay hidden; a missing status still blocks.
// Batch C-I (2026-12-01, 243):
// 9. League table live overlay: the table row binder (i1e.w) reads the live Match of its team from a
//    field of its own class; that read goes through SpoilerFree.tableOverlayMatch (lists switch), which
//    answers null for a hidden match, so the row takes the stock "no live match" path (no score chip, no
//    result colour).
// 10. Match page tabs: the tab list builder (dg8.invokeSuspend, see matchtabs/MatchTabsPatches.kt) leaves
//    the Ltc (commentary), Lineup, Stats, Table and Playoff tabs out only once the match has started (not
//    NotStarted, Postponed, KickOffDelayed, Cancelled; SpoilerRules.hidesTabs; an unreadable status keeps the
//    tabs) and while its score is hidden on the match page (match page switch); Facts, H2H and Odds stay.
//    The list is rebuilt only when the match data changes, so the tabs come back once the match is over
//    (unless "Keep final scores hidden" is on) after the next update or when the page is reopened.
// Batch C-II (2026-12-01, 243), see SpoilerFreeFactsHooks.kt:
// 11. Facts tab (aa8.invokeSuspend, found by its log line; the cards by the toString labels of p88
//    "MatchCards(", r98 "OddsAdapterItems(" and s98 "OneTimeDownloadCards("): for a started match whose
//    score is hidden (match page switch; SpoilerRules.hidesTabs) the builder's one "not played yet" check
//    (246: Match.j; up to 245 the started check) answers true, which drops the events and penalties cards (the goal lines with the running score),
//    the top stats, the top rated players and the player of the match; the highlight clips, stories,
//    review article, odds item and FotMob rank card (246) are null and the related news and the betting
//    insight list are empty.
//    Facts itself is never hidden as a tab. One rule for the whole hook (SpoilerFree.hidesFacts, used by the
//    started flip and every card helper): started and hidden on the match page; an unreadable status keeps
//    the tab as is (fail-open, like the tabs), so it is never half masked. The match info, stadium, referee,
//    team form and the pre-match insight cards stay. The pvp (p88.k) and preview articles (p88.l) are added
//    only on the pre-match path, so they newly appear for a hidden live match; ga8.a0(Match) (an
//    unidentified card added on both paths) was not checked for in-play text.
// 12. Team widget (z9e.m builds the ty9 "OngoingMatchUiModel"): its home and away score strings go
//    through maskScoreInTeamWidget (widget switch), "?" while hidden. The model's match comes from the
//    TeamInfo or the one fetched by id; competition marks need its league, so a match without one is
//    matched by its id only. z9e.s (large layout) shows the previous FINISHED match of the TeamInfo list
//    as "h - i" (StringBuilder.append(I)) and a W/D/L result: a different match than the live one, so it
//    leaked only with "Keep final scores hidden" on: item 22. z9e also keeps a serialised model_json of
//    the widget model: a ty9 cached before the match was marked may show the real score until the next
//    update if it is rendered without passing z9e.m (unverified).
// 13. League bracket node (PlayOffBracketsMatchView, bind d): both score boxes go through
//    maskBracketScore (match lists switch); the tie's legs, not the rebuilt aggregate Match, are asked.
//    The Compose bracket is item 16. The tie's winner (bold, the other struck through) is
//    item 20.
// 2026-12-14 (245), see eventShareTextHook, winnerNamesRowHook and composeBracketHook:
// 14. Event share text (abd.d, the Facts tab event menu's Share): gated at entry, "" (its own result for a
//    missing match) while the score is hidden on the match page; the event rows are already gone then.
// 15. Team-vs-team row bold winner (a75.A, found by "won"/"lost"): the aggregate status, status and result
//    word reads answer null while hidden (lists switch); its score comparisons sit behind the status test.
// 16. Compose bracket score (bk1.i, returns ScoreDisplayData): gated at entry, the "no tie" data
//    (null, null, false) while any leg is hidden (lists switch).
// The status text (yf8.f(Context, Match, Z)String, eight callers) is not hooked on purpose: for a live
// match it returns only the minute ("67'"), which the design keeps (the main row and the notification
// header show it), and for other statuses a word (HT, FT, Postponed); no score is in it.
// 2026-12-24 (246, owner 2026-12-24), see SpoilerFreeResultHooks.kt:
// 19. Form lines ("Last 5" on the team page, the Facts form card): the score text and its win/draw/loss
//    colour (lists switch).
// 20. Who won a knockout tie: PlayOffMatchups' winner and aggregate fields are read through hiding getters
//    in every place that draws them, so neither bracket nor the tie sheet names the winner while a leg is
//    hidden (lists switch).
// 21. Search: a match suggestion is built without its scores (lists switch).
// 22. Large team widget: the previous match is left out while it is hidden (widget switch).
//    Red cards count as results: the match rows read them through countInLists too.
// Not covered: the next round's box, which names the team that went through; the win/draw/loss totals of
// the head-to-head list; the match list of a player page; the shot map; a widget model saved before the
// match was marked. A competition mark reaches search only through the suggestion's own league id.
// 2026-12-15 (245, owner 2026-12-14: a marked live match's competition table is a spoiler), see
// SpoilerFreeTableHooks.kt:
// 17. League tables: every read of LeagueTable's sub-table list and its two extra Table fields outside the
//    model's own equals/hashCode/toString/constructors and the code that builds a LeagueTable goes through
//    SpoilerFree.leagueTables|leagueTable1|leagueTable2 (lists switch): an empty list / null while one of
//    the table's running matches (each Table's list of live Matches) is marked, kicked off and not over,
//    or, with "Keep final scores hidden" on, while its competition is marked or a marked match of it
//    (league kept with the mark in a side record, filled when marking and whenever a hook sees the Match)
//    has kicked off. That covers the league page, the team page card, rank and season stats, other
//    matches' Table tab, the position graphs and the team lookup behind them; each shows its own stock
//    "no table" state.
// 2026-12-18 (245, owner-approved defect fix), see matchHeaderExtrasHook:
// 18. Match page header from the intent: MatchActivity.onCreate wrote the opening intent's score extras
//    (list row, widget, notification) into the header before any Match existed. Its "PARAM_HASSCORE" flag
//    goes through SpoilerFree.headerHasScore (match page switch), false while the intent's match id or
//    competition is marked, so the header starts without a score. The intent has no status, so a finished
//    marked match starts masked too until the header observer gets the Match.
@Suppress("unused")
val spoilerFreeModePatch = fotMobControls.featurePatch(
    SPOILER_FREE_MODE,
    default = true,
    dependencies = setOf(matchTabsHookPatch),
) {
    // The FotMob extension comes with the Patch settings host (its Settings row lives there).
    classDefBy(SPOILER_FREE)

    // Find every site before the first edit.
    val push = PushMessageReceivedFingerprint.method
    val bundleFields = classDefBy(REMOTE_MESSAGE).fields.filter {
        it.type == BUNDLE && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val bundle = bundleFields.singleOrNull()
        ?: throw PatchException("$REMOTE_MESSAGE has ${bundleFields.size} Bundle fields, expected one (the message)")

    val matchMenu = menuBuilder("activity_match_facts_v2")
    val matchHost = matchMenu.hostField()
    if (matchHost.type != MATCH_ACTIVITY) {
        throw PatchException("${matchMenu.definingClass}: the match menu builder's field is ${matchHost.type}, not MatchActivity")
    }
    val leagueMenu = menuBuilder("league_info")
    val leagueHost = leagueMenu.hostField()
    val models = resolveSpoilerModels()
    val widgetHooks = widgetScoreHook(models)
    val rowHooks = scoreRowHooks(models)
    val notificationHooks = notificationTextHooks()
    val matchRow = matchRowHooks(models)
    val shareHook = shareTextHook(models)
    val tableHook = tableOverlayHook()
    val factsHook = factsHooks(models)
    val teamWidgetHook = teamWidgetHooks()
    val bracketHook = bracketHooks()
    val eventShareHook = eventShareTextHook()
    val winnerRowHook = winnerNamesRowHook(models)
    val composeBracketHook = composeBracketHook()
    val tableReadHooks = leagueTableHooks(models)
    val headerExtrasHook = matchHeaderExtrasHook()
    val formLineHook = formLineHooks(models)
    val tieResultHook = tieResultHooks(models)
    val searchHook = searchHook()
    val previousMatchHook = previousMatchInWidgetHook()

    // 1. Notifications.
    push.addHevalGate(SPOILER_FREE_MODE.id) { v ->
        """
            move-object/from16 $v, p1
            iget-object $v, $v, $REMOTE_MESSAGE->${bundle.name}:$BUNDLE
            invoke-static { $v }, $SPOILER_FREE->blocksPush($BUNDLE)Z
            move-result $v
            if-eqz $v, :heval_stock
            return-void
        """
    }

    // 2. and 3. The two menu items.
    matchMenu.addMenuItemHook(matchHost, "addMatchItem")
    leagueMenu.addMenuItemHook(leagueHost, "addCompetitionItem")

    // 4. The live score widget.
    widgetHooks()

    // 5. The match rows.
    rowHooks()

    // 6. The live-update notification's texts (the same method as its started check above; each
    // hook takes the indexes again).
    notificationHooks()

    // 7. The main row's aggregate score and bold winner names.
    matchRow()

    // 8. The share text.
    shareHook()

    // 9. The league table's live overlay.
    tableHook()

    // 11. The Facts tab, 12. the team widget, 13. the league bracket (batch C-II).
    factsHook()
    teamWidgetHook()
    bracketHook()

    // 14. The event share text, 15. the team-vs-team row's bold winner, 16. the Compose bracket (2026-12-14).
    eventShareHook()
    winnerRowHook()
    composeBracketHook()

    // 17. League tables: every read of the tables a LeagueTable holds (2026-12-15).
    tableReadHooks()

    // 18. The match page header's score from the opening intent, before the Match loads (2026-12-18).
    headerExtrasHook()

    // 19. The form lines, 20. who won a knockout tie, 21. search, 22. the large team widget (2026-12-24).
    formLineHook()
    tieResultHook()
    searchHook()
    previousMatchHook()

    fotMobControls.register(SPOILER_FREE_MATCHES)
    fotMobControls.register(SPOILER_FREE_COMPETITIONS)
    fotMobControls.register(SPOILER_FREE_NOTIFICATIONS)
    fotMobControls.register(SPOILER_FREE_LISTS)
    fotMobControls.register(SPOILER_FREE_MATCH_PAGE)
    fotMobControls.register(SPOILER_FREE_WIDGET)
    fotMobControls.register(SPOILER_FREE_KEEP_FINAL)
}
