package app.template.patches.onefootball.tabs

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_ONEFOOTBALL
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import app.morphe.patcher.util.findFreeRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * A tab "Hide main tabs" can remove: the BottomNavigationTabType constant, its id in the Flutter bar and its option.
 * Home, Matches and Profile always stay.
 */
private class HideableTab(val type: String, val flutterId: String, key: String, title: String) {
    val option = booleanOption(
        key = key,
        default = true,
        title = "Hide $title",
        description = "Removes the $title tab from the bottom bar.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab("GAMES_HUB", "games_hub", "hideGamesHub", "Games hub"),
    HideableTab("TV", "tv", "hideTv", "TV"),
    HideableTab("FLICKS", "flicks", "hideFlicks", "Flicks"),
    HideableTab("MARKETPLACE", "marketplace", "hideMarketplace", "Marketplace"),
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.isBuilderCall(name: String) =
    methodRef()?.let { it.definingClass == TABS_BUILDER && it.name == name } == true

private fun Instruction.isTabConstant(type: String) = opcode == Opcode.SGET_OBJECT &&
    ((this as ReferenceInstruction).reference as? FieldReference)?.let { it.definingClass == TAB_TYPE && it.name == type } == true

// 2026-12-20, 15.155.0: the native bottom bar is built in one method, one block per tab:
// sget-object <type>, addTab, [withBadge], onClick. Every block calls addTab on the builder that
// setupTabs() returned and drops the chained results, so jumping over a whole block leaves the
// builder chain valid. A goto goes in front of each chosen block (it takes over the block's
// branch labels, so the feature-flag checks that jump to the block skip it too). Activities that
// have no tab of their own highlight the saved tab; a saved tab that is hidden (a games hub or
// marketplace deep link saves one) is highlighted as Home instead.
// 2026-12-24: the Flutter bottom bar (remote flag flutter_bottom_navigation) gets its tabs as JSON from
// MainContainerNavigation.buildRoute, one tab object + JSONArray.put(tab) each. The put of a chosen tab is
// removed (its result is dropped and only that tab's own code jumps to it), and a request to open a hidden tab opens Home.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = "Hide main tabs",
    description = "Hides the tabs you choose from the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ONEFOOTBALL)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val chosen = HIDEABLE_TABS.filter { it.option.value == true }
        val hidden = chosen.map { it.type }
        if (hidden.isEmpty()) {
            throw PatchException("Hide main tabs: no tab is chosen; turn on at least one option or leave the patch off")
        }

        // Validate all three methods before the first edit.
        val bar = ShowDefaultBottomNavigationFingerprint.method
        val builder = builderRegister(bar)
        hidden.forEach { tabBlock(bar, it, builder) }

        val activeTab = BottomNavigationActiveTabFingerprint.method
        val activeInsns = activeTab.implementation!!.instructions
        val valueOf = activeInsns.indexOfFirst { insn ->
            insn.methodRef()?.let { it.definingClass == TAB_TYPE && it.name == "valueOf" } == true
        }
        val result = activeInsns.getOrNull(valueOf + 1)
        val returned = activeInsns.getOrNull(valueOf + 2)
        if (result?.opcode != Opcode.MOVE_RESULT_OBJECT || returned?.opcode != Opcode.RETURN_OBJECT ||
            (returned as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA
        ) {
            throw PatchException("Hide main tabs: getBottomNavigationActiveTab no longer returns valueOf(...) directly")
        }
        val tab = result.registerA
        val scratch = activeTab.findFreeRegister(valueOf + 2, tab)
        if (tab > 15 || scratch > 15) {
            throw PatchException("Hide main tabs: getBottomNavigationActiveTab registers v$tab / v$scratch do not fit if-eq")
        }

        val flutterBar = FlutterBottomBarFingerprint.method
        val puts = chosen.map { flutterTabPut(flutterBar, it.flutterId) }
        flutterBar.requireNoBranchTargetAt(0, "Hide main tabs")
        val spare = flutterBar.findFreeRegister(0)
        if (spare > 15 || flutterBar.implementation!!.registerCount > 16) {
            throw PatchException("Hide main tabs: buildRoute has ${flutterBar.implementation!!.registerCount} registers, v$spare free")
        }

        // 1. Skip each chosen tab's block in the bar builder, top to bottom, finding each block again
        // after the previous goto. A goto that jumps to the next block's first instruction then also
        // runs that block's goto when that block is hidden too (the labels move to the new goto).
        for (type in HIDEABLE_TABS.map { it.type }.filter { it in hidden }.sortedBy { tabBlockStart(bar, it) }) {
            val (start, after) = tabBlock(bar, type, builder)
            bar.addInstructionsAtControlFlowLabelChecked(
                start,
                "goto :hidden_tab_end",
                ExternalLabel("hidden_tab_end", after),
            )
        }

        // 2. A saved tab that is hidden is highlighted as Home (in front of the return-object).
        val checks = hidden.joinToString("\n") { type ->
            """
                sget-object v$scratch, $TAB_TYPE->$type:$TAB_TYPE
                if-eq v$tab, v$scratch, :hidden_tab
            """.trimIndent()
        }
        activeTab.addInstructionsWithLabelsChecked(
            valueOf + 2,
            """
                $checks
                goto :stock
                :hidden_tab
                sget-object v$tab, $TAB_TYPE->HOME:$TAB_TYPE
            """,
            ExternalLabel("stock", activeInsns[valueOf + 2]),
        )

        // 3. The Flutter bar: leave the chosen tabs out of the list, and open Home when one of them is asked for.
        puts.sortedDescending().forEach { flutterBar.removeInstruction(it) }
        val requests = chosen.joinToString("\n") {
            """
                const-string v$spare, "${it.flutterId}"
                invoke-virtual { v$spare, p1 }, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
                move-result v$spare
                if-nez v$spare, :hidden_tab
            """.trimIndent()
        }
        flutterBar.addInstructionsWithLabelsChecked(
            0,
            """
                $requests
                goto :stock
                :hidden_tab
                const-string p1, "home"
            """,
            ExternalLabel("stock", flutterBar.getInstruction(0)),
        )
    }
}

/**
 * The JSONArray.put that adds the tab [id] to the Flutter bar: the first one after its id, with only this tab's tab object
 * built in between. Only code of the same tab may jump to it (marketplace skips its "tappable" entry that way).
 */
private fun flutterTabPut(method: MutableMethod, id: String): Int {
    val insns = method.implementation!!.instructions
    val ids = insns.indices.filter { ((insns[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == id }
    val put = (ids.firstOrNull() ?: insns.size).let { from ->
        (from until insns.size).firstOrNull { insns[it].methodRef()?.run { definingClass == "Lorg/json/JSONArray;" && name == "put" } == true }
    }
    if (ids.size != 1 || put == null || (ids[0]..put).count { insns[it].methodRef()?.name == "buildRoute\$tab" } != 1 ||
        insns.indices.any { it !in ids[0]..put && (insns[it] as? BuilderOffsetInstruction)?.target?.location?.index == put } ||
        insns[put + 1].opcode == Opcode.MOVE_RESULT_OBJECT
    ) {
        throw PatchException("Hide main tabs: the Flutter bar does not simply add its $id tab")
    }
    return put
}

/** The register setupTabs() returned into; every addTab and build() call uses it and nothing else writes it. */
private fun builderRegister(method: MutableMethod): Int {
    val insns = method.implementation!!.instructions
    val setup = insns.indexOfFirst { it.methodRef()?.name == "setupTabs" && it.methodRef()?.returnType == TABS_BUILDER }
    val result = insns.getOrNull(setup + 1)
    if (setup < 0 || result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Hide main tabs: showDefaultBottomNavigation does not start with setupTabs()")
    }
    val builder = (result as OneRegisterInstruction).registerA
    insns.forEachIndexed { index, insn ->
        if (index != setup + 1 && insn is OneRegisterInstruction && insn.registerA == builder &&
            insn.opcode.setsRegister()
        ) {
            throw PatchException("Hide main tabs: the builder register v$builder is overwritten at $index (${insn.opcode})")
        }
        if ((insn.isBuilderCall("addTab") || insn.isBuilderCall("build")) &&
            (insn as? FiveRegisterInstruction)?.registerC != builder
        ) {
            throw PatchException("Hide main tabs: ${insn.methodRef()?.name} at $index is not called on the setupTabs() builder")
        }
    }
    return builder
}

private fun tabBlockStart(method: MutableMethod, type: String): Int {
    val insns = method.implementation!!.instructions
    val starts = insns.indices.filter { insns[it].isTabConstant(type) }
    if (starts.size != 1) {
        throw PatchException("Hide main tabs: expected one $type tab in showDefaultBottomNavigation, found ${starts.size}")
    }
    return starts.single()
}

/**
 * The [type] block: its first instruction (the sget-object of the tab constant) and the instruction
 * after its onClick call. In between: exactly one addTab, no branch, no branch target.
 */
private fun tabBlock(method: MutableMethod, type: String, builder: Int): Pair<Int, Instruction> {
    val insns = method.implementation!!.instructions
    val start = tabBlockStart(method, type)
    if (!insns[start + 1].isBuilderCall("addTab") ||
        (insns[start + 1] as? FiveRegisterInstruction)?.registerD != (insns[start] as OneRegisterInstruction).registerA
    ) {
        throw PatchException("Hide main tabs: the $type constant is not passed straight to addTab")
    }
    val end = (start + 2 until insns.size).firstOrNull { insns[it].isBuilderCall("onClick") }
        ?: throw PatchException("Hide main tabs: the $type tab has no onClick")
    for (index in start + 1..end) {
        val insn = insns[index]
        if (index > start + 1 && insn.isBuilderCall("addTab")) {
            throw PatchException("Hide main tabs: the $type block runs into the next tab")
        }
        if (insn.opcode.name.startsWith("if-") || insn.opcode.name.startsWith("goto") || insn.opcode == Opcode.RETURN_VOID) {
            throw PatchException("Hide main tabs: the $type block branches at $index")
        }
        if (insn.location.labels.isNotEmpty()) {
            throw PatchException("Hide main tabs: the middle of the $type block is a branch target ($index)")
        }
        if (insn is OneRegisterInstruction && insn.registerA == builder && insn.opcode.setsRegister()) {
            throw PatchException("Hide main tabs: the $type block writes the builder register")
        }
    }
    val after = insns.getOrNull(end + 1) ?: throw PatchException("Hide main tabs: nothing follows the $type block")
    return start to after
}
