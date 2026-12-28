package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

private const val BAR_OWNER = "LX/5Mx;"
private const val HELD = "LX/D4u;"
private const val ACTION_ROW = "LX/5pv;"
private const val ROW_CALL = "$HELD->BK8()$ACTION_ROW"
private const val SENT_CALL = "$ACTION_ROW->DLO()Z"
private const val MORE_OWNER = "LX/6PS;"
private const val MORE_LIST = "$MORE_OWNER->A04:$IMMUTABLE_LIST"
private const val LIST_BUILDER = "Lcom/google/common/collect/ImmutableList\$Builder;"
private const val COPY = "$IMMUTABLE_LIST->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST"
private const val BUILD = "LX/3Ax;->A00($LIST_BUILDER)$IMMUTABLE_LIST"
/** armeabi-v7a's build, which takes the last items too. */
private const val BUILD_WITH_REST = "LX/3BL;->A01(${LIST_BUILDER}Ljava/lang/Iterable;)$IMMUTABLE_LIST"
private const val ADD_ALL = "$LIST_BUILDER->addAll(Ljava/lang/Iterable;)$LIST_BUILDER"
private const val LIST_SIZE = "Ljava/util/AbstractCollection;->size()I"
private const val SHEET_BUILDER = "LX/Gs7;"

/** The synthetic labels for the two hooks, named after the build they were found in. */
internal const val ACTIONS_BAR = "$BAR_OWNER->AZZ(${HELD}Ljava/util/EnumMap;)LX/6BI;"
internal const val ACTIONS_MORE = "$MORE_OWNER->EEY(LX/1Hx;LX/5Bd;LX/Gsk;$DRAWER_METADATA$HELD)V"

/**
 * The held message's action builder cut down to what 587 shares: the sent flag asked of the held message's row, a copy
 * that isn't measured, and the full list's copy measured right where the other branch joins it. p1 is v8.
 */
private val BAR_BODY = """
    move-object v2, v8
    invoke-interface {v2}, $ROW_CALL
    move-result-object v3
    invoke-interface {v3}, $SENT_CALL
    move-result v4
    const-string v0, "$MESSAGE_ACTIONS_MARK"
    new-instance v5, Ljava/util/ArrayList;
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V
    invoke-static {v5}, $COPY
    move-result-object v6
    const/4 v2, 0x3
    if-nez v4, :sent
    invoke-static {v5}, $COPY
    move-result-object v1
    :measure
    invoke-virtual {v1}, $LIST_SIZE
    move-result v0
    if-le v0, v2, :fits
    const/4 v6, 0x0
    :fits
    return-object v6
    :sent
    move-object v1, v5
    goto :measure
""".trimIndent()

/**
 * The More sheet cut down the same way: its list read off its own field, Messenger's own sort when its flag is on, and
 * the sheet's builder made where both ways meet. The list is read off the field again once the sheet is shown. p0 is v19.
 */
private val MORE_BODY = """
    invoke-static {}, LX/1vK;->A00()Z
    move-result v17
    move-object/from16 v7, v19
    iget-object v9, v7, $MORE_LIST
    if-eqz v17, :build
    invoke-static {}, $IMMUTABLE_LIST->builder()$LIST_BUILDER
    move-result-object v1
    new-instance v0, Ljava/util/ArrayList;
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
    invoke-virtual {v1, v0}, $ADD_ALL
    invoke-static {v1}, $BUILD
    move-result-object v9
    :build
    new-instance v1, $SHEET_BUILDER
    invoke-direct {v1}, $SHEET_BUILDER-><init>()V
    const-string v0, "$MORE_SHEET_TAG"
    iget-object v0, v7, $MORE_LIST
    return-void
""".trimIndent()

/** 587's real More sheet is also save_voice_menu's: the same method makes MenuDialogParams with that builder. */
private val SHARED_SHEET_BODY = """
    move-object/from16 v4, v24
    invoke-static {}, LX/1vK;->A00()Z
    move-result v17
    move-object/from16 v7, v19
    iget-object v9, v7, $MORE_LIST
    if-eqz v17, :build
    invoke-static {}, $IMMUTABLE_LIST->builder()$LIST_BUILDER
    move-result-object v1
    new-instance v0, Ljava/util/ArrayList;
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
    invoke-virtual {v1, v0}, $ADD_ALL
    invoke-static {v1}, $BUILD
    move-result-object v9
    :build
    new-instance v1, $SHEET_BUILDER
    invoke-direct {v1}, $SHEET_BUILDER-><init>()V
    new-instance v0, $MENU_PARAMS
    invoke-direct {v0, v1}, $MENU_PARAMS-><init>($SHEET_BUILDER)V
    const-string v0, "$MORE_SHEET_TAG"
    return-void
""".trimIndent()

private fun barMethod(body: String = BAR_BODY, id: String = ACTIONS_BAR, flags: Int = AccessFlags.PUBLIC.value) = fixtureMethod(id, body, 10, flags)
private fun moreMethod(body: String = MORE_BODY, id: String = ACTIONS_MORE, flags: Int = AccessFlags.PUBLIC.value, registers: Int = 25) = fixtureMethod(id, body, registers, flags)
private fun barClass(method: Method = barMethod()) = fixtureClass(BAR_OWNER, listOf(method))
private fun moreClass(method: Method = moreMethod()) = fixtureClass(MORE_OWNER, listOf(method))

/** Both hooks, each in its own class. */
internal fun messageActionsFixture(): List<MutableClass> = listOf(barClass(), moreClass())

private fun Method.code(): List<Instruction> = implementation!!.instructions.toList()
private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString()
private fun Instruction.arguments() = (this as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount) }
private fun Instruction.target() = (this as OneRegisterInstruction).registerA

class MessageActionsTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
        saveVoiceMenuRecipe = null
    }

    private fun found(classes: List<MutableClass>, key: String) = findControls(classes).getValue(key).map { it.hookId() }.toSet()

    private fun changed(body: String, old: String, new: String): String {
        val replaced = body.replace(old, new)
        assertTrue(replaced != body, "A lookalike that changes nothing proves nothing: $old")
        return replaced
    }

    @Test fun bothHooksAreFoundByTheirShape() {
        assertEquals(setOf(ACTIONS_BAR), found(messageActionsFixture(), MESSAGE_ACTIONS))
        assertEquals(setOf(ACTIONS_MORE), found(messageActionsFixture(), MESSAGE_ACTIONS_MORE))
        validateControls(findControls(messageActionsFixture()), setOf(MESSAGE_ACTIONS, MESSAGE_ACTIONS_MORE))
    }

    @Test fun aSentFlagAskedOfTheParameterOrACopyOfACopyStillCounts() {
        val direct = changed(BAR_BODY, "invoke-interface {v2}, $ROW_CALL", "invoke-interface {v8}, $ROW_CALL")
        val twice = changed(BAR_BODY, "move-object v2, v8\n", "move-object v6, v8\nmove-object v2, v6\n")
        for (body in listOf(direct, twice)) assertEquals(setOf(ACTIONS_BAR), found(listOf(barClass(barMethod(body)), moreClass()), MESSAGE_ACTIONS))
    }

    /** 588 asks for the row once and only asks it for the flag a few instructions on, along the same straight path. */
    @Test fun a588RowAskedForItsFlagFurtherOnStillCounts() {
        val ask = "move-result-object v3\ninvoke-interface {v3}, $SENT_CALL"
        val later = changed(BAR_BODY, ask, "move-result-object v3\nconst/4 v4, 0x1\nif-eqz v4, :on\n:on\ninvoke-static {v3}, LX/Other;->use($ACTION_ROW)V\n" +
            "invoke-interface {v3}, $SENT_CALL")
        val classes = listOf(barClass(barMethod(later)), moreClass())
        assertEquals(setOf(ACTIONS_BAR), found(classes, MESSAGE_ACTIONS))
        validateControls(findControls(classes), setOf(MESSAGE_ACTIONS))

        val cases = mapOf(
            "a row written over before its flag" to changed(BAR_BODY, ask, "move-result-object v3\nconst/4 v3, 0x0\ninvoke-interface {v3}, $SENT_CALL"),
            "a flag asked past a jump" to changed(BAR_BODY, ask, "move-result-object v3\ngoto :ask\n:ask\ninvoke-interface {v3}, $SENT_CALL"),
        )
        for ((case, body) in cases) {
            val refused = listOf(barClass(barMethod(body)), moreClass())
            assertEquals(emptySet(), found(refused, MESSAGE_ACTIONS), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(refused), setOf(MESSAGE_ACTIONS)) }
        }
    }

    @Test fun lookalikesAreNotTheActionBuilder() {
        val cases = mapOf(
            "no menuItems" to changed(BAR_BODY, "\"$MESSAGE_ACTIONS_MARK\"", "\"items\""),
            "a list it never measures" to changed(BAR_BODY, "invoke-virtual {v1}, $LIST_SIZE", "invoke-virtual {v1}, Ljava/util/AbstractCollection;->isEmpty()Z"),
            "two copies measured right away" to changed(BAR_BODY, "move-result-object v6\n", "move-result-object v6\ninvoke-virtual {v6}, $LIST_SIZE\n"),
            "a size compared the other way" to changed(BAR_BODY, "if-le v0, v2, :fits", "if-ge v0, v2, :fits"),
            "a row count kept in the list's register" to changed(BAR_BODY, "if-le v0, v2, :fits", "if-le v0, v1, :fits"),
            "a compare that doesn't start from the size" to changed(BAR_BODY, "if-le v0, v2, :fits", "if-le v2, v0, :fits"),
            "a size read into the list's register" to changed(BAR_BODY, "move-result v0\nif-le v0, v2", "move-result v1\nif-le v1, v2"),
            "a held message written over" to "const/4 v8, 0x0\n$BAR_BODY",
            "a flag read off something else" to changed(BAR_BODY, "move-object v2, v8\n", "move-object v2, v7\n"),
            "a flag that isn't a boolean" to changed(BAR_BODY, SENT_CALL, "$ACTION_ROW->DLO()I"),
            "a row getter some other type declares" to changed(BAR_BODY, ROW_CALL, "LX/D4v;->BK8()$ACTION_ROW"),
            "a flag some other type than the row declares" to changed(BAR_BODY, SENT_CALL, "LX/5pw;->DLO()Z"),
            "a flag asked of something but the row" to changed(BAR_BODY, "invoke-interface {v3}, $SENT_CALL", "invoke-interface {v2}, $SENT_CALL"),
            "two different flags" to changed(BAR_BODY, "move-result v4\n", "move-result v4\ninvoke-interface {v8}, $HELD->BK9()$ACTION_ROW\n" +
                "move-result-object v3\ninvoke-interface {v3}, $ACTION_ROW->DLP()Z\nmove-result v4\n"),
            "a size measured with no compare after" to changed(BAR_BODY, "if-le v0, v2, :fits\nconst/4 v6, 0x0\n:fits\n", ""),
        )
        for ((case, body) in cases) {
            val classes = listOf(barClass(barMethod(body)), moreClass())
            assertEquals(emptySet(), found(classes, MESSAGE_ACTIONS), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(MESSAGE_ACTIONS)) }
        }
        val static = listOf(barClass(barMethod(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)), moreClass())
        assertEquals(emptySet(), found(static, MESSAGE_ACTIONS), "a static builder")
        val noMap = listOf(barClass(barMethod(id = ACTIONS_BAR.replace("Ljava/util/EnumMap;", "Ljava/util/HashMap;"))), moreClass())
        assertEquals(emptySet(), found(noMap, MESSAGE_ACTIONS), "no EnumMap")
    }

    @Test fun lookalikesAreNotTheMoreSheet() {
        val cases = mapOf(
            "another tag" to changed(MORE_BODY, MORE_SHEET_TAG, "OTHER_TAG"),
            "lists read off two fields" to changed(MORE_BODY, "iget-object v0, v7, $MORE_LIST", "iget-object v0, v7, $MORE_OWNER->A05:$IMMUTABLE_LIST"),
            "no test right after the read" to changed(MORE_BODY, "iget-object v9, v7, $MORE_LIST\n", "iget-object v9, v7, $MORE_LIST\nnop\n"),
            "a sort that isn't skipped by a test" to changed(MORE_BODY, "if-eqz v17, :build", "if-gez v17, :build"),
            "a jump onto the sheet's branch" to changed(MORE_BODY, "iget-object v9, v7, $MORE_LIST\nif-eqz v17, :build",
                "iget-object v9, v7, $MORE_LIST\n:again\nif-eqz v17, :build").replace("return-void", "return-void\ngoto :again"),
            "the sorted list in another register" to changed(MORE_BODY, "invoke-static {v1}, $BUILD\nmove-result-object v9", "invoke-static {v1}, $BUILD\nmove-result-object v3"),
            "a build that takes something else along" to changed(MORE_BODY, "invoke-static {v1}, $BUILD", "invoke-static {v1, v0}, ${BUILD_WITH_REST.replace("Ljava/lang/Iterable;", "Ljava/lang/Object;")}"),
            "a build that takes the rest first" to changed(MORE_BODY, "invoke-static {v1}, $BUILD", "invoke-static {v0, v1}, LX/3BL;->A01(Ljava/lang/Iterable;$LIST_BUILDER)$IMMUTABLE_LIST"),
            "a sorted list made some other way" to changed(MORE_BODY, "invoke-static {v1}, $BUILD", "invoke-static {v1, v0}, $IMMUTABLE_LIST->of(Ljava/lang/Object;Ljava/lang/Object;)$IMMUTABLE_LIST"),
            "the sheet written over before the builder" to changed(MORE_BODY, "invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V\n", "invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V\nconst/4 v7, 0x0\n"),
            "a second way into the builder" to changed(MORE_BODY, "if-eqz v17, :build\n", "if-eqz v17, :build\nif-nez v9, :build\n"),
            "the builder made in the list's register" to changed(MORE_BODY, "new-instance v1, $SHEET_BUILDER\ninvoke-direct {v1}", "new-instance v9, $SHEET_BUILDER\ninvoke-direct {v9}"),
            "no builder where both ways meet" to changed(MORE_BODY, ":build\nnew-instance v1, $SHEET_BUILDER", ":build\nconst/4 v1, 0x0\nnew-instance v1, $SHEET_BUILDER"),
        )
        for ((case, body) in cases) {
            val classes = listOf(barClass(), moreClass(moreMethod(body)))
            assertEquals(emptySet(), found(classes, MESSAGE_ACTIONS_MORE), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(MESSAGE_ACTIONS_MORE)) }
        }
        val static = listOf(barClass(), moreClass(moreMethod(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)))
        assertEquals(emptySet(), found(static, MESSAGE_ACTIONS_MORE), "a static sheet")
        val foreign = listOf(barClass(), fixtureClass("LX/63q;", listOf(moreMethod(id = ACTIONS_MORE.replace(MORE_OWNER, "LX/63q;")))))
        assertEquals(emptySet(), found(foreign, MESSAGE_ACTIONS_MORE), "a list read off another class's field")
        // 588's sheet took four parameters, with no HeterogeneousMap before the held message.
        val four = listOf(barClass(), moreClass(moreMethod(id = ACTIONS_MORE.replace(DRAWER_METADATA, ""), registers = 24)))
        assertEquals(emptySet(), found(four, MESSAGE_ACTIONS_MORE), "a four-parameter sheet")
        val otherMap = listOf(barClass(), moreClass(moreMethod(id = ACTIONS_MORE.replace(DRAWER_METADATA, "Ljava/util/Map;"))))
        assertEquals(emptySet(), found(otherMap, MESSAGE_ACTIONS_MORE), "a plain Map fourth")
    }

    @Test fun twoOfEitherAreTooManyToTrust() {
        val bar = fixtureClass("LX/5TI;", listOf(barMethod(id = ACTIONS_BAR.replace(BAR_OWNER, "LX/5TI;"))))
        assertEquals(emptySet(), found(messageActionsFixture() + bar, MESSAGE_ACTIONS))
        val other = "LX/63q;"
        val more = fixtureClass(other, listOf(moreMethod(MORE_BODY.replace(MORE_OWNER, other), ACTIONS_MORE.replace(MORE_OWNER, other))))
        assertEquals(emptySet(), found(messageActionsFixture() + more, MESSAGE_ACTIONS_MORE))
    }

    @Test fun theFullListPassesTheExtensionOnEveryWayIntoTheCut() {
        val method = barMethod()
        val before = method.code()
        val at = before.indexOfFirst { it.reference() == LIST_SIZE }
        injectControl(MESSAGE_ACTIONS, mapOf(MESSAGE_ACTIONS to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 12, code.size)

        assertEquals(Opcode.MOVE_OBJECT_FROM16, code[at].opcode)
        assertEquals(0, code[at].target(), "The size's result register holds nothing yet")
        assertEquals(8, (code[at] as TwoRegisterInstruction).registerB, "The held message")
        assertEquals(MESSAGE_ACTIONS_HOLD, code[at + 1].reference())
        assertEquals(listOf(0), code[at + 1].arguments(), "The held message, for the rows only More gets")
        assertEquals(ROW_CALL, code[at + 2].reference())
        assertEquals(listOf(0), code[at + 2].arguments())
        assertEquals(Opcode.MOVE_RESULT_OBJECT, code[at + 3].opcode)
        assertEquals(0, code[at + 3].target())
        assertEquals(SENT_CALL, code[at + 4].reference())
        assertEquals(listOf(0), code[at + 4].arguments())
        assertEquals(Opcode.MOVE_RESULT, code[at + 5].opcode)
        assertEquals(0, code[at + 5].target())
        assertEquals(MESSAGE_ACTIONS_ARRANGE, code[at + 6].reference())
        assertEquals(listOf(1, 0, 2), code[at + 6].arguments(), "The list, the side and how many fit in the row")
        assertEquals(1, code[at + 7].target())
        assertEquals(COPY, code[at + 8].reference())
        assertEquals(listOf(1), code[at + 8].arguments(), "Messenger reads it back as an ImmutableList")
        assertEquals(1, code[at + 9].target())
        assertEquals(MESSAGE_ACTIONS_WIDTH, code[at + 10].reference())
        assertEquals(listOf(1, 2), code[at + 10].arguments(), "The list as Messenger will cut it, and its own count")
        assertEquals(Opcode.MOVE_RESULT, code[at + 11].opcode)
        assertEquals(2, code[at + 11].target(), "The count the size is compared against")
        assertEquals(Opcode.INVOKE_VIRTUAL, code[at + 12].opcode)
        assertEquals(LIST_SIZE, code[at + 12].reference())
        assertEquals(listOf(1), code[at + 12].arguments())
        assertEquals(Opcode.MOVE_RESULT, code[at + 13].opcode)
        // The branch from the sent side joins at the hook, not past it.
        assertEquals(at, code.branchTarget(code.indexOfLast { it.opcode == Opcode.GOTO }))
        // Everything else is Messenger's own code, unchanged, the size call included.
        assertEquals(before.map { it.opcode }, code.filterIndexed { i, _ -> i !in at..at + 11 }.map { it.opcode })
    }

    @Test fun aSizeAskedThroughTheListInterfaceIsAskedTheSameWay() {
        val size = "Ljava/util/List;->size()I"
        val method = barMethod(changed(BAR_BODY, "invoke-virtual {v1}, $LIST_SIZE", "invoke-interface {v1}, $size"))
        val at = method.code().indexOfFirst { it.reference() == size }
        injectControl(MESSAGE_ACTIONS, mapOf(MESSAGE_ACTIONS to listOf(method)))
        val code = method.code()
        assertEquals(Opcode.INVOKE_INTERFACE, code[at + 12].opcode)
        assertEquals(size, code[at + 12].reference())
    }

    @Test fun theSheetKeepsTheOrderOnlyWhenMessengerSortsIt() {
        val method = moreMethod()
        val before = method.code()
        val read = before.indexOfFirst { it.opcode == Opcode.IGET_OBJECT }
        val made = before.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.reference() == SHEET_BUILDER }
        injectControl(MESSAGE_ACTIONS_MORE, mapOf(MESSAGE_ACTIONS_MORE to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 9, code.size)
        // The list just read loses any copies added to keep More, before either way on.
        assertEquals(MESSAGE_ACTIONS_SHEET, code[read + 1].reference())
        assertEquals(listOf(9), code[read + 1].arguments())
        assertEquals(9, code[read + 2].target())
        assertEquals(COPY, code[read + 3].reference())
        assertEquals(9, code[read + 4].target())
        assertEquals(Opcode.IF_EQZ, code[read + 5].opcode)
        val at = made + 4
        assertEquals(Opcode.IGET_OBJECT, code[at].opcode)
        assertEquals(1, code[at].target(), "The builder's register, free until it's made")
        assertEquals(7, (code[at] as TwoRegisterInstruction).registerB, "The sheet, still where its list was read through")
        assertEquals(MORE_LIST, code[at].reference(), "The list the sheet was handed")
        assertEquals(MESSAGE_ACTIONS_REORDER, code[at + 1].reference())
        assertEquals(listOf(9, 1), code[at + 1].arguments(), "Messenger's sorted list and the handed one")
        assertEquals(9, code[at + 2].target())
        assertEquals(COPY, code[at + 3].reference())
        assertEquals(9, code[at + 4].target())
        assertEquals(Opcode.NEW_INSTANCE, code[at + 5].opcode)
        val skip = code.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        assertEquals(at + 5, code.branchTarget(skip), "Without the sort the handed list is already in order")
        assertEquals(before.map { it.opcode }, code.filterIndexed { i, _ -> i !in read + 1..read + 4 && i !in at until at + 5 }.map { it.opcode })
    }

    @Test fun anArmv7SheetWhoseBuildTakesTheLastItemsIsHookedTheSameWay() {
        val body = changed(MORE_BODY, "invoke-virtual {v1, v0}, $ADD_ALL\ninvoke-static {v1}, $BUILD\n", "invoke-static {v1, v0}, $BUILD_WITH_REST\n")
        val classes = listOf(barClass(), moreClass(moreMethod(body)))
        assertEquals(setOf(ACTIONS_MORE), found(classes, MESSAGE_ACTIONS_MORE))
        validateControls(findControls(classes), setOf(MESSAGE_ACTIONS_MORE))
        val method = moreMethod(body)
        val before = method.code()
        val read = before.indexOfFirst { it.opcode == Opcode.IGET_OBJECT }
        val made = before.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.reference() == SHEET_BUILDER }
        injectControl(MESSAGE_ACTIONS_MORE, mapOf(MESSAGE_ACTIONS_MORE to listOf(method)))
        val code = method.code()
        assertEquals(before.take(read + 1), code.take(read + 1))
        assertEquals(MESSAGE_ACTIONS_SHEET, code[read + 1].reference())
        assertEquals(before.subList(read + 1, made), code.subList(read + 5, made + 4))
        val at = made + 4
        assertEquals(before.drop(made), code.drop(at + 5))
        assertEquals(MORE_LIST, code[at].reference())
        assertEquals(listOf(9, 1), code[at + 1].arguments(), "Messenger's sorted list and the handed one")
        assertEquals(at + 5, code.branchTarget(code.indexOfFirst { it.opcode == Opcode.IF_EQZ }))
    }

    @Test fun theSharedSheetTakesBothHooksInEitherOrder() {
        for (first in listOf(MESSAGE_ACTIONS_MORE, SAVE_VOICE_MENU)) {
            val method = fixtureMethod(ACTIONS_MORE, SHARED_SHEET_BODY, 25)
            val before = method.code()
            for (key in if (first == SAVE_VOICE_MENU) listOf(SAVE_VOICE_MENU, MESSAGE_ACTIONS_MORE) else listOf(MESSAGE_ACTIONS_MORE, SAVE_VOICE_MENU))
                injectControl(key, mapOf(key to listOf(method)))
            val code = method.code()
            assertEquals(before.size + 10, code.size, first)
            val read = code.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.reference() == MORE_LIST }
            assertEquals(MESSAGE_ACTIONS_SHEET, code[read + 1].reference(), first)
            val reorder = code.indexOfFirst { it.reference() == MESSAGE_ACTIONS_REORDER }
            val made = code.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.reference() == SHEET_BUILDER }
            val row = code.indexOfFirst { it.reference() == SAVE_VOICE_MENU_SHEET_ROW }
            assertEquals(made - 4, reorder, first)
            assertEquals(made + 2, row, first)
            assertEquals(listOf(1, 4), code[row].arguments(), "$first: the builder and the copy of the hold")
            assertEquals(made, code.branchTarget(code.indexOfFirst { it.opcode == Opcode.IF_EQZ }), first)
        }
    }

    @Test fun anUnusableMethodRefusesTheSwitchBeforeAnyEdit() {
        val cases = mapOf(
            MESSAGE_ACTIONS to barMethod(BAR_BODY.replace("\"$MESSAGE_ACTIONS_MARK\"", "\"items\"")),
            MESSAGE_ACTIONS_MORE to moreMethod(MORE_BODY.replace(MORE_SHEET_TAG, "OTHER_TAG")),
        )
        for ((key, bad) in cases) {
            val before = bad.code()
            assertFailsWith<PatchException>(key) { injectControl(key, mapOf(key to listOf(bad))) }
            assertEquals(before, bad.code(), key)
        }
        // The builder's own method for the sheet's key, and the other way round, are refused too.
        assertFailsWith<PatchException> { injectControl(MESSAGE_ACTIONS_MORE, mapOf(MESSAGE_ACTIONS_MORE to listOf(barMethod()))) }
        assertFailsWith<PatchException> { injectControl(MESSAGE_ACTIONS, mapOf(MESSAGE_ACTIONS to listOf(moreMethod()))) }
    }

    @Tag("native") @Test fun everySupportedBuildReadsBothHooks() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            val bar = findMessageActions(classes)
            val more = findMessageActionsMore(classes)
            assertEquals(activeProfile.hooks.getValue(MESSAGE_ACTIONS), bar.map { it.hookId() }.toSet(), code)
            assertEquals(activeProfile.hooks.getValue(MESSAGE_ACTIONS_MORE), more.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(MESSAGE_ACTIONS to bar, MESSAGE_ACTIONS_MORE to more), setOf(MESSAGE_ACTIONS, MESSAGE_ACTIONS_MORE))
            for (site in bar) MutableMethod(site).injectMessageActions()
            // The real sheet is save_voice_menu's too, so both go in, in both orders. 590 looks Save video's tag up in a
            // Redex string table, which findControls reads before the finders run.
            activeStringTables = redexStringTables(classes)
            val sheets = findSaveVoiceMenu(classes)
            assertNotNull(saveVoiceMenuRecipe, code)
            val shared = sheets.single { it.hookId() == more.single().hookId() }
            MutableMethod(shared).apply { injectMessageActionsMore(); injectSaveVoiceMenu() }
            MutableMethod(shared).apply { injectSaveVoiceMenu(); injectMessageActionsMore() }
        }
    }
}
