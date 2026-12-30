package app.template.patches.fotmob.pagetabs

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.fotmob.controls.FOTMOB_EXTENSION
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.matchtabs.VIEW_PAGER2
import app.template.patches.fotmob.matchtabs.setCurrentItemSmooth
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val PAGE_TABS = "Lapp/template/extension/fotmob/PageTabs;"
internal const val TEAM_ACTIVITY = "Lcom/fotmob/android/feature/team/ui/TeamActivity;"
internal const val LEAGUE_ACTIVITY = "Lcom/fotmob/android/feature/league/ui/LeagueActivity;"
internal const val PLAYER_ACTIVITY = "Lcom/fotmob/android/feature/squadmember/ui/SquadMemberActivity;"

/** One page whose tabs can be hidden and picked as the start; the keys are PageTabs' (key to shown name). */
internal class TabbedPage(val id: String, val title: String, val pages: String, val hideable: List<Pair<String, String>>, val startOnly: List<Pair<String, String>> = emptyList())

/**
 * The first tab of each page (Table, Overview, Profile) has no hide switch. Table is still a start tab:
 * a cup opens on Knockout by itself.
 */
internal val TABBED_PAGES = listOf(
    TabbedPage(
        "league", "League", "league pages",
        listOf(
            "KNOCKOUT" to "Knockout", "FIXTURES" to "Fixtures", "NEWS" to "News", "PLAYER_STATS" to "Player stats",
            "TEAM_STATS" to "Team stats", "TRANSFERS" to "Transfers", "SEASONS" to "Seasons", "TOTW4" to "Team of the week",
        ),
        listOf("TABLE" to "Table"),
    ),
    TabbedPage(
        "team", "Team", "team pages",
        listOf("News", "Matches", "Table", "Stats", "Squad", "Trophies", "Transfers").map { it to it },
    ),
    TabbedPage(
        "player", "Player", "player pages",
        listOf("Matches" to "Matches", "Stats" to "Stats", "History" to "Career"),
    ),
)

internal val HIDE_PAGE_TAB_FEATURES: List<HevalFeature> = TABBED_PAGES.flatMap { page ->
    page.hideable.map { (key, label) ->
        HevalFeature(
            id = "fotmob.hide_${page.id}_tab_${key.lowercase()}",
            name = "Hide $label on ${page.pages}",
            description = "Hides the $label tab on ${page.pages}.",
            checklist = "Hide ${page.pages.removeSuffix("s")} tabs",
            label = label,
            category = FotMobControlsCategory.PAGES,
            default = false,
        )
    }
}

internal val DEFAULT_PAGE_TAB_FEATURES: List<HevalFeature> = TABBED_PAGES.flatMap { page ->
    (page.startOnly + page.hideable).map { (key, label) ->
        HevalFeature(
            id = "fotmob.${page.id}_tab_${key.lowercase()}",
            name = label,
            description = "${page.title} pages open on the $label tab when they have it.",
            category = FotMobControlsCategory.PAGES,
            default = false,
            icon = "tabs",
            choice = "Default ${page.id} tab",
        )
    }
}

private val TAB_CONSTRUCTOR = listOf("I", "Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;", "Ljava/lang/Class;")

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private val FieldReference.smali get() = "$definingClass->$name:$type"
private fun MethodReference.takes(vararg types: String) = parameterTypes.map(CharSequence::toString) == types.toList()

private fun MutableMethod.fail(what: String): Nothing = throw PatchException("$definingClass->$name: $what")

/** The index of the only `const-string key`. */
private fun MutableMethod.keyIndex(key: String): Int {
    val found = instructions.indices.filter { instructions[it].stringRef() == key }
    return found.singleOrNull() ?: fail("\"$key\" is loaded ${found.size} times, expected once")
}

/** The tab descriptor's constructor call that takes the key loaded at [key], and the list its descriptor joins. */
private class TabAdd(val descriptor: String, val list: Int, val at: Int)

private fun MutableMethod.tabAdd(key: String): TabAdd {
    val from = keyIndex(key)
    val ctor = (from + 1..minOf(from + 4, instructions.lastIndex)).firstOrNull { index ->
        instructions[index].opcode == Opcode.INVOKE_DIRECT && instructions[index].methodRef()?.let { it.name == "<init>" && it.takes(*TAB_CONSTRUCTOR.toTypedArray()) } == true
    } ?: fail("no tab descriptor is built with \"$key\"")
    val descriptor = (instructions[ctor] as FiveRegisterInstruction).registerC
    val add = (ctor + 1..minOf(ctor + 8, instructions.lastIndex)).firstOrNull { index ->
        val call = instructions[index].methodRef()
        instructions[index].opcode == Opcode.INVOKE_VIRTUAL && call?.definingClass == "Ljava/util/ArrayList;" && call.name == "add" &&
            (instructions[index] as FiveRegisterInstruction).let { if (it.registerCount == 2) it.registerD else it.registerE } == descriptor
    } ?: fail("the \"$key\" tab is not added to an ArrayList")
    return TabAdd(instructions[ctor].methodRef()!!.definingClass, (instructions[add] as FiveRegisterInstruction).registerC, add)
}

private fun MutableMethod.fourBit(vararg registers: Int) {
    if (registers.any { it > 15 }) fail("registers ${registers.toList()} do not fit a 35c call")
}

/** Writes [smali] into the empty PageTabs stub [name]. */
private fun BytecodePatchContext.fillStub(name: String, smali: String) {
    val stub = mutableClassDefBy(PAGE_TABS).methods.singleOrNull { it.name == name }
        ?: throw PatchException("$PAGE_TABS->$name is gone")
    if (stub.instructions.size > 2) throw PatchException("$PAGE_TABS->$name is not an empty stub")
    stub.addInstructionsChecked(0, smali)
}

/** Unnamed: teaches PageTabs to read a tab descriptor's key. */
private val pageTabsKeyPatch = bytecodePatch(description = "Registers the FotMob page tab reader.") {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch)

    extendWith(FOTMOB_EXTENSION)

    execute {
        val descriptor = PlayerTabsBuilderFingerprint.method.tabAdd("Profile").descriptor
        for (builder in listOf(LeagueTabsBuilderFingerprint.method.tabAdd("SEASONS"), TeamTabsBuilderFingerprint.method.tabAdd("Squad"))) {
            if (builder.descriptor != descriptor) throw PatchException("the pages use different tab descriptors: $descriptor, ${builder.descriptor}")
        }
        val keys = classDefBy(descriptor).fields.filter { it.type == "Ljava/lang/String;" }
        val key = keys.singleOrNull() ?: throw PatchException("the tab descriptor $descriptor has ${keys.size} String fields, expected its key only")
        fillStub(
            "keyOf",
            """
                check-cast p0, $descriptor
                iget-object p0, p0, ${key.smali}
                return-object p0
            """.trimIndent(),
        )
    }
}

/** The league builder's `iget-boolean` that starts its lookup of the tab to open: every tab is in the list there. */
private fun MutableMethod.leagueLookup(): Int {
    val last = tabAdd("TOTW4").at
    return (last + 1..instructions.lastIndex).firstOrNull { instructions[it].opcode == Opcode.IGET_BOOLEAN }
        ?: fail("no lookup of the tab to open after the last tab")
}

/** Where the league page's observer reads the index of the tab to open: the read, its register and the activity's. */
private class StartIndex(val at: Int, val index: Int, val activity: Int)

private fun MutableMethod.leagueStartIndex(): StartIndex {
    val reads = instructions.indices.filter { i ->
        instructions[i].opcode == Opcode.IGET && instructions.getOrNull(i + 1)?.opcode == Opcode.IF_LT &&
            instructions.getOrNull(i + 2)?.let { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()!!.let { f -> f.definingClass == LEAGUE_ACTIVITY && f.type == VIEW_PAGER2 } } == true
    }
    val at = reads.singleOrNull() ?: fail("the tab to open is read ${reads.size} times, expected once")
    val index = (instructions[at] as TwoRegisterInstruction).registerA
    if ((instructions[at + 1] as TwoRegisterInstruction).registerA != index) fail("the tab to open is not checked right after its read")
    return StartIndex(at, index, (instructions[at + 2] as TwoRegisterInstruction).registerB)
}

// Each page's finished list passes through PageTabs before the page uses it: the league builder's before it
// looks up the tab to open (so that index fits the shorter list), the team builder's before it is emitted, the
// player builder's before its return. The pages find tabs by key and cope with a missing one, since leagues,
// teams and players lack tabs in the stock app too.
@Suppress("unused")
val hidePageTabsPatch = bytecodePatch(
    name = "Hide league, team and player tabs",
    description = "Adds switches to hide tabs on league, team and player pages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch, pageTabsKeyPatch)

    execute {
        val league = LeagueTabsBuilderFingerprint.method
        val leagueList = league.tabAdd("TOTW4").list
        val leagueAt = league.leagueLookup()

        val team = TeamTabsBuilderFingerprint.method
        val transfers = team.tabAdd("Transfers")
        val teamAt = (transfers.at + 1..minOf(transfers.at + 6, team.instructions.lastIndex)).firstOrNull { index ->
            val insn = team.instructions[index]
            insn.opcode == Opcode.INVOKE_INTERFACE && insn.methodRef()?.name == "emit" && (insn as FiveRegisterInstruction).registerD == transfers.list
        } ?: team.fail("the tab list is not emitted after its last tab")

        val player = PlayerTabsBuilderFingerprint.method
        val playerList = player.tabAdd("Profile").list
        val returns = player.instructions.indices.filter { player.instructions[it].opcode == Opcode.RETURN_OBJECT }
        val playerAt = returns.singleOrNull() ?: player.fail("${returns.size} returns, expected one")
        if ((player.instructions[playerAt] as OneRegisterInstruction).registerA != playerList) player.fail("it does not return the tab list")

        league.fourBit(leagueList)
        team.fourBit(transfers.list)
        player.fourBit(playerList)
        team.requireNoBranchTargetAt(teamAt, "team tab filter")

        league.addInstructionsAtControlFlowLabelChecked(leagueAt, "invoke-static { v$leagueList }, $PAGE_TABS->hideLeague(Ljava/util/List;)V")
        team.addInstructionsChecked(teamAt, "invoke-static { v${transfers.list} }, $PAGE_TABS->hideTeam(Ljava/util/List;)V")
        player.addInstructionsAtControlFlowLabelChecked(playerAt, "invoke-static { v$playerList }, $PAGE_TABS->hidePlayer(Ljava/util/List;)V")

        HIDE_PAGE_TAB_FEATURES.forEach { fotMobControls.register(it) }
    }
}

/** An observer's `adapter.setTabs(list)`: the call, its list, the activity and the adapter read into [adapter]. */
private class TabsHandover(val at: Int, val list: Int, val activity: Int, val adapter: Int, val field: FieldReference)

private fun MutableMethod.tabsHandover(activityType: String): TabsHandover {
    val calls = instructions.indices.filter { index ->
        val adapter = instructions.getOrNull(index - 2)?.fieldRef()
        instructions[index].opcode == Opcode.INVOKE_VIRTUAL && adapter?.definingClass == activityType &&
            instructions[index].methodRef()?.let { it.returnType == "V" && it.definingClass == adapter.type && it.takes("Ljava/util/List;") } == true
    }
    val at = calls.singleOrNull() ?: fail("${calls.size} tab lists are handed to the pager adapter, expected one")
    val call = instructions[at] as FiveRegisterInstruction
    val read = instructions[at - 2] as TwoRegisterInstruction
    if (instructions[at - 1].opcode != Opcode.IF_EQZ || read.registerA != call.registerC) fail("the adapter is not read right before its tab list")
    if (read.registerB == call.registerC) fail("the adapter overwrites the activity's register")
    return TabsHandover(at, call.registerD, read.registerB, call.registerC, instructions[at - 2].fieldRef()!!)
}

// League pages (2026-12-23, 245): the builder compares every tab's key with the tab the page was opened for,
// null when it was opened without one, and the page moves there itself; PageTabs.leagueStart fills in the
// chosen tab for null. Its observer gets that tab's index again when a rotation rebuilds the page, so the index
// passes through PageTabs.leagueIndex, which keeps the user's tab then. Team and player pages always start on their first tab, so their observers ask PageTabs
// to move the pager right after the adapter got its tabs.
@Suppress("unused")
val defaultPageTabsPatch = bytecodePatch(
    name = "Default league, team and player tabs",
    description = "Adds settings to open league, team and player pages on the tab you choose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch, pageTabsKeyPatch)

    execute {
        val league = LeagueTabsBuilderFingerprint.method
        val viewModel = league.instructions[league.leagueLookup()].fieldRef()!!.definingClass
        val asked = (league.leagueLookup()..league.instructions.lastIndex).filter { index ->
            league.instructions[index].opcode == Opcode.IGET_OBJECT &&
                league.instructions[index].fieldRef()?.let { it.definingClass == viewModel && it.type == "Ljava/lang/String;" } == true &&
                league.instructions.getOrNull(index + 1)?.methodRef()?.name == "equals"
        }
        val askedAt = asked.singleOrNull() ?: league.fail("the asked-for tab is compared ${asked.size} times, expected once")
        val askedRegister = (league.instructions[askedAt] as TwoRegisterInstruction).registerA
        league.fourBit(askedRegister)
        league.requireNoBranchTargetAt(askedAt + 1, "default league tab")

        val leagueObserver = LeagueTabsObserverFingerprint.method
        val startIndex = leagueObserver.leagueStartIndex()
        leagueObserver.fourBit(startIndex.index, startIndex.activity)
        leagueObserver.requireNoBranchTargetAt(startIndex.at + 1, "default league tab after a rotation")

        class Page(val observer: MutableMethod, val activity: String, val open: String)

        val pages = listOf(
            Page(TeamTabsObserverFingerprint.method, TEAM_ACTIVITY, "openTeam"),
            Page(PlayerTabsObserverFingerprint.method, PLAYER_ACTIVITY, "openPlayer"),
        ).map { page ->
            val handover = page.observer.tabsHandover(page.activity)
            val pagers = classDefBy(page.activity).fields.filter { it.type == VIEW_PAGER2 }
            val pager = pagers.singleOrNull() ?: throw PatchException("${page.activity} has ${pagers.size} pager fields, expected one")
            // The pager borrows the adapter's register, which gets the adapter back afterwards.
            val borrowed = handover.adapter
            page.observer.requireNoBranchTargetAt(handover.at + 1, page.open)
            Triple(page, handover.at + 1, """
                iget-object v$borrowed, v${handover.activity}, ${pager.smali}
                invoke-static { v${handover.activity}, v$borrowed, v${handover.list} }, $PAGE_TABS->${page.open}(Landroid/app/Activity;Landroid/view/View;Ljava/util/List;)V
                iget-object v$borrowed, v${handover.activity}, ${handover.field.smali}
            """.trimIndent())
        }

        val setter = classDefBy(VIEW_PAGER2).methods.singleOrNull {
            it.name == "setCurrentItem" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
        } ?: throw PatchException("ViewPager2.setCurrentItem(I) is gone")
        val show = setCurrentItemSmooth(setter)
        fillStub(
            "showPage",
            """
                check-cast p0, $VIEW_PAGER2
                invoke-virtual { p0, p1, p2 }, ${show.definingClass}->${show.name}(IZ)V
            """.trimIndent(),
        )

        league.addInstructionsChecked(
            askedAt + 1,
            """
                invoke-static { v$askedRegister }, $PAGE_TABS->leagueStart(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$askedRegister
            """.trimIndent(),
        )
        leagueObserver.addInstructionsChecked(
            startIndex.at + 1,
            """
                invoke-static { v${startIndex.activity}, v${startIndex.index} }, $PAGE_TABS->leagueIndex(Landroid/app/Activity;I)I
                move-result v${startIndex.index}
            """.trimIndent(),
        )
        pages.forEach { (page, at, smali) -> page.observer.addInstructionsChecked(at, smali) }

        DEFAULT_PAGE_TAB_FEATURES.forEach { fotMobControls.register(it) }
    }
}
