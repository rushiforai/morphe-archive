package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

private const val SA_BROADCAST = "LX/SelectBroadcast;"
private const val SA_STATE = "LX/SelectState;"
private const val SA_PICKED = "LX/SelectPicked;"
private const val SA_KEYS = "LX/SelectKeys;"
private const val SA_BAR = "LX/SelectBar;"
private const val SA_BUTTON = "LX/SelectButton;"
private const val SA_ICON = "LX/SelectIcon;"
private const val SA_SET = "Lcom/google/common/collect/ImmutableSet;"
private const val SA_CONTEXT = "Landroid/content/Context;"
private const val SA_TRACE_END = "invoke-static {}, LX/1cF;->A00()V"
internal const val SYNTHETIC_SELECT_ALL_STATE = "$SA_BROADCAST->A00($IMMUTABLE_LIST)V"
internal const val SYNTHETIC_SELECT_ALL_BAR = "$SA_BAR->DDe()Ljava/util/List;"
internal const val SYNTHETIC_SELECT_ALL_CLICK = "$SA_BAR->ETa(Landroid/view/View;Ljava/lang/String;Ljava/lang/String;I)V"
private const val SA_KEY_CALL = "$SA_KEYS->A0S($THREAD_SUMMARY)$THREAD_KEY_TYPE"
private const val SA_STATE_FIELD = "$SA_BROADCAST->A02:$SA_STATE"
private const val SA_CONFIG_FIELD = "$SA_BAR->A0X:$SELECT_ALL_CONFIG"
private const val SA_CONTEXT_FIELD = "$SA_BAR->A0O:$SA_CONTEXT"
private const val SA_SESSION_FIELD = "$SA_BAR->A0R:$FB_USER_SESSION"
private const val SA_LABEL_FIELD = "$SA_BUTTON->A06:Ljava/lang/String;"
private const val SA_FACTORY = "$SA_BAR->A02(Ljava/lang/Object;Ljava/lang/Object;)$SA_BUTTON"
private const val SA_LABEL_SETTER = "$SA_BUTTON->A01($SA_CONTEXT${SA_BUTTON}I)V"
private const val SA_ICON_SETTER = "$SA_BUTTON->A00($SA_CONTEXT$FB_USER_SESSION$SA_ICON$SA_BUTTON)V"
private const val SA_ADDER = "$SA_BUTTON->A02(${SA_BUTTON}Ljava/lang/String;Ljava/util/AbstractCollection;)V"
private const val SA_PICKED_READ = "invoke-virtual {v3}, $SA_STATE->A01()$SA_SET"
private const val SA_SITE = "const/4 v6, 0x1"
private const val SA_ARCHIVE_NAME = "const-string v0, \"BulkArchiveThreadsButton\""
private const val SA_RETURN = "return-object v5"
private const val SA_TAP_COPY = "move-object/from16 v5, p2"
private const val SA_NAMES = "A02,A00,A01,A0e"
private val SA_STATIC = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
private val SA_TABLES = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)

/**
 * The selection broadcast as 591 writes it (14 registers, so p0 is v12 and the chat list p1 is v13), cut down: the
 * picking check, the picked set and its empty check, the broadcast's names, and the loop's thread key call.
 */
private val SA_BROADCAST_BODY = """
    const/4 v5, 0x0
    iget-object v3, p0, $SA_STATE_FIELD
    iget-boolean v0, v3, $SA_STATE->A01:Z
    if-eqz v0, :off
    $SA_PICKED_READ
    move-result-object v3
    $SA_SITE
    invoke-virtual {v3}, Ljava/util/AbstractCollection;->isEmpty()Z
    move-result v0
    if-eqz v0, :some
    const-string v0, "INBOX_MULTI_SELECT_THREAD_SELECTED"
    const-string v1, "multi_select_bulk_actions_config"
    goto :off
    :some
    invoke-virtual {p1}, Ljava/util/AbstractCollection;->iterator()Ljava/util/Iterator;
    move-result-object v4
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v4
    check-cast v4, $THREAD_SUMMARY
    invoke-static {v4}, $SA_KEY_CALL
    move-result-object v1
    :off
    return-void
""".trimIndent()

/** The state's copy of what's picked, which the broadcast asks for. */
private val SA_COPY_BODY = """
    iget-object v0, p0, $SA_STATE->A02:$SA_PICKED
    invoke-static {v0}, $SA_SET->A09(Ljava/util/Collection;)$SA_SET
    move-result-object v0
    invoke-static {v0}, LX/csz;->A0n(Ljava/lang/Object;)V
    return-object v0
""".trimIndent()

/** The state's method that turns picking on or off, cut down to the part that empties the selection of another state. */
private val SA_MODE_BODY = """
    iput-boolean p1, p0, $SA_STATE->A01:Z
    iget-object v2, p0, $SA_STATE->A03:$SA_STATE
    iget-object v1, v2, $SA_STATE->A02:$SA_PICKED
    invoke-virtual {v1}, $SA_PICKED->clear()V
    invoke-static {v2}, $SA_STATE->A00($SA_STATE)V
    invoke-static {p0}, $SA_STATE->A00($SA_STATE)V
    return-void
""".trimIndent()

private val SA_KEY_BODY = """
    iget-object v0, p0, $THREAD_SUMMARY->A0e:$THREAD_KEY_TYPE
    invoke-static {v0}, LX/csz;->A0a(Ljava/lang/Object;)V
    return-object v0
""".trimIndent()

/** The bar's button list (13 registers, p0 in v12), cut down to the Archive button between the list and its one return. */
private val SA_BAR_BODY = """
    new-instance v5, Ljava/util/ArrayList;
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V
    iget-object v3, p0, $SA_CONFIG_FIELD
    if-eqz v3, :done
    iget-object v7, p0, $SA_CONTEXT_FIELD
    iget-object v4, p0, $SA_SESSION_FIELD
    invoke-static {v7, v4}, $SA_FACTORY
    move-result-object v1
    const v0, 0x7f140b09
    invoke-static {v7, v1, v0}, $SA_LABEL_SETTER
    sget-object v0, $SA_ICON->A1J:$SA_ICON
    invoke-static {v7, v4, v0, v1}, $SA_ICON_SETTER
    $SA_ARCHIVE_NAME
    invoke-static {v1, v0, v5}, $SA_ADDER
    :done
    $SA_TRACE_END
    $SA_RETURN
""".trimIndent()

/**
 * The same list written in as few registers as it takes, the list in v4. With seven registers p0 is v6, which leaves
 * v0 to v3 and v5 for the button, and with six there's one too few.
 */
private val SA_TIGHT_BAR_BODY = """
    new-instance v4, Ljava/util/ArrayList;
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V
    iget-object v3, p0, $SA_CONFIG_FIELD
    if-eqz v3, :done
    iget-object v2, p0, $SA_CONTEXT_FIELD
    iget-object v3, p0, $SA_SESSION_FIELD
    invoke-static {v2, v3}, $SA_FACTORY
    move-result-object v1
    const v0, 0x7f140b09
    invoke-static {v2, v1, v0}, $SA_LABEL_SETTER
    sget-object v0, $SA_ICON->A1J:$SA_ICON
    invoke-static {v2, v3, v0, v1}, $SA_ICON_SETTER
    $SA_ARCHIVE_NAME
    invoke-static {v1, v0, v4}, $SA_ADDER
    :done
    $SA_TRACE_END
    return-object v4
""".trimIndent()

/** The bar's tap handler (20 registers, p0 in v15 and the tapped id p2 in v17), down to its Archive check. */
private val SA_TAP_BODY = """
    invoke-static {}, LX/18k;->A18()V
    $SA_TAP_COPY
    $SA_ARCHIVE_NAME
    invoke-virtual {v5, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :other
    return-void
    :other
    return-void
""".trimIndent()

private val SA_LABEL_SETTER_BODY = """
    invoke-virtual {p0, p2}, $SA_CONTEXT->getString(I)Ljava/lang/String;
    move-result-object v0
    iput-object v0, p1, $SA_LABEL_FIELD
    return-void
""".trimIndent()

private fun saIcon(name: String, ordinal: Int, field: String) = """
    new-instance v0, $SA_ICON
    const-string v1, "$name"
    const/4 v2, $ordinal
    invoke-direct {v0, v1, v2}, $SA_ICON-><init>(Ljava/lang/String;I)V
    sput-object v0, $SA_ICON->$field:$SA_ICON
""".trimIndent()

private val SA_ICON_INIT = listOf(saIcon("ARCHIVE", 0, "A1J"), saIcon("CHECKMARK_CIRCLE", 1, "A1p"),
    saIcon("CHECKMARK_CIRCLE_OUTLINE", 2, "A1q"), "return-void").joinToString("\n")

private fun saField(owner: String, name: String, type: String): Field =
    ImmutableField(owner, name, type, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, null)

private fun saBroadcast(body: String = SA_BROADCAST_BODY, id: String = SYNTHETIC_SELECT_ALL_STATE, registers: Int = 14) =
    fixtureMethod(id, body, registers)

private fun saBar(body: String = SA_BAR_BODY, registers: Int = 13) = fixtureMethod(SYNTHETIC_SELECT_ALL_BAR, body, registers)

private fun saTap(body: String = SA_TAP_BODY, registers: Int = 20) = fixtureMethod(SYNTHETIC_SELECT_ALL_CLICK, body, registers)

private val SA_BAR_FIELDS = listOf(saField(SA_BAR, "A0O", SA_CONTEXT), saField(SA_BAR, "A0R", FB_USER_SESSION), saField(SA_BAR, "A0X", SELECT_ALL_CONFIG))

/** The broadcast, the selection state, the thread key call, the bar with its tap handler, the button and its icons. */
internal fun selectAllFixture(
    broadcast: MutableMethod = saBroadcast(),
    bar: MutableMethod = saBar(),
    tap: MutableMethod = saTap(),
    copy: String = SA_COPY_BODY,
    mode: String = SA_MODE_BODY,
    key: String = SA_KEY_BODY,
    icons: String = SA_ICON_INIT,
    barFields: List<Field> = SA_BAR_FIELDS,
): List<MutableClass> = listOf(
    fixtureClass(SA_BROADCAST, listOf(broadcast), extraFields = listOf(saField(SA_BROADCAST, "A02", SA_STATE))),
    fixtureClass(SA_STATE, listOf(
        fixtureMethod("$SA_STATE->A01()$SA_SET", copy, registers = 2),
        fixtureMethod("$SA_STATE->A02(Z)V", mode, registers = 5),
        fixtureMethod("$SA_STATE->A00($SA_STATE)V", "return-void", registers = 1, flags = SA_STATIC),
    ), extraFields = listOf(saField(SA_STATE, "A01", "Z"), saField(SA_STATE, "A02", SA_PICKED))),
    fixtureClass(SA_KEYS, listOf(fixtureMethod(SA_KEY_CALL, key, registers = 1, flags = SA_STATIC))),
    fixtureClass(SA_BAR, listOf(bar, tap, fixtureMethod(SA_FACTORY, "const/4 v0, 0x0\nreturn-object v0", registers = 3, flags = SA_STATIC)),
        extraFields = barFields),
    fixtureClass(SA_BUTTON, listOf(fixtureMethod(SA_LABEL_SETTER, SA_LABEL_SETTER_BODY, registers = 4, flags = SA_STATIC)),
        extraFields = listOf(saField(SA_BUTTON, "A06", "Ljava/lang/String;"))),
    fixtureClass(SA_ICON, listOf(fixtureMethod("$SA_ICON-><clinit>()V", icons, registers = 3, flags = 0x10008)), superclass = "Ljava/lang/Enum;"),
)

private val SA_HOOKS = setOf(SELECT_ALL_STATE, SELECT_ALL_BAR, SELECT_ALL_CLICK)

private fun MutableMethod.saCode() = implementation!!.instructions.toList()

private fun List<Instruction>.saNoNops() = filter { it.opcode != Opcode.NOP }

private fun Instruction.saRef() = (this as? ReferenceInstruction)?.reference?.toString()

private fun Instruction.saArgs() = (this as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount) }

private fun List<Instruction>.saCalls(call: String) = count { it.opcode == Opcode.INVOKE_STATIC && it.saRef() == call }

private fun List<Instruction>.saBranches() = indices
    .filter { this[it] is BuilderOffsetInstruction && this[it].opcode !in SA_TABLES }
    .associateWith { (this[it] as BuilderOffsetInstruction).target.location.index }

/** Each stock branch moved by [size] wherever it or its landing sits at or past [at]. */
private fun Map<Int, Int>.saShifted(at: Int, size: Int) =
    entries.associate { (from, to) -> (if (from >= at) from + size else from) to (if (to >= at) to + size else to) }

private fun injectSelectAll(broadcast: MutableMethod, bar: MutableMethod, tap: MutableMethod) =
    injectControl(SELECT_ALL_CHATS, mapOf(SELECT_ALL_STATE to listOf(broadcast), SELECT_ALL_BAR to listOf(bar), SELECT_ALL_CLICK to listOf(tap)))

/** Three instructions in front of the stock const/4 at [at]: the state off p0 into v0, the names into its register, the call. */
private fun assertStateHook(method: MutableMethod, before: List<Instruction>, branches: Map<Int, Int>, at: Int, names: String, label: String) {
    val after = method.saCode()
    val owner = method.parameterRegister(0)
    val scratch = (before[at] as OneRegisterInstruction).registerA
    assertEquals(before.saNoNops().size + 3, after.saNoNops().size, label)
    assertEquals(Opcode.IGET_OBJECT, after[at].opcode, label)
    assertEquals(listOf(0, owner), (after[at] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) }, label)
    assertEquals(Opcode.CONST_STRING, after[at + 1].opcode, label)
    assertEquals(scratch, (after[at + 1] as OneRegisterInstruction).registerA, label)
    assertEquals(names, ((after[at + 1] as ReferenceInstruction).reference as StringReference).string, label)
    assertEquals(SELECT_ALL_SEEN, after[at + 2].saRef(), label)
    assertEquals(listOf(0, method.parameterRegister(1), scratch), after[at + 2].saArgs(), label)
    assertSame(before[at], after[at + 3], label)
    assertStockKept(before.saNoNops(), (after.take(at) + after.drop(at + 3)).saNoNops(), label)
    assertEquals(branches.saShifted(at, 3), after.saBranches(), "$label: stock branches")
    assertEquals(1, after.saCalls(SELECT_ALL_SEEN), label)
}

/**
 * Seventeen instructions in front of the list's one return building and adding the button, then the nop the skip lands
 * on, so nothing jumps onto the return itself and the message log button can still go in right before it.
 */
private fun assertBarHook(method: MutableMethod, before: List<Instruction>, branches: Map<Int, Int>, recipe: SelectAllRecipe, label: String) {
    val after = method.saCode()
    val at = recipe.barSite.at
    val list = recipe.barSite.list
    val (text, context, session, button, icon) = recipe.barSite.scratch
    assertEquals(before.saNoNops().size + 17, after.saNoNops().size, label)
    assertEquals(Opcode.NOP, after[at + 17].opcode, label)
    assertSame(before[at], after[at + 18], label)
    assertEquals(Opcode.RETURN_OBJECT, after[at + 18].opcode, label)
    assertTrue(at + 18 !in method.jumpTargets(), "$label: nothing jumps onto the return")
    assertEquals(recipe.config, after[at].saRef(), label)
    assertEquals(listOf(text, method.parameterRegister(0)), (after[at] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) }, label)
    assertEquals(SELECT_ALL_LABEL, after[at + 1].saRef(), label)
    assertEquals(Opcode.IF_EQZ, after[at + 3].opcode, label)
    assertEquals(at + 17, (after[at + 3] as BuilderOffsetInstruction).target.location.index, "$label: no label skips to the nop")
    assertEquals(listOf(context, session), after[at + 6].saArgs(), label)
    assertEquals(recipe.barSite.factory, after[at + 6].saRef(), label)
    assertEquals(Opcode.IPUT_OBJECT, after[at + 8].opcode, label)
    assertEquals(recipe.label, after[at + 8].saRef(), label)
    assertEquals(listOf(text, button), (after[at + 8] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) }, label)
    assertEquals(listOf(recipe.iconSome, recipe.iconAll), listOf(after[at + 9].saRef(), after[at + 10].saRef()), label)
    assertEquals(listOf(text, icon), after[at + 11].saArgs(), label)
    assertEquals(Opcode.CHECK_CAST, after[at + 13].opcode, label)
    assertEquals(listOf(context, session, text, button), after[at + 14].saArgs(), label)
    assertEquals(recipe.barSite.iconSetter, after[at + 14].saRef(), label)
    assertEquals(SELECT_ALL_BUTTON_ID, ((after[at + 15] as ReferenceInstruction).reference as StringReference).string, label)
    assertEquals(listOf(button, text, list), after[at + 16].saArgs(), label)
    assertEquals(recipe.barSite.adder, after[at + 16].saRef(), label)
    assertTrue(list !in recipe.barSite.scratch && recipe.barSite.scratch.all { it < method.parameterRegister(0) }, label)
    assertStockKept(before.saNoNops(), (after.take(at) + after.drop(at + 18)).saNoNops(), label)
    assertEquals(branches.saShifted(at, 18), after.saBranches() - (at + 3), "$label: stock branches")
    assertEquals(1, after.saCalls(SELECT_ALL_LABEL), label)
}

/** Five instructions at the top: the tapped id copied into v0 and handed over, and a return when it was ours. */
private fun assertTapHook(method: MutableMethod, before: List<Instruction>, branches: Map<Int, Int>, label: String) {
    val after = method.saCode()
    assertEquals(before.saNoNops().size + 5, after.saNoNops().size, label)
    assertEquals(Opcode.MOVE_OBJECT_FROM16, after[0].opcode, label)
    assertEquals(listOf(0, method.parameterRegister(2)), (after[0] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) }, label)
    assertEquals(SELECT_ALL_TAPPED, after[1].saRef(), label)
    assertEquals(Opcode.MOVE_RESULT, after[2].opcode, label)
    assertEquals(Opcode.IF_EQZ, after[3].opcode, label)
    assertEquals(5, (after[3] as BuilderOffsetInstruction).target.location.index, "$label: another button goes on to the stock handler")
    assertEquals(Opcode.RETURN_VOID, after[4].opcode, label)
    assertSame(before[0], after[5], label)
    assertStockKept(before.saNoNops(), after.drop(5).saNoNops(), label)
    assertEquals(branches.saShifted(0, 5), after.saBranches() - 3, "$label: stock branches")
    assertEquals(1, after.saCalls(SELECT_ALL_TAPPED), label)
}

class SelectAllChatsTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
        selectAllRecipe = null
        messageLogButtonRecipe = null
    }

    @Test fun theFinderAndItsMirrorTakeTheBroadcastTheBarAndItsTapHandler() {
        val found = mirroredControls(selectAllFixture())
        assertEquals(setOf(SYNTHETIC_SELECT_ALL_STATE), found.getValue(SELECT_ALL_STATE).map { it.hookId() }.toSet())
        assertEquals(setOf(SYNTHETIC_SELECT_ALL_BAR), found.getValue(SELECT_ALL_BAR).map { it.hookId() }.toSet())
        assertEquals(setOf(SYNTHETIC_SELECT_ALL_CLICK), found.getValue(SELECT_ALL_CLICK).map { it.hookId() }.toSet())
        validateControls(found, SA_HOOKS)
    }

    @Test fun theRecipeNamesWhatTheExtensionReadsAndTheButtonIsBuiltFrom() {
        val recipe = assertNotNull(resolveSelectAllRecipe(selectAllFixture()))
        assertEquals(SA_NAMES, recipe.names)
        assertEquals(SA_CONFIG_FIELD, recipe.config)
        assertEquals(SA_LABEL_FIELD, recipe.label)
        assertEquals("$SA_ICON->A1q:$SA_ICON", recipe.iconSome)
        assertEquals("$SA_ICON->A1p:$SA_ICON", recipe.iconAll)
        assertEquals(SelectAllStateSite(6, 6, 12, 13, SA_STATE_FIELD, SA_STATE, "A01", SA_KEY_CALL), recipe.stateSite)
        assertEquals(SelectAllBarSite(15, 5, 12, listOf(0, 1, 2, 3, 4), SA_CONTEXT_FIELD, SA_SESSION_FIELD, SA_FACTORY, SA_LABEL_SETTER,
            SA_ICON_SETTER, SA_ADDER, SA_BUTTON, SA_ICON), recipe.barSite)
    }

    @Test fun eachHookGoesInWhereItsStockSiteIs() {
        val broadcast = saBroadcast()
        val bar = saBar()
        val tap = saTap()
        val classes = selectAllFixture(broadcast, bar, tap)
        val recipe = assertNotNull(resolveSelectAllRecipe(classes))
        findSelectAllChats(classes)
        val beforeState = broadcast.saCode()
        val beforeBar = bar.saCode()
        val beforeTap = tap.saCode()
        // Branch targets are live labels, so their stock landings are read before anything goes in.
        val stateBranches = beforeState.saBranches()
        val barBranches = beforeBar.saBranches()
        val tapBranches = beforeTap.saBranches()
        assertTrue(stateBranches.isNotEmpty() && barBranches.isNotEmpty() && tapBranches.isNotEmpty())
        injectSelectAll(broadcast, bar, tap)
        assertStateHook(broadcast, beforeState, stateBranches, recipe.stateSite.at, SA_NAMES, "fixture")
        assertBarHook(bar, beforeBar, barBranches, recipe, "fixture")
        assertTapHook(tap, beforeTap, tapBranches, "fixture")
        assertEquals(17, tap.saCode()[0].let { (it as TwoRegisterInstruction).registerB })
    }

    @Test fun aTightBarBuildsTheButtonInTheRegistersLeftBelowP0() {
        val bar = saBar(SA_TIGHT_BAR_BODY, registers = 7)
        val broadcast = saBroadcast()
        val tap = saTap()
        val classes = selectAllFixture(broadcast, bar, tap)
        val recipe = assertNotNull(resolveSelectAllRecipe(classes))
        assertEquals(listOf(0, 1, 2, 3, 5), recipe.barSite.scratch)
        assertEquals(4, recipe.barSite.list)
        findSelectAllChats(classes)
        val before = bar.saCode()
        val branches = before.saBranches()
        injectSelectAll(broadcast, bar, tap)
        assertBarHook(bar, before, branches, recipe, "tight")
    }

    @Test fun aSecondPassLeavesEveryHookAlone() {
        val broadcast = saBroadcast()
        val bar = saBar()
        val tap = saTap()
        findSelectAllChats(selectAllFixture(broadcast, bar, tap))
        injectSelectAll(broadcast, bar, tap)
        val once = listOf(broadcast, bar, tap).map { it.saCode() }
        injectSelectAll(broadcast, bar, tap)
        broadcast.injectSelectAllState()
        bar.injectSelectAllBar()
        tap.injectSelectAllClick()
        val twice = listOf(broadcast, bar, tap).map { it.saCode() }
        for ((a, b) in once.zip(twice)) {
            assertEquals(a.size, b.size)
            a.zip(b).forEachIndexed { i, (x, y) -> assertSame(x, y, "instruction $i") }
        }
    }

    @Test fun aBuildOfAnotherShapeGetsNoHooks() {
        fun changed(body: String, from: String, to: String): String {
            assertEquals(1, body.split(from).size - 1, from)
            return body.replace(from, to)
        }
        fun broadcast(from: String, to: String) = selectAllFixture(broadcast = saBroadcast(changed(SA_BROADCAST_BODY, from, to)))
        fun bar(from: String, to: String) = selectAllFixture(bar = saBar(changed(SA_BAR_BODY, from, to)))
        fun tap(from: String, to: String) = selectAllFixture(tap = saTap(changed(SA_TAP_BODY, from, to)))
        val cases = listOf(
            "the picked set read twice" to broadcast(SA_PICKED_READ, "$SA_PICKED_READ\n    $SA_PICKED_READ"),
            "something else after the picked set" to broadcast(SA_SITE, "const/16 v6, 0x1"),
            "v0 read before it's written again" to broadcast("invoke-virtual {v3}, Ljava/util/AbstractCollection;->isEmpty()Z",
                "invoke-virtual {v0}, Ljava/util/AbstractCollection;->isEmpty()Z"),
            "a branch onto the site" to selectAllFixture(broadcast = saBroadcast(
                changed(changed(SA_BROADCAST_BODY, SA_SITE, ":site\n    $SA_SITE"), "goto :off", "goto :site"))),
            "the site writing p0" to broadcast(SA_SITE, "const/4 v12, 0x1"),
            "the chat list written first" to broadcast("const/4 v5, 0x0", "const/4 v13, 0x0"),
            "no broadcast extra" to broadcast("const-string v1, \"multi_select_bulk_actions_config\"", "const-string v1, \"other\""),
            "a second thread key call" to broadcast("move-result-object v1\n:off",
                "move-result-object v1\n    invoke-static {v4}, LX/SelectOther;->A0T($THREAD_SUMMARY)$THREAD_KEY_TYPE\n    move-result-object v1\n    :off"),
            "the picking flag off another field" to broadcast("iget-boolean v0, v3, $SA_STATE->A01:Z", "iget-boolean v0, p0, $SA_BROADCAST->A01:Z"),
            "a second return in the bar" to selectAllFixture(bar = saBar(changed(changed(SA_BAR_BODY, SA_TRACE_END, "if-eqz v7, :early\n    $SA_TRACE_END"),
                SA_RETURN, "$SA_RETURN\n    :early\n    const/4 v0, 0x0\n    return-object v0"))),
            "a branch onto the bar's return" to bar(SA_TRACE_END, "if-eqz v4, :ret\n    $SA_TRACE_END\n    :ret"),
            "the Archive button named twice" to bar(SA_ARCHIVE_NAME, "$SA_ARCHIVE_NAME\n    $SA_ARCHIVE_NAME"),
            "no label resource" to bar("const v0, 0x7f140b09", "move v0, v3"),
            "the button added to another list" to bar("invoke-static {v1, v0, v5}, $SA_ADDER", "invoke-static {v1, v0, v4}, $SA_ADDER"),
            "the context read off another register" to bar("iget-object v7, p0, $SA_CONTEXT_FIELD", "iget-object v7, v3, $SA_CONTEXT_FIELD"),
            "too few registers below p0" to selectAllFixture(bar = saBar(SA_TIGHT_BAR_BODY, registers = 6)),
            "no Archive check in the tap handler" to tap(SA_ARCHIVE_NAME, "const-string v0, \"BulkDeleteThreadsButton\""),
            "the tapped id never copied" to tap(SA_TAP_COPY, "move-object/from16 v5, p1"),
            "no local in the tap handler" to selectAllFixture(tap = saTap(SA_TAP_BODY.replace("v5", "v0"), registers = 5)),
            "the clear without its redraw" to selectAllFixture(mode = changed(SA_MODE_BODY, "invoke-static {v2}, $SA_STATE->A00($SA_STATE)V", "nop")),
            "the clear redrawing another state" to selectAllFixture(mode = changed(SA_MODE_BODY, "invoke-static {v2}, $SA_STATE->A00($SA_STATE)V",
                "invoke-static {p0}, $SA_STATE->A00($SA_STATE)V")),
            "a clear of another field" to selectAllFixture(mode = changed(SA_MODE_BODY, "$SA_STATE->A02:$SA_PICKED", "$SA_STATE->A04:$SA_PICKED")),
            "two redraw calls" to selectAllFixture(mode = changed(SA_MODE_BODY, "return-void", """
                iget-object v1, p0, $SA_STATE->A02:$SA_PICKED
                invoke-virtual {v1}, $SA_PICKED->clear()V
                invoke-static {p0}, $SA_STATE->A0B($SA_STATE)V
                return-void
            """.trimIndent())),
            "the picked set not copied off a field" to selectAllFixture(copy = changed(SA_COPY_BODY, "iget-object v0, p0, $SA_STATE->A02:$SA_PICKED", "const/4 v0, 0x0")),
            "the key call reading something else first" to selectAllFixture(key = "const/4 v0, 0x0\n$SA_KEY_BODY"),
            "no outline checkmark" to selectAllFixture(icons = SA_ICON_INIT.replace("\"CHECKMARK_CIRCLE_OUTLINE\"", "\"CHECKMARK_SQUARE\"")),
            "a second config field" to selectAllFixture(barFields = SA_BAR_FIELDS + saField(SA_BAR, "A0Y", SELECT_ALL_CONFIG)),
        )
        for ((case, classes) in cases) {
            assertEquals(Triple(emptyList(), emptyList(), emptyList()), findSelectAllChats(classes).let {
                Triple(it.first.map { m -> m.hookId() }, it.second.map { m -> m.hookId() }, it.third.map { m -> m.hookId() })
            }, case)
            val mirrored = mirroredControls(classes)
            assertEquals(emptyList(), SA_HOOKS.flatMap { mirrored.getValue(it) }, case)
            val methods = classes.flatMap { it.methods }.filter { it.hookId() in setOf(SYNTHETIC_SELECT_ALL_STATE, SYNTHETIC_SELECT_ALL_BAR, SYNTHETIC_SELECT_ALL_CLICK) }
            val before = methods.map { it.saCode() }
            assertFailsWith<PatchException>(case) {
                injectSelectAll(methods.single { it.hookId() == SYNTHETIC_SELECT_ALL_STATE }, methods.single { it.hookId() == SYNTHETIC_SELECT_ALL_BAR },
                    methods.single { it.hookId() == SYNTHETIC_SELECT_ALL_CLICK })
            }
            assertEquals(before, methods.map { it.saCode() }, case)
        }
    }

    @Test fun aMethodThatChangedAfterDiscoveryIsRefusedAndLeftAsItWas() {
        findSelectAllChats(selectAllFixture())
        val cases = listOf(
            "the broadcast" to Triple(saBroadcast(SA_BROADCAST_BODY.replace(SA_SITE, "const/4 v7, 0x1")), saBar(), saTap()),
            "the bar" to Triple(saBroadcast(), saBar(SA_BAR_BODY.replace("invoke-static {v1, v0, v5}", "invoke-static {v1, v0, v3}")), saTap()),
            "the tap handler" to Triple(saBroadcast(), saBar(), saTap(SA_TAP_BODY.replace(SA_TAP_COPY, "move-object/from16 v5, p1"))),
        )
        for ((case, methods) in cases) {
            val (broadcast, bar, tap) = methods
            val before = listOf(broadcast, bar, tap).map { it.saCode() }
            assertFailsWith<PatchException>(case) { injectSelectAll(broadcast, bar, tap) }
            assertEquals(before, listOf(broadcast, bar, tap).map { it.saCode() }, case)
        }
    }

    @Tag("native") @Test fun everySupportedBuildGetsAllThreeHooks() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            val (states, bars, taps) = findSelectAllChats(classes)
            val recipe = assertNotNull(selectAllRecipe, code)
            assertEquals(activeProfile.hooks.getValue(SELECT_ALL_STATE), states.map { it.hookId() }.toSet(), code)
            assertEquals(activeProfile.hooks.getValue(SELECT_ALL_BAR), bars.map { it.hookId() }.toSet(), code)
            assertEquals(activeProfile.hooks.getValue(SELECT_ALL_CLICK), taps.map { it.hookId() }.toSet(), code)
            assertEquals(4, recipe.names.split(',').count { it.isNotEmpty() }, code)
            assertEquals(recipe.bar.definingClass, recipe.click.definingClass, code)
            validateControls(mapOf(SELECT_ALL_STATE to states, SELECT_ALL_BAR to bars, SELECT_ALL_CLICK to taps), SA_HOOKS)
            val broadcast = MutableMethod(states.single())
            val bar = MutableMethod(bars.single())
            val tap = MutableMethod(taps.single())
            val beforeState = broadcast.saCode()
            val beforeBar = bar.saCode()
            val beforeTap = tap.saCode()
            val stateBranches = beforeState.saBranches()
            val barBranches = beforeBar.saBranches()
            val tapBranches = beforeTap.saBranches()
            injectSelectAll(broadcast, bar, tap)
            assertStateHook(broadcast, beforeState, stateBranches, recipe.stateSite.at, recipe.names, code)
            assertBarHook(bar, beforeBar, barBranches, recipe, code)
            assertTapHook(tap, beforeTap, tapBranches, code)
            injectSelectAll(broadcast, bar, tap)
            assertEquals(beforeState.saNoNops().size + 3, broadcast.saCode().saNoNops().size, "$code second pass")
            assertEquals(beforeBar.saNoNops().size + 17, bar.saCode().saNoNops().size, "$code second pass")
            assertEquals(beforeTap.saNoNops().size + 5, tap.saCode().saNoNops().size, "$code second pass")
            // The message log button hooks the same bar and tap handler, and either control can go in first.
            findMessageLogButton(classes)
            for (selectAllFirst in listOf(true, false)) {
                val order = "$code, ${if (selectAllFirst) "Select all" else "message log"} first"
                val sharedBar = MutableMethod(bars.single())
                val sharedTap = MutableMethod(taps.single())
                val stockTapStart = sharedTap.saCode()[0]
                if (selectAllFirst) { sharedBar.injectSelectAllBar(); sharedTap.injectSelectAllClick() }
                sharedBar.injectMessageLogBar()
                sharedTap.injectMessageLogClick()
                if (!selectAllFirst) { sharedBar.injectSelectAllBar(); sharedTap.injectSelectAllClick() }
                val barCode = sharedBar.saCode()
                val ret = barCode.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                assertEquals(listOf(1, 1), listOf(barCode.saCalls(SELECT_ALL_LABEL), barCode.saCalls(MESSAGE_LOG_BUTTON_ADD)), order)
                assertEquals(beforeBar.saNoNops().size + 21, barCode.saNoNops().size, order)
                assertTrue(ret !in sharedBar.jumpTargets(), "$order: nothing jumps onto the return")
                val tapCode = sharedTap.saCode()
                // The message log's tap hook calls through invoke-static/range, so its call is counted by reference.
                assertEquals(listOf(1, 1), listOf(tapCode.saCalls(SELECT_ALL_TAPPED), tapCode.count { it.saRef() == MESSAGE_LOG_BUTTON_CLICKED }), order)
                assertSame(stockTapStart, tapCode[9], order)
            }
        }
    }
}
