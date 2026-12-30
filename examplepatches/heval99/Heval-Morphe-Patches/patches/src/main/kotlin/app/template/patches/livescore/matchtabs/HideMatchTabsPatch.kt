package app.template.patches.livescore.matchtabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_LIVESCORE
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PATCH = "Hide match tabs"
private const val TAB = "Lcom/livescore/sevolution/common/Pill;"
private const val DESTINATION = "Lcom/livescore/sevolution/common/DetailsDestination;"
private const val MATCH_PAGE = "Lcom/livescore/sevolution/fragment/SevOverviewFragment;"
private const val MATCH_TABS = "Lcom/livescore/sevolution/sevdetails/SevDetailsInteractor;"
internal const val HIDDEN_TAB_CHECK = "hevalIsHiddenTab"

// Builds a football match's two tab lists: the row on the match page and the pages behind it.
internal object MatchTabsFingerprint : Fingerprint(
    definingClass = "Lcom/livescore/sevolution/mappers/PillsMapper;",
    name = "invoke",
    returnType = "Lcom/livescore/sevolution/repo/SevPillsData;",
    parameters = listOf("Lcom/livescore/sevolution/repo/models/SoccerOverviewData;", "Z"),
)

// Opens the tab a link or notification names, once the match is loaded.
internal object OpenTabFromLinkFingerprint : Fingerprint(
    definingClass = MATCH_PAGE,
    name = "navigateByNavArgs",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

/** A tab this patch can hide. Betting is not among them: the app's own odds setting and "Hide betting content" cover it. */
private class HideableTab(val constant: String, key: String, title: String) {
    val option = booleanOption(
        key = key,
        default = false,
        title = "Hide $title",
        description = "Removes the $title tab from football matches. Cards that open it stay, but tapping them does nothing.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab("LINEUPS", "hideLineups", "Line-ups"),
    HideableTab("STATS", "hideStats", "Stats"),
    HideableTab("TIMELINE", "hideTimeline", "Timeline"),
    HideableTab("TABLE", "hideTable", "Table"),
    HideableTab("DRAW", "hideDraw", "Draw"),
    HideableTab("HIGHLIGHTS", "hideHighlights", "Highlights"),
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.opensTab() = methodRef()?.let { it.definingClass == MATCH_TABS && it.name == "onTabChanged" } == true
private fun Method.code(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

/** The one call of List.[name] in this method: its index and the list's register. */
private fun MutableMethod.listCall(name: String): Pair<Int, Int> {
    val calls = code().withIndex().filter { (_, insn) ->
        insn.methodRef()?.let { it.definingClass == "Ljava/util/List;" && it.name == name } == true
    }
    val (index, call) = calls.singleOrNull() ?: throw PatchException("$PATCH: ${calls.size} calls of List.$name in the tab lists, expected one")
    return index to (call as FiveRegisterInstruction).registerC
}

/** Adds `static boolean hevalIsHiddenTab(DetailsDestination)` to the match page; no destination is not hidden. */
private fun BytecodePatchContext.addHiddenTabCheck(hidden: List<String>) {
    val checks = hidden.joinToString("\n") { tab ->
        """
            sget-object v1, $TAB->$tab:$TAB
            if-eq v0, v1, :hidden
        """
    }
    val check = ImmutableMethod(
        MATCH_PAGE,
        HIDDEN_TAB_CHECK,
        listOf(ImmutableMethodParameter(DESTINATION, null, null)),
        "Z",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructionsWithLabelsChecked(
            0,
            """
                if-eqz p0, :shown
                invoke-virtual { p0 }, $DESTINATION->getPill()$TAB
                move-result-object v0
                $checks
                :shown
                const/4 v0, 0x0
                return v0
                :hidden
                const/4 v0, 0x1
                return v0
            """,
        )
    }
    mutableClassDefBy(MATCH_PAGE).methods.add(check)
}

// 2026-12-26, 10.7: the tabs leave both lists before the app's own empty and size checks, so a match without any tab
// left is a match without tabs, which the app knows. Two places open a tab by its name (a tap, a link); both skip a
// hidden one, because the page behind it would fall back to another tab.
@Suppress("unused")
val hideMatchTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose on football match pages; the row goes too when fewer than two are left. Odds are in Hide betting content.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LIVESCORE)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }.map { it.constant }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        val tabs = classDefBy(TAB).fields.filter { it.type == TAB }.map { it.name }
        (hidden - tabs.toSet()).let { if (it.isNotEmpty()) throw PatchException("$PATCH: $TAB has no $it") }
        if (classDefBy(DESTINATION).methods.none { it.name == "getPill" && it.returnType == TAB && it.parameterTypes.isEmpty() }) {
            throw PatchException("$PATCH: $DESTINATION names no tab")
        }

        // Step 1: the lists.
        val lists = MatchTabsFingerprint.method
        val (empty, pages) = lists.listCall("isEmpty")
        val (size, row) = lists.listCall("size")
        val answer = lists.code()[empty + 1]
        if (answer.opcode != Opcode.MOVE_RESULT || size < empty || pages == row) {
            throw PatchException("$PATCH: the tab lists are checked in another way")
        }
        // Written by the isEmpty() call itself, so nothing reads its old value.
        val scratch = (answer as OneRegisterInstruction).registerA
        if (scratch == pages || scratch == row) throw PatchException("$PATCH: v$scratch holds a tab list")

        // Step 2: a tap (cards, the row). The page's one static method that opens the tab it is given.
        val page = mutableClassDefBy(MATCH_PAGE)
        val opening = page.methods.filter { method -> method.code().any { it.opensTab() } }
        val link = OpenTabFromLinkFingerprint.method
        val tap = opening.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.parameterTypes.lastOrNull()?.toString() == DESTINATION
        } ?: throw PatchException("$PATCH: the tap handler was not found among ${opening.map { it.name }}")
        if (opening.size != 2 || opening.none { it.name == link.name }) {
            throw PatchException("$PATCH: tabs are opened by ${opening.map { it.name }}, expected a tap and a link")
        }
        val tapLocals = tap.implementation!!.registerCount - tap.parameterTypes.size
        if (tapLocals < 1) throw PatchException("$PATCH: the tap handler has no free register")
        tap.requireNoBranchTargetAt(0, PATCH)

        // Step 3: a link. `if (destination != null) open(destination)`; a hidden one becomes null, "no tab named".
        val linkCode = link.code()
        val open = linkCode.indexOfFirst { it.opensTab() }
        val call = linkCode[open] as FiveRegisterInstruction
        val destination = call.registerD
        val test = (open downTo 0).firstOrNull { linkCode[it].opcode == Opcode.IF_EQZ }
            ?: throw PatchException("$PATCH: a link's tab is opened without a check")
        // The view model's register is written on both ways out of the test before anything reads it.
        val free = call.registerC
        val written = linkCode.getOrNull(test + 2)
        if ((linkCode[test] as OneRegisterInstruction).registerA != destination || free == destination || maxOf(free, destination) > 15 ||
            written?.opcode != Opcode.MOVE_RESULT_OBJECT || (written as OneRegisterInstruction).registerA != free
        ) {
            throw PatchException("$PATCH: a link's tab is opened in another way")
        }

        val removals = hidden.joinToString("\n") { tab ->
            """
                sget-object v$scratch, $TAB->$tab:$TAB
                invoke-interface { v$pages, v$scratch }, Ljava/util/List;->remove(Ljava/lang/Object;)Z
                invoke-interface { v$row, v$scratch }, Ljava/util/List;->remove(Ljava/lang/Object;)Z
            """
        }
        lists.addInstructionsAtControlFlowLabelChecked(empty, removals)
        addHiddenTabCheck(hidden)
        tap.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static/range { p${tap.parameterTypes.size - 1} .. p${tap.parameterTypes.size - 1} }, $MATCH_PAGE->$HIDDEN_TAB_CHECK($DESTINATION)Z
                move-result v0
                if-eqz v0, :open
                return-void
                :open
                nop
            """,
        )
        link.addInstructionsAtControlFlowLabelChecked(
            test,
            """
                invoke-static { v$destination }, $MATCH_PAGE->$HIDDEN_TAB_CHECK($DESTINATION)Z
                move-result v$free
                if-eqz v$free, :open
                const/4 v$destination, 0x0
                :open
                nop
            """,
        )
    }
}
