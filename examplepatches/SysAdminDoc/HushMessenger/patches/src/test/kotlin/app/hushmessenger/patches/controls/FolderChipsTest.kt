package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.hushmessenger.patches.stockControls
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag

/** 591's 500 names: the row component, its chip list builder, its tap listener and the filter enum. */
private const val ROW = "LX/5Uh;"
private const val CHIP_BUILDER = "LX/6h0;"
private const val LISTENER = "LX/5Ug;"
private const val FILTER = "LX/24n;"
internal const val SYNTHETIC_FOLDER_CHIPS = "$ROW->A06(LX/VkA;LX/2Zw;LX/2Zw;ZZ)LX/1HM;"
internal const val SYNTHETIC_FOLDER_CHIP_TAP = "$LISTENER->Fjp(I)V"
internal const val SYNTHETIC_FOLDER_CHIP_SHOWN = "$FOLDER_CHIP_BINDER->A00($FOLDER_CHIP_BINDER$FILTER)I"
private const val FILTER_GETTER = "$FOLDER_CHIP_BINDER->A01($FOLDER_CHIP_BINDER)Ljava/util/List;"

/** 591's LX/5Uh.A06 cut down: a chip per filter, the list, the color scheme, then the chips or the placeholder. */
private val ROW_BODY = """
    new-instance v1, $CHIP_BUILDER
    invoke-direct {v1}, $CHIP_BUILDER-><init>()V
    const-string v0, "All"
    invoke-virtual {v1, v0}, $CHIP_BUILDER->A03(Ljava/lang/CharSequence;)V
    invoke-virtual {v1}, $CHIP_BUILDER->A00()$IMMUTABLE_LIST
    move-result-object v3
    new-instance v4, $FOLDER_CHIP_SCHEME
    invoke-direct {v4}, $FOLDER_CHIP_SCHEME-><init>()V
    if-eqz p4, :placeholder
    new-instance v5, LX/6h4;
    invoke-direct {v5, v3, v4}, LX/6h4;-><init>(Ljava/util/List;Ljava/lang/Object;)V
    return-object v5
    :placeholder
    const/4 v5, 0x0
    return-object v5
""".trimIndent()

/** 591's LX/5Ug.Fjp: the tapped chip's filter off the binder's list, then Messenger's filter set to it. */
private val TAP_BODY = """
    iget-object v0, p0, $LISTENER->A00:$FOLDER_CHIP_BINDER
    invoke-static {v0}, $FILTER_GETTER
    move-result-object v0
    invoke-interface {v0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v1
    check-cast v1, $FILTER
    iget-object v0, p0, $LISTENER->A00:$FOLDER_CHIP_BINDER
    invoke-static {v0, v1, p1}, LX/2TC;->A01(Ljava/lang/Object;${FILTER}I)V
    return-void
""".trimIndent()

/** 591's binder A00: the filter's index in the binder's list, or 0 when it isn't there. */
private val SHOWN_BODY = """
    invoke-static {p0}, $FILTER_GETTER
    move-result-object v2
    invoke-interface {v2, p1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I
    move-result v0
    if-gez v0, :found
    const/4 v0, 0x0
    :found
    return v0
""".trimIndent()

private const val STATIC = 0x9

private fun row(body: String = ROW_BODY) = fixtureMethod(SYNTHETIC_FOLDER_CHIPS, body, 16)
private fun tap(body: String = TAP_BODY) = fixtureMethod(SYNTHETIC_FOLDER_CHIP_TAP, body, 14)
private fun shown(body: String = SHOWN_BODY) = fixtureMethod(SYNTHETIC_FOLDER_CHIP_SHOWN, body, 4, STATIC)

internal fun folderChipsFixture(): List<MutableClass> = folderChipsFixture(row(), tap(), shown())

private fun folderChipsFixture(row: MutableMethod, tap: MutableMethod, shown: MutableMethod): List<MutableClass> = listOf(
    fixtureClass(ROW, listOf(row)),
    fixtureClass(LISTENER, listOf(tap), interfaces = listOf("LX/McJ;"), extraFields = listOf(
        ImmutableField(LISTENER, "A00", FOLDER_CHIP_BINDER, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, null))),
    fixtureClass(FOLDER_CHIP_BINDER, listOf(shown, fixtureMethod(FILTER_GETTER, "const/4 v0, 0x0\nreturn-object v0", 2, STATIC))),
)

private fun MutableMethod.code(): List<Instruction> = implementation!!.instructions.toList()

private fun List<Instruction>.real() = filter { it.opcode != Opcode.NOP }

/** Where each branch lands, by index, read before the hook goes in, leaving out a switch's own offset to its table. */
private fun MutableMethod.landings(): Map<Int, Int> = code().withIndex()
    .filter { (_, it) -> it.opcode != Opcode.PACKED_SWITCH && it.opcode != Opcode.SPARSE_SWITCH }
    .mapNotNull { (at, instruction) -> (instruction as? BuilderOffsetInstruction)?.let { at to it.target.location.index } }.toMap()

private fun Instruction.ref() = (this as ReferenceInstruction).reference.toString()

private fun String.swapOnce(old: String, new: String): String {
    assertEquals(1, split(old).size - 1, "\"$old\" in the fixture")
    return replace(old, new)
}

/** [count] hook instructions at [at], every stock instruction kept as it was, and every stock branch landing where it did. */
private fun assertHookAt(method: MutableMethod, before: List<Instruction>, landings: Map<Int, Int>, at: Int, count: Int, label: String) {
    val after = method.code()
    assertStockKept(before.real(), (after.take(at) + after.drop(at + count)).real(), label)
    fun moved(index: Int) = if (index >= at) index + count else index
    for ((from, landing) in landings) assertEquals(moved(landing), (after[moved(from)] as BuilderOffsetInstruction).target.location.index, label)
}

/** The chip list goes through the extension and comes back as an ImmutableList in its own register. */
private fun assertChipsHook(method: MutableMethod, before: List<Instruction>, landings: Map<Int, Int>, site: FolderChipListSite, label: String) {
    val after = method.code()
    val at = site.call + 2
    val call = after[at] as RegisterRangeInstruction
    assertEquals(listOf(FOLDER_CHIPS_HELPER, site.list, 1), listOf(after[at].ref(), call.startRegister, call.registerCount), label)
    assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST), listOf(after[at + 1].opcode, after[at + 2].opcode), label)
    assertEquals(listOf(site.list, site.list), listOf((after[at + 1] as OneRegisterInstruction).registerA, (after[at + 2] as OneRegisterInstruction).registerA), label)
    assertEquals(IMMUTABLE_LIST, after[at + 2].ref(), label)
    assertHookAt(method, before, landings, at, 3, label)
}

/** The tapped chip's index and the filter list go to the extension right before Messenger reads the chip's filter. */
private fun assertTapHook(method: MutableMethod, before: List<Instruction>, landings: Map<Int, Int>, site: FolderChipTapSite, label: String) {
    val after = method.code()
    val call = after[site.get] as FiveRegisterInstruction
    assertEquals(listOf(FOLDER_CHIP_TAP_HELPER, 2, site.filters, site.index), listOf(after[site.get].ref(), call.registerCount, call.registerC, call.registerD), label)
    assertEquals("Ljava/util/List;->get(I)Ljava/lang/Object;", after[site.get + 1].ref(), label)
    assertHookAt(method, before, landings, site.get, 1, label)
}

/** The extension answers first, a non-negative answer is returned, and anything else lands on Messenger's own lookup. */
private fun assertShownHook(method: MutableMethod, before: List<Instruction>, landings: Map<Int, Int>, site: FolderChipShownSite, label: String) {
    val after = method.code()
    val call = after[2] as FiveRegisterInstruction
    assertEquals(listOf(FOLDER_CHIP_SHOWN_HELPER, 2, site.filters, site.filter), listOf(after[2].ref(), call.registerCount, call.registerC, call.registerD), label)
    assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_LTZ, Opcode.RETURN), after.subList(3, 6).map { it.opcode }, label)
    assertEquals(List(3) { site.result }, after.subList(3, 6).map { (it as OneRegisterInstruction).registerA }, label)
    assertEquals(6, (after[4] as BuilderOffsetInstruction).target.location.index, label)
    assertEquals("Ljava/util/List;->indexOf(Ljava/lang/Object;)I", after[6].ref(), label)
    assertHookAt(method, before, landings, 2, 4, label)
}

class FolderChipsTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theRowsChipsItsTapAndItsLitChipGoThroughTheExtensionOnce() {
        val (chips, picked, lit) = listOf(row(), tap(), shown())
        val found = findControls(folderChipsFixture(chips, picked, lit))
        assertEquals(listOf(SYNTHETIC_FOLDER_CHIPS), found.getValue(FOLDER_CHIPS).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_FOLDER_CHIP_TAP), found.getValue(FOLDER_CHIP_TAP).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_FOLDER_CHIP_SHOWN), found.getValue(FOLDER_CHIP_SHOWN).map { it.hookId() })
        val sites = Triple(chips.folderChipListSite()!!, picked.folderChipTapSite()!!, lit.folderChipShownSite()!!)
        assertEquals(FolderChipListSite(call = 4, list = 3), sites.first)
        assertEquals(FolderChipTapSite(get = 3, filters = 0, index = 13), sites.second)
        assertEquals(FolderChipShownSite(FILTER_GETTER, filters = 2, filter = 3, result = 0), sites.third)
        val befores = listOf(chips, picked, lit).map { it.code() }
        val landings = listOf(chips, picked, lit).map { it.landings() }
        assertEquals(mapOf(8 to 12), landings[0])
        repeat(2) { round ->
            injectControl("chat_folders", mapOf(FOLDER_CHIPS to listOf(chips), FOLDER_CHIP_TAP to listOf(picked), FOLDER_CHIP_SHOWN to listOf(lit)))
            val label = if (round == 0) "first" else "a second inject leaves it as it was"
            assertChipsHook(chips, befores[0], landings[0], sites.first, label)
            assertTapHook(picked, befores[1], landings[1], sites.second, label)
            assertShownHook(lit, befores[2], landings[2], sites.third, label)
        }
    }

    @Test fun aChangedRowIsNotTakenAndALookupABranchLandsOnIsRefusedBeforeAnyEdit() {
        val list = "invoke-virtual {v1}, $CHIP_BUILDER->A00()$IMMUTABLE_LIST\nmove-result-object v3\n"
        for ((case, fixture) in listOf(
            "two lists before the scheme" to folderChipsFixture(row(ROW_BODY.swapOnce(list, list + list)), tap(), shown()),
            "no color scheme" to folderChipsFixture(row(ROW_BODY.swapOnce("new-instance v4, $FOLDER_CHIP_SCHEME", "new-instance v4, LX/6hf;")), tap(), shown()),
        )) assertEquals(emptyList(), findControls(fixture).getValue(FOLDER_CHIPS).map { it.hookId() }, case)
        // The tap reads a chip index the listener overwrote first, so it isn't the one Messenger handed it.
        val reused = tap(TAP_BODY.swapOnce("move-result-object v0\n", "move-result-object v0\nconst/4 p1, 0x0\n"))
        assertEquals(emptyList(), findControls(folderChipsFixture(row(), reused, shown())).getValue(FOLDER_CHIP_TAP))
        // A later branch lands on Messenger's own lookup, right where the extension's answer would go.
        val landed = shown(SHOWN_BODY.swapOnce("invoke-interface {v2, p1}", ":lookup\ninvoke-interface {v2, p1}")
            .swapOnce("const/4 v0, 0x0\n", "const/4 v0, 0x0\ngoto :lookup\n"))
        assertEquals(FolderChipShownSite(FILTER_GETTER, filters = 2, filter = 3, result = 0), landed.folderChipShownSite())
        val before = landed.code()
        assertFailsWith<PatchException> { injectControl("chat_folders", mapOf(FOLDER_CHIP_SHOWN to listOf(landed))) }
        assertEquals(before, landed.code())
    }

    @Tag("native") @Test fun everySupportedBuildPutsTheFoldersInTheInboxTabs() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = stockControls(StockFixtureCache.classes(apk))
            for (key in listOf(FOLDER_CHIPS, FOLDER_CHIP_TAP, FOLDER_CHIP_SHOWN)) {
                assertEquals(activeProfile.hooks.getValue(key), found.getValue(key).map { it.hookId() }.toSet(), "$code $key")
            }
            val (chips, picked, lit) = listOf(FOLDER_CHIPS, FOLDER_CHIP_TAP, FOLDER_CHIP_SHOWN).map { MutableMethod(found.getValue(it).single()) }
            val sites = Triple(chips.validateFolderChips()!!, picked.validateFolderChipTap()!!, lit.validateFolderChipShown()!!)
            val befores = listOf(chips, picked, lit).map { it.code() }
            val landings = listOf(chips, picked, lit).map { it.landings() }
            injectControl("chat_folders", mapOf(FOLDER_CHIPS to listOf(chips), FOLDER_CHIP_TAP to listOf(picked), FOLDER_CHIP_SHOWN to listOf(lit)))
            assertChipsHook(chips, befores[0], landings[0], sites.first, "$code ${chips.hookId()}")
            assertTapHook(picked, befores[1], landings[1], sites.second, "$code ${picked.hookId()}")
            assertShownHook(lit, befores[2], landings[2], sites.third, "$code ${lit.hookId()}")
        }
    }
}
