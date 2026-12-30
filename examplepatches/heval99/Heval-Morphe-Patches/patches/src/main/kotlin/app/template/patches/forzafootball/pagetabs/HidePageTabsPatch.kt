package app.template.patches.forzafootball.pagetabs

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_FORZA_FOOTBALL
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Hide match and tournament tabs"

private class HideableTab(val names: List<String>, key: String, title: String, page: String, default: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title ($page)",
        description = "Removes the $title tab from $page pages.",
        required = true,
    )
}

// Match info always stays: it is the tab the page falls back to. Odds belongs to Hide betting content.
private val HIDEABLE_MATCH_TABS = listOf(
    HideableTab(listOf("Stats"), "hideMatchStats", "Stats", "match"),
    HideableTab(listOf("Tables", "Knockout"), "hideMatchTable", "Table", "match"),
    HideableTab(listOf("Videos"), "hideMatchVideos", "Videos", "match", default = true),
    HideableTab(listOf("Lineup"), "hideMatchLineup", "Line-up", "match"),
)

// Overview always stays: it is the first tab.
private val HIDEABLE_TOURNAMENT_TABS = listOf(
    HideableTab(listOf("Table"), "hideTournamentTable", "Table", "tournament"),
    HideableTab(listOf("Playoff"), "hideTournamentPlayoff", "Playoff", "tournament"),
    HideableTab(listOf("Matches"), "hideTournamentMatches", "Matches", "tournament"),
    HideableTab(listOf("PlayerStats"), "hideTournamentPlayerStats", "Player stats", "tournament"),
    HideableTab(listOf("Videos"), "hideTournamentVideos", "Videos", "tournament", default = true),
)

/**
 * The list add per match tab. Each tab is `new Entry(tab, hasContent)` followed at once by
 * `list.add(entry)`; the tab is the last enum constant loaded into the constructor's register.
 */
private fun matchTabAdds(method: MutableMethod): Map<String, Int> {
    val type = enumWithConstants(method, MATCH_TABS) ?: throw PatchException("$PATCH: no match tab enum")
    val insns = method.implementation!!.instructions
    val adds = LinkedHashMap<String, Int>()
    insns.forEachIndexed { index, insn ->
        val ref = insn.methodRef() ?: return@forEachIndexed
        if (ref.name != "<init>" || ref.parameterTypes.map(CharSequence::toString) != listOf(type, "Z")) return@forEachIndexed
        val create = insn as? FiveRegisterInstruction ?: throw PatchException("$PATCH: tab entry at $index uses a register range")
        val tab = (index - 1 downTo 0).firstNotNullOfOrNull { at ->
            insns[at].enumConstant()?.takeIf {
                it.definingClass == type && (insns[at] as OneRegisterInstruction).registerA == create.registerD
            }?.name
        } ?: throw PatchException("$PATCH: the tab of the entry at $index is unclear")
        val add = insns[index + 1]
        if (add.opcode != Opcode.INVOKE_VIRTUAL || add.methodRef()?.name != "add" ||
            (add as FiveRegisterInstruction).registerD != create.registerC ||
            insns[index + 2].opcode == Opcode.MOVE_RESULT || add.location.labels.isNotEmpty()
        ) {
            throw PatchException("$PATCH: the $tab entry is not simply added to the tab list")
        }
        if (adds.put(tab, index + 1) != null) throw PatchException("$PATCH: the $tab tab is added twice")
    }
    if (adds.keys != MATCH_TABS) throw PatchException("$PATCH: the match page adds ${adds.keys}, expected $MATCH_TABS")
    return adds
}

// 2026-12-23, 7.0.1: the match page adds one entry per tab to a list. Leaving out an add leaves out the
// tab and touches no register; a page asked to open a tab that is not in the list opens on Match info
// (stock). The tournament page takes every tab of the enum and drops Odds and Playoff when there are none.
// Its result is copied without the hidden tabs right before it is returned; the page looks its start tab up
// with indexOf and opens the first one on -1 (stock). A link to a hidden tab scrolls to -1, which the pager
// limits to the first page.
@Suppress("unused")
val hidePageTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose on match and tournament pages. Odds are in Hide betting content.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FORZA_FOOTBALL)
    (HIDEABLE_MATCH_TABS + HIDEABLE_TOURNAMENT_TABS).forEach { it.option() }

    execute {
        val match = HIDEABLE_MATCH_TABS.filter { it.option.value == true }.flatMap { it.names }
        val tournament = HIDEABLE_TOURNAMENT_TABS.filter { it.option.value == true }.flatMap { it.names }
        if (match.isEmpty() && tournament.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }

        // Find every target before the first edit.
        val matchPage = MatchTabsFingerprint.method
        val adds = matchTabAdds(matchPage)

        val tabs = TournamentTabsFingerprint.method
        val type = enumWithConstants(tabs, TOURNAMENT_FILTERED_TABS)!!
        val fields = classDefBy(type).fields.map { it.name }.toSet()
        (tournament - fields).let { if (it.isNotEmpty()) throw PatchException("$PATCH: tournament pages have no $it tab") }
        val insns = tabs.implementation!!.instructions
        val entries = insns.indexOfFirst { it.isEntriesOf(type) }
        val list = insns[entries + 1].takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }
            ?: throw PatchException("$PATCH: the tournament tabs are not kept")
        val end = (entries + 2 until insns.size).first { insns[it].opcode == Opcode.RETURN_OBJECT }
        val register = (insns[end] as OneRegisterInstruction).registerA
        // Between the two, only this list is built: the same register is returned, and both optional
        // tabs are compared before it.
        val compared = (entries until end).mapNotNull { insns[it].enumConstant() }.filter { it.definingClass == type }.map { it.name }
        if (register != (list as OneRegisterInstruction).registerA || compared.toSet() != TOURNAMENT_FILTERED_TABS) {
            throw PatchException("$PATCH: the tournament tab list is built differently (v$register, $compared)")
        }

        match.map { adds.getValue(it) }.sortedDescending().forEach { matchPage.removeInstruction(it) }

        if (tournament.isNotEmpty()) {
            // At a return every register but the returned one is free.
            val (copy, tab) = (0..2).filter { it != register }
            if (tabs.implementation!!.registerCount < 3) throw PatchException("$PATCH: too few registers")
            val removals = tournament.joinToString("\n") {
                """
                    sget-object v$tab, $type->$it:$type
                    invoke-virtual { v$copy, v$tab }, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z
                """.trimIndent()
            }
            tabs.addInstructionsAtControlFlowLabelChecked(
                end,
                """
                    check-cast v$register, Ljava/util/Collection;
                    new-instance v$copy, Ljava/util/ArrayList;
                    invoke-direct { v$copy, v$register }, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                    $removals
                    move-object v$register, v$copy
                """,
            )
        }
    }
}
