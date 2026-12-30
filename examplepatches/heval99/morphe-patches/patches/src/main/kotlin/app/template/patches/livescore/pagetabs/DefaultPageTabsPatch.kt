package app.template.patches.livescore.pagetabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_LIVESCORE
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PATCH = "Default team and competition tabs"
private const val TEAM_FRAGMENT = "Lcom/livescore/architecture/team/TeamMainFragment;"
private const val COMPETITION_FRAGMENT = "Lcom/livescore/features/stages/competitions/CompetitionMainFragment;"
private const val TEAM_TAB = "Lcom/livescore/navigation/teams/TeamScreenNavigator\$TabIds;"
private const val COMPETITION_TAB = "Lcom/livescore/navigation/stages/CompetitionsScreenNavigator\$TabIds;"
private const val KEEP = "Stock"

// The tab a team page was asked to open, null when the caller named none.
internal object TeamTabToOpenFingerprint : Fingerprint(
    definingClass = TEAM_FRAGMENT,
    name = "tabIdToOpen_delegate\$lambda\$0",
    returnType = "Ljava/lang/String;",
    parameters = listOf(TEAM_FRAGMENT),
)

// The tab a competition page opens: the caller's or null.
internal object CompetitionTabToOpenFingerprint : Fingerprint(
    definingClass = COMPETITION_FRAGMENT,
    name = "getTabIdToOpen",
    returnType = COMPETITION_TAB,
    parameters = listOf("Z"),
)

// Opens a competition for most callers; picks Matches for a cup and Table for a league when they name no tab.
internal object OpenStageFingerprint : Fingerprint(
    definingClass = "Lcom/livescore/navigation/stages/CommonStagesScreenNavigator;",
    name = "promiseOpenStage",
    custom = { method, _ -> method.parameterTypes.any { it.toString() == COMPETITION_TAB } },
)

// The shortcut row above the scores; opens a competition on Overview.
internal object ScoresShortcutFingerprint : Fingerprint(
    definingClass = "Lcom/livescore/architecture/scores/ScoresFragment;",
    name = "handleClick",
    returnType = "V",
    parameters = listOf("Lcom/livescore/architecture/features/shortcuts/ScoresCarouselItem;"),
)

private val TEAM_TABS = mapOf(
    "App default" to KEEP,
    "Matches" to "Matches",
    "Table" to "Table",
    "News" to "AggregatedNews",
    "Squad" to "Squad",
    "Player stats" to "PlayerStats",
    "Team stats" to "TeamStats",
)

private val COMPETITION_TABS = mapOf(
    "App default" to KEEP,
    "Overview" to "Overview",
    "Table" to "Table",
    "Matches" to "Matches",
    "News" to "AggregatedNews",
    "Player stats" to "PlayerStats",
    "Team stats" to "TeamStats",
    "Brackets" to "Brackets",
)

private val teamTabOption = stringOption(
    key = "teamTab",
    default = "Matches",
    values = TEAM_TABS,
    title = "Team tab",
    description = "The tab team pages open on.",
    required = true,
) { it in TEAM_TABS.values }

private val competitionTabOption = stringOption(
    key = "competitionTab",
    default = "Table",
    values = COMPETITION_TABS,
    title = "Competition tab",
    description = "The tab competition pages open on.",
    required = true,
) { it in COMPETITION_TABS.values }

private fun BytecodePatchContext.requireTab(type: String, name: String) {
    if (classDefBy(type).fields.none { it.name == name && it.type == type && AccessFlags.STATIC.isSet(it.accessFlags) }) {
        throw PatchException("$PATCH: $type has no $name")
    }
}

/** Where this method loads a competition tab constant: exactly [names], in this order. */
private fun MutableMethod.tabLoads(vararg names: String): List<Int> {
    val loads = implementation!!.instructions.withIndex().filter { (_, insn) ->
        insn.opcode == Opcode.SGET_OBJECT &&
            ((insn as ReferenceInstruction).reference as? FieldReference)?.type == COMPETITION_TAB
    }
    val found = loads.map { (_, insn) -> ((insn as ReferenceInstruction).reference as FieldReference).name }
    if (found != names.toList()) throw PatchException("$PATCH: $definingClass->$name loads the tabs $found, expected ${names.toList()}")
    return loads.map { it.index }
}

/** The last instruction, a `return-object` no branch lands on, and its register (it fits const/sget and if-nez). */
private fun MutableMethod.plainReturn(): Pair<Int, Int> {
    val insns = implementation!!.instructions
    val index = insns.size - 1
    val last = insns[index]
    if (last.opcode != Opcode.RETURN_OBJECT || insns[index - 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("$PATCH: $definingClass->$name does not end by returning a call result")
    }
    requireNoBranchTargetAt(index, PATCH)
    return index to (last as OneRegisterInstruction).registerA
}

// 2026-12-23, 10.6: both pages ask one method for the tab to open and look it up in their tab list; a tab
// the page does not have falls back to the app's own choice. A tab the caller names (a "see all" button or
// a link) stays. Most callers name none, but the navigator then fills in Matches (cups) or Table (leagues)
// before the page is asked, and the shortcut row above the scores always says Overview, so those three become
// the chosen tab too.
@Suppress("unused")
val defaultPageTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Opens team and competition pages on the tab you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LIVESCORE)
    teamTabOption()
    competitionTabOption()

    execute {
        val team = teamTabOption.value
        val competition = competitionTabOption.value
        if (team !in TEAM_TABS.values || competition !in COMPETITION_TABS.values) {
            throw PatchException("$PATCH: unknown tab \"$team\" or \"$competition\"")
        }
        if (team == KEEP && competition == KEEP) {
            throw PatchException("$PATCH: no tab is chosen; choose at least one or leave the patch off")
        }

        if (team != null && team != KEEP) {
            requireTab(TEAM_TAB, team)
            val method = TeamTabToOpenFingerprint.method
            val (index, register) = method.plainReturn()
            // The page compares names, so the constant is turned into its tab name.
            method.addInstructionsWithLabelsChecked(
                index,
                """
                    if-nez v$register, :named
                    sget-object v$register, $TEAM_TAB->$team:$TEAM_TAB
                    invoke-virtual { v$register }, $TEAM_TAB->getTabName()Ljava/lang/String;
                    move-result-object v$register
                """,
                ExternalLabel("named", method.getInstruction(index)),
            )
        }

        if (competition != null && competition != KEEP) {
            requireTab(COMPETITION_TAB, competition)
            val method = CompetitionTabToOpenFingerprint.method
            val navigator = OpenStageFingerprint.method
            val filledIn = navigator.tabLoads("Matches", "Table")
            val shortcut = ScoresShortcutFingerprint.method
            val shortcutTab = shortcut.tabLoads("Overview")
            val (index, register) = method.plainReturn()
            method.addInstructionsWithLabelsChecked(
                index,
                """
                    if-nez v$register, :named
                    sget-object v$register, $COMPETITION_TAB->$competition:$COMPETITION_TAB
                """,
                ExternalLabel("named", method.getInstruction(index)),
            )
            for ((opener, loads) in listOf(navigator to filledIn, shortcut to shortcutTab)) {
                for (at in loads) {
                    val target = (opener.getInstruction(at) as OneRegisterInstruction).registerA
                    opener.replaceInstruction(at, "sget-object v$target, $COMPETITION_TAB->$competition:$COMPETITION_TAB")
                }
            }
        }
    }
}
