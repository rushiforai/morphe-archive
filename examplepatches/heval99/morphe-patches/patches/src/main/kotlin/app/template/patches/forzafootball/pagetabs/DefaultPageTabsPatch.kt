package app.template.patches.forzafootball.pagetabs

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_FORZA_FOOTBALL
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Default team and tournament tabs"
private const val KEEP = "Overview"

private val TEAM_CHOICES = mapOf("App default" to KEEP, "Table" to "Table", "Matches" to "Matches", "Squad" to "Squad")
private val TOURNAMENT_CHOICES = mapOf("App default" to KEEP, "Table" to "Table", "Matches" to "Matches", "Player stats" to "PlayerStats")

private val teamTabOption = stringOption(
    key = "teamTab",
    default = "Matches",
    values = TEAM_CHOICES,
    title = "Team tab",
    description = "The tab team pages open on.",
    required = true,
) { it in TEAM_CHOICES.values }

private val tournamentTabOption = stringOption(
    key = "tournamentTab",
    default = "Table",
    values = TOURNAMENT_CHOICES,
    title = "Tournament tab",
    description = "The tab tournament pages open on. A hidden tab opens the first one instead.",
    required = true,
) { it in TOURNAMENT_CHOICES.values }

private fun MutableMethod.code() = implementation!!.instructions
private fun MutableMethod.registerAt(index: Int) = (code()[index] as OneRegisterInstruction).registerA

private fun MutableMethod.onlyString(text: String): Int = code().indices.singleOrNull {
    ((code()[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == text
} ?: throw PatchException("$PATCH: \"$text\" is not used once in $definingClass->$name")

private fun BytecodePatchContext.isTabEnum(type: String, names: Set<String>) = type.startsWith("L") &&
    classDefByOrNull(type)?.fields?.filter { it.type == type }?.map { it.name }?.toSet() == names

// 2026-12-24, 7.0.1. Team pages: the route's tab is null when the link names none, as every link inside the app does;
// null means the first tab, and here it becomes the chosen one. The team page always has its four tabs.
// Tournament pages: the app's own links always name a tab, so Overview becomes the chosen one where the route is made,
// and also where a route without a tab falls back to it. A page without the chosen tab opens on its first tab (stock:
// a tab that is not in the list counts as 0), so this also goes with "Hide match and tournament tabs". Links from
// outside that name a tab, Overview included, keep it.
@Suppress("unused")
val defaultPageTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Opens team and tournament pages on the tab you choose.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FORZA_FOOTBALL)
    teamTabOption()
    tournamentTabOption()

    execute {
        val team = teamTabOption.value
        val tournament = tournamentTabOption.value
        if (team !in TEAM_CHOICES.values || tournament !in TOURNAMENT_CHOICES.values) {
            throw PatchException("$PATCH: unknown tab \"$team\" or \"$tournament\"")
        }
        if (team == KEEP && tournament == KEEP) {
            throw PatchException("$PATCH: no tab is chosen; choose at least one or leave the patch off")
        }
        val routes = PageRoutesFingerprint.method

        // Find everything before the first edit.
        // Team: tab = parse(route argument), right before the page's key; every path with a tab or without meets there.
        val teamKey = routes.onlyString(TEAM_PAGE)
        val parse = routes.code()[teamKey - 2].methodRef()
        val teamTab = parse?.returnType.orEmpty()
        val teamRegister = (routes.code()[teamKey - 1] as? OneRegisterInstruction)?.registerA ?: 256
        if (routes.code()[teamKey - 1].opcode != Opcode.MOVE_RESULT_OBJECT || !isTabEnum(teamTab, TEAM_TABS) || teamRegister > 255 ||
            parse!!.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")
        ) {
            throw PatchException("$PATCH: team pages do not read their tab right before their key")
        }

        // Tournament: the only Overview loaded in the routes is the fallback.
        val fallback = routes.code().indices.singleOrNull { at ->
            routes.code()[at].enumConstant()?.let { it.name == KEEP && isTabEnum(it.definingClass, TOURNAMENT_TABS) } == true
        } ?: throw PatchException("$PATCH: tournament pages do not fall back to Overview once")
        val type = routes.code()[fallback].enumConstant()!!.definingClass
        if (fallback > routes.onlyString(TOURNAMENT_PAGE)) throw PatchException("$PATCH: the tournament tab is read after the page's key")

        // new StringBuilder("tournament/"): before it, tab and builder are apart and the builder's register is unused.
        val open = OpenTournamentFingerprint.method
        val path = open.onlyString("tournament/")
        val builder = open.registerAt(path - 1)
        val cast = (path downTo 0).firstOrNull { at ->
            open.code()[at].opcode == Opcode.CHECK_CAST && ((open.code()[at] as ReferenceInstruction).reference as TypeReference).type == type
        } ?: throw PatchException("$PATCH: the link to a tournament page has no tab")
        val tab = open.registerAt(cast)
        val appended = (open.onlyString("?tab=")..open.code().size - 1).first { at ->
            open.code()[at].methodRef()?.let { it.name == "append" && it.parameterTypes.single().toString() == "Ljava/lang/Object;" } == true
        }
        if (open.code()[path - 1].opcode != Opcode.NEW_INSTANCE || tab == builder || tab > 15 || builder > 15 ||
            (open.code()[appended] as FiveRegisterInstruction).registerD != tab ||
            (cast + 1 until path).any { at -> open.code()[at].let { it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA == tab } }
        ) {
            throw PatchException("$PATCH: the route to a tournament page is made differently")
        }
        open.requireNoBranchTargetAt(path - 1, PATCH)

        if (tournament != KEEP) {
            routes.replaceInstruction(fallback, "sget-object v${routes.registerAt(fallback)}, $type->$tournament:$type")
            open.addInstructionsWithLabelsChecked(
                path - 1,
                """
                    sget-object v$builder, $type->$KEEP:$type
                    if-ne v$tab, v$builder, :named
                    sget-object v$tab, $type->$tournament:$type
                """,
                ExternalLabel("named", open.getInstruction(path - 1)),
            )
        }
        if (team != KEEP) {
            // The jumps to the key move onto the new code, so its own label needs an instruction of its own (nop).
            routes.addInstructionsAtControlFlowLabelChecked(
                teamKey,
                """
                    if-nez v$teamRegister, :has_tab
                    sget-object v$teamRegister, $teamTab->$team:$teamTab
                    :has_tab
                    nop
                """,
            )
        }
    }
}
