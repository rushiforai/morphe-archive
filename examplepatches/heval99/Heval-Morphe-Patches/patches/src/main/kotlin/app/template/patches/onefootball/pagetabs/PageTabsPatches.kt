package app.template.patches.onefootball.pagetabs

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ONEFOOTBALL
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HIDE = "Hide team and competition tabs"
private const val DEFAULT = "Default team and competition tabs"

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The constant of enum [type] this instruction loads, if it is one. */
private fun Instruction.constantOf(type: String): String? = if (opcode != Opcode.SGET_OBJECT) null else
    ((this as ReferenceInstruction).reference as? FieldReference)?.takeIf { it.definingClass == type && it.type == type }?.name

/** A tab the hide patch can leave out: the page type constant and its option. */
private class HideablePage(val type: String, key: String, title: String, page: String, default: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title ($page)",
        description = "Removes the $title tab from $page pages.",
        required = true,
    )
}

// Home always stays: it is the first tab, which every missing tab falls back to.
private val TEAM_PAGES = listOf(
    HideablePage("MATCHES", "hideTeamMatches", "Matches", "team"),
    HideablePage("SEASON", "hideTeamSeason", "Season", "team"),
    HideablePage("STATS", "hideTeamStats", "Stats", "team"),
    HideablePage("OFFICIAL", "hideTeamOfficial", "Official", "team", default = true),
    HideablePage("SQUAD", "hideTeamSquad", "Squad", "team"),
    HideablePage("TRANSFERS", "hideTeamTransfers", "Transfers", "team"),
)

/** The Shop tab is added by its own method, not by the constructor. */
private val teamShop = HideablePage("STORE", "hideTeamShop", "Shop", "team", default = true)

// Overview and Matchday always stay (Matchday also handles the back button).
private val COMPETITION_PAGES = listOf(
    HideablePage("TABLE", "hideCompetitionTable", "Table", "competition"),
    HideablePage("OFFICIAL", "hideCompetitionOfficial", "Official", "competition", default = true),
    HideablePage("KNOCKOUT", "hideCompetitionKnockout", "Knockout", "competition"),
    HideablePage("TRANSFER_NEWS", "hideCompetitionTransfers", "Transfers", "competition"),
    HideablePage("NEWS", "hideCompetitionNews", "News", "competition"),
    HideablePage("STATS", "hideCompetitionStats", "Stats", "competition"),
    HideablePage("TEAMS", "hideCompetitionTeams", "Teams", "competition"),
)

/**
 * The addPage calls of a tab adapter constructor by page type. Each call belongs to the page type
 * loaded since the previous one; the competition page's older Official tab comes from
 * createOfficialTab() instead, which loads its type itself.
 */
private fun addPageCalls(method: MutableMethod, type: String): Map<String, List<Int>> {
    val calls = LinkedHashMap<String, MutableList<Int>>()
    val loaded = LinkedHashSet<String>()
    method.implementation!!.instructions.forEachIndexed { index, insn ->
        insn.constantOf(type)?.let { loaded += it }
        val ref = insn.methodRef() ?: return@forEachIndexed
        if (ref.name == "createOfficialTab") loaded += "OFFICIAL"
        if (ref.definingClass != TAB_PAGER || ref.name != "addPage") return@forEachIndexed
        val page = loaded.singleOrNull()
            ?: throw PatchException("$HIDE: the page added at $index of ${method.definingClass} is unclear ($loaded)")
        if (insn.location.labels.isNotEmpty()) throw PatchException("$HIDE: the $page addPage call is a branch target")
        calls.getOrPut(page) { mutableListOf() } += index
        loaded.clear()
    }
    return calls
}

// 2026-12-23, 15.155.0: both page adapters build their tabs in the constructor, one void addPage call
// per tab. Leaving a call out leaves out the tab and touches no register. Every reader looks a tab up
// with getPagePositionFromType: the start tab falls back to the first one on -1, the Official and Shop
// tab icons and the Matches tooltip skip a missing tab, and the pager clamps -1 to the first tab.
@Suppress("unused")
val hidePageTabsPatch = bytecodePatch(
    name = HIDE,
    description = "Hides the tabs you choose on team and competition pages.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ONEFOOTBALL)
    TEAM_PAGES.forEach { it.option() }
    teamShop.option()
    COMPETITION_PAGES.forEach { it.option() }

    execute {
        val team = TEAM_PAGES.filter { it.option.value == true }.map { it.type }
        val competition = COMPETITION_PAGES.filter { it.option.value == true }.map { it.type }
        val shop = teamShop.option.value == true
        if (team.isEmpty() && competition.isEmpty() && !shop) {
            throw PatchException("$HIDE: no tab is chosen; turn on at least one option or leave the patch off")
        }

        // Find every call before the first edit.
        val edits = listOf(
            Triple(TeamPagesFingerprint.method, TEAM_PAGE_TYPE, team),
            Triple(CompetitionPagesFingerprint.method, COMPETITION_PAGE_TYPE, competition),
        ).map { (method, type, hidden) ->
            val calls = addPageCalls(method, type)
            method to hidden.flatMap { calls[it] ?: throw PatchException("$HIDE: ${method.definingClass} adds no $it tab") }
        }
        val addShop = if (shop) TeamStorePageFingerprint.method else null

        edits.forEach { (method, calls) -> calls.sortedDescending().forEach { method.removeInstruction(it) } }
        addShop?.returnEarly()
    }
}

private const val KEEP = "STOCK"

private val TEAM_TABS = mapOf(
    "App default" to KEEP,
    "Matches" to "MATCHES",
    "Season" to "SEASON",
    "Stats" to "STATS",
    "Squad" to "SQUAD",
    "Transfers" to "TRANSFERS",
)

private val COMPETITION_TABS = mapOf(
    "App default" to KEEP,
    "Matchday" to "MATCHDAY",
    "Table" to "TABLE",
    "Knockout" to "KNOCKOUT",
    "Stats" to "STATS",
    "Teams" to "TEAMS",
    "News" to "NEWS",
)

private val teamTabOption = stringOption(
    key = "teamTab",
    default = "MATCHES",
    values = TEAM_TABS,
    title = "Team tab",
    description = "The tab team pages open on. A hidden tab opens the first one instead.",
    required = true,
) { it in TEAM_TABS.values }

private val competitionTabOption = stringOption(
    key = "competitionTab",
    default = "TABLE",
    values = COMPETITION_TABS,
    title = "Competition tab",
    description = "The tab competition pages open on. A hidden tab opens the first one instead.",
    required = true,
) { it in COMPETITION_TABS.values }

private fun BytecodePatchContext.requireConstant(type: String, name: String) {
    if (classDefBy(type).fields.none { it.name == name && it.type == type && AccessFlags.STATIC.isSet(it.accessFlags) }) {
        throw PatchException("$DEFAULT: $type has no $name")
    }
}

private fun MutableMethod.loadAt(index: Int, type: String, name: String) {
    val register = (implementation!!.instructions[index] as OneRegisterInstruction).registerA
    replaceInstruction(index, "sget-object v$register, $type->$name:$type")
}

// 2026-12-23, 15.155.0: a team or competition page opens on the tab its intent or saved state names,
// else on a default. Only the defaults change: the activity's own, and the one links use (a team link's
// "home" view, a competition link without a view). Links to a tab and restored pages keep theirs, and a
// page without the chosen tab opens on its first tab.
@Suppress("unused")
val defaultPageTabsPatch = bytecodePatch(
    name = DEFAULT,
    description = "Opens team and competition pages on the tab you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ONEFOOTBALL)
    teamTabOption()
    competitionTabOption()

    execute {
        val team = teamTabOption.value
        val competition = competitionTabOption.value
        if (team !in TEAM_TABS.values || competition !in COMPETITION_TABS.values) {
            throw PatchException("$DEFAULT: unknown tab \"$team\" or \"$competition\"")
        }
        if (team == KEEP && competition == KEEP) {
            throw PatchException("$DEFAULT: no tab is chosen; choose at least one or leave the patch off")
        }

        if (team != null && team != KEEP) {
            requireConstant(TEAM_PAGE_TYPE, team)
            val start = TeamStartPageFingerprint.method
            val default = start.implementation!!.instructions.withIndex().singleOrNull { (_, insn) ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as ReferenceInstruction).reference as? FieldReference)?.name == "DEFAULT_PAGE_TYPE"
            }?.index ?: throw PatchException("$DEFAULT: getStartPageType does not read DEFAULT_PAGE_TYPE once")

            val links = TeamLinksFingerprint.method
            val home = links.implementation!!.instructions.withIndex().singleOrNull { (_, insn) ->
                insn.constantOf(TEAM_PAGE_TYPE) == "HOME"
            }?.index ?: throw PatchException("$DEFAULT: team links do not load HOME once")

            start.loadAt(default, TEAM_PAGE_TYPE, team)
            links.loadAt(home, TEAM_PAGE_TYPE, team)
        }

        if (competition != null && competition != KEEP) {
            requireConstant(COMPETITION_PAGE_TYPE, competition)
            val start = CompetitionDefaultPageFingerprint.method
            val defaults = start.implementation!!.instructions.withIndex()
                .filter { (_, insn) -> insn.constantOf(COMPETITION_PAGE_TYPE) != null }.map { it.index }
            if (defaults.size != 2) {
                throw PatchException("$DEFAULT: getDefaultPageType loads ${defaults.size} page types, expected 2")
            }

            // new-instance matcher; invoke-direct {matcher, tab}, <init>(Enum)
            val links = CompetitionLinksFingerprint.method
            val insns = links.implementation!!.instructions
            val init = CompetitionLinksFingerprint.instructionMatches.single().index
            val call = insns[init] as? FiveRegisterInstruction
            val create = insns.getOrNull(init - 1)
            if (call == null || create?.opcode != Opcode.NEW_INSTANCE ||
                (create as OneRegisterInstruction).registerA != call.registerC || call.registerC == call.registerD
            ) {
                throw PatchException("$DEFAULT: the competition link matcher is created differently")
            }

            defaults.forEach { start.loadAt(it, COMPETITION_PAGE_TYPE, competition) }
            // Both stock defaults jump or fall through to the new-instance, so the load goes on its label.
            links.addInstructionsAtControlFlowLabelChecked(
                init - 1,
                "sget-object v${call.registerD}, $COMPETITION_PAGE_TYPE->$competition:$COMPETITION_PAGE_TYPE",
            )
        }
    }
}
