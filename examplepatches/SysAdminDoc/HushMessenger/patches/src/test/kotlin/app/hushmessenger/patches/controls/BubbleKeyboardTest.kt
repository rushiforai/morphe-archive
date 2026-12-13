package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

private const val KEYBOARD_HOST = "LX/SoftInput;"
internal const val SYNTHETIC_BUBBLE_KEYBOARD = "$KEYBOARD_HOST->A01(Landroid/view/View;${KEYBOARD_HOST}IZ)V"
private const val KEYBOARD_START = "$KEYBOARD_HOST->A03(Landroid/content/Context;)V"
private const val KEYBOARD_CALL = "Lapp/hushmessenger/extension/BubbleKeyboard;->screenHeight(ILandroid/view/View;Landroid/graphics/Rect;)I"
private const val KEYBOARD_HEIGHT = "invoke-static {v0}, $KEYBOARD_HOST->A00(Landroid/content/Context;)I"
private const val KEYBOARD_TOP = "iget v1, v3, Landroid/graphics/Rect;->top:I"
private const val KEYBOARD_WAIT = "if-eqz v8, :done"

/** 588's measure step (5m0.A01 on arm64, nine registers, so p0 is v5) as it reads, labels for its offsets. */
private val KEYBOARD_BODY = """
    invoke-virtual {v5}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
    move-result-object v2
    invoke-virtual {v2}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
    move-result-object v0
    iget v1, v0, Landroid/content/res/Configuration;->orientation:I
    iget v0, v6, $KEYBOARD_HOST->A06:I
    if-eq v1, v0, :measured
    iput v1, v6, $KEYBOARD_HOST->A06:I
    invoke-static {v5}, LX/18l;->A08(Landroid/view/View;)Landroid/content/Context;
    move-result-object v1
    const v0, 0x7f070015
    invoke-virtual {v2, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I
    move-result v0
    invoke-static {v1}, $KEYBOARD_HOST->A00(Landroid/content/Context;)I
    iput v0, v6, $KEYBOARD_HOST->A00:I
    :measured
    invoke-static {v7}, Landroid/view/View${'$'}MeasureSpec;->getSize(I)I
    move-result v4
    iget v0, v6, $KEYBOARD_HOST->A05:I
    if-ne v4, v0, :frame
    iget-boolean v0, v6, $KEYBOARD_HOST->A07:Z
    if-nez v0, :frame
    $KEYBOARD_WAIT
    :frame
    sget-object v3, $KEYBOARD_HOST->A09:Landroid/graphics/Rect;
    invoke-virtual {v5, v3}, Landroid/view/View;->getWindowVisibleDisplayFrame(Landroid/graphics/Rect;)V
    iget v0, v3, Landroid/graphics/Rect;->bottom:I
    const/4 v2, 0x0
    if-lez v0, :none
    iput v4, v6, $KEYBOARD_HOST->A05:I
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I
    move-result v1
    const/4 v0, 0x0
    if-le v4, v1, :taller
    const/4 v0, 0x1
    :taller
    iput-boolean v0, v6, $KEYBOARD_HOST->A07:Z
    invoke-virtual {v5}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    invoke-static {v0}, LX/csz;->A0a(Ljava/lang/Object;)V
    $KEYBOARD_HEIGHT
    move-result v0
    $KEYBOARD_TOP
    add-int/2addr v1, v0
    iget v0, v3, Landroid/graphics/Rect;->bottom:I
    sub-int/2addr v1, v0
    iget v0, v6, $KEYBOARD_HOST->A08:I
    if-le v1, v0, :shown
    const/4 v2, 0x1
    :shown
    iput-boolean v2, v6, $KEYBOARD_HOST->A04:Z
    if-eqz v2, :done
    iput v1, v6, $KEYBOARD_HOST->A00:I
    :done
    return-void
    :none
    iput-boolean v2, v6, $KEYBOARD_HOST->A04:Z
    return-void
""".trimIndent()

/** Where the detector starts its thread, the name that marks the class. */
private val KEYBOARD_START_BODY = """
    const-string v0, "SoftInputDetectorNoDi"
    return-void
""".trimIndent()

/** Index 39 in 588, the top read the hook goes in before. */
private const val KEYBOARD_AT = 39

private fun measureStep(body: String = KEYBOARD_BODY, id: String = SYNTHETIC_BUBBLE_KEYBOARD,
    flags: Int = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value) = fixtureMethod(id, body, 9, flags)

/** The measure step on the class that names the detector's thread, as in 588. */
internal fun bubbleKeyboardFixture(step: MutableMethod = measureStep(), thread: Boolean = true): List<MutableClass> =
    listOf(fixtureClass(KEYBOARD_HOST, listOf(step, fixtureMethod(KEYBOARD_START,
        if (thread) KEYBOARD_START_BODY else KEYBOARD_START_BODY.replace("SoftInputDetectorNoDi", "SoftInputDetector"), 2,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value))))

private fun MutableMethod.keyboardCode() = implementation!!.instructions.toList()

private fun List<Instruction>.keyboardBranches() = indices
    .filter { this[it] is BuilderOffsetInstruction }
    .associateWith { (this[it] as BuilderOffsetInstruction).target.location.index }

private fun List<Instruction>.keyboardNoNops() = filter { it.opcode != Opcode.NOP }

/**
 * Two instructions went in before the top read: the extension's call with the height, the view and the rect the frame
 * call used, and the height read back into its own register. Every stock instruction and branch is kept, two on past it.
 */
private fun assertKeyboardHook(method: MutableMethod, before: List<Instruction>, beforeBranches: Map<Int, Int>, label: String) {
    val at = before.indexOfFirst { it.opcode == Opcode.IGET && (it as ReferenceInstruction).reference.toString() == "Landroid/graphics/Rect;->top:I" }
    val height = (before[at - 1] as OneRegisterInstruction).registerA
    val frame = before.first { (it as? ReferenceInstruction)?.reference?.toString() == "Landroid/view/View;->getWindowVisibleDisplayFrame(Landroid/graphics/Rect;)V" }
        as FiveRegisterInstruction
    val after = method.keyboardCode()
    assertEquals(before.keyboardNoNops().size + 2, after.keyboardNoNops().size, label)
    val call = after[at] as FiveRegisterInstruction
    assertEquals(Opcode.INVOKE_STATIC, call.opcode, label)
    assertEquals(KEYBOARD_CALL, (call as ReferenceInstruction).reference.toString(), label)
    assertEquals(listOf(height, frame.registerC, frame.registerD), listOf(call.registerC, call.registerD, call.registerE), label)
    assertEquals(3, call.registerCount, label)
    assertEquals(Opcode.MOVE_RESULT, after[at + 1].opcode, label)
    assertEquals(height, (after[at + 1] as OneRegisterInstruction).registerA, label)
    assertSame(before[at], after[at + 2], "$label: the top read follows")
    assertStockKept(before.keyboardNoNops(), after.filterIndexed { i, _ -> i != at && i != at + 1 }.keyboardNoNops(), label)
    fun shifted(index: Int) = if (index >= at) index + 2 else index
    assertEquals(beforeBranches.map { (from, to) -> shifted(from) to shifted(to) }.toMap(), after.keyboardBranches(), "$label: stock branches")
}

class BubbleKeyboardTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theFinderAndItsMirrorTakeTheMeasureStep() {
        assertEquals(listOf(SYNTHETIC_BUBBLE_KEYBOARD), findBubbleKeyboard(bubbleKeyboardFixture()).map { it.hookId() })
        val mirrored = mirroredControls(bubbleKeyboardFixture())
        assertEquals(listOf(SYNTHETIC_BUBBLE_KEYBOARD), mirrored.getValue(BUBBLE_KEYBOARD).map { it.hookId() })
        validateControls(mirrored, setOf(BUBBLE_KEYBOARD))
    }

    @Test fun theHeightGoesThroughTheExtensionBeforeTheSum() {
        val step = measureStep()
        val before = step.keyboardCode()
        assertEquals(52, before.size)
        assertEquals(KEYBOARD_AT, step.bubbleKeyboardSite()!!.at)
        val branches = before.keyboardBranches()
        step.injectBubbleKeyboard()
        assertKeyboardHook(step, before, branches, "fixture")
    }

    @Test fun aMethodOfAnotherShapeIsNotTheMeasureStep() {
        fun changed(from: String, to: String): String {
            assertEquals(1, KEYBOARD_BODY.split(from).size - 1, from)
            return KEYBOARD_BODY.replace(from, to)
        }
        val cases = listOf(
            "an instance method" to bubbleKeyboardFixture(measureStep(flags = AccessFlags.PUBLIC.value)),
            "another class's detector" to bubbleKeyboardFixture(measureStep(id = "$KEYBOARD_HOST->A01(Landroid/view/View;LX/Other;IZ)V")),
            "no detector thread" to bubbleKeyboardFixture(thread = false),
            "the height read elsewhere" to bubbleKeyboardFixture(measureStep(changed(KEYBOARD_HEIGHT, "invoke-static {v0}, LX/Other;->A00(Landroid/content/Context;)I"))),
            "the sum on another rect" to bubbleKeyboardFixture(measureStep(changed(KEYBOARD_TOP, "iget v1, v2, Landroid/graphics/Rect;->top:I"))),
            "the height not summed straight away" to bubbleKeyboardFixture(measureStep(changed(KEYBOARD_TOP, "nop\n$KEYBOARD_TOP"))),
            "the view written before the sum" to bubbleKeyboardFixture(measureStep(changed(KEYBOARD_HEIGHT, "const/4 v5, 0x0\n$KEYBOARD_HEIGHT"))),
            "a branch onto the top read" to bubbleKeyboardFixture(measureStep(changed(KEYBOARD_TOP, ":top\n$KEYBOARD_TOP").replace(KEYBOARD_WAIT, "if-eqz v8, :top"))),
        )
        for ((case, classes) in cases) {
            assertEquals(emptyList(), findBubbleKeyboard(classes).map { it.hookId() }, case)
            assertEquals(emptyList(), mirroredControls(classes).getValue(BUBBLE_KEYBOARD), case)
        }
        val wrong = measureStep(changed(KEYBOARD_TOP, "nop\n$KEYBOARD_TOP"))
        val before = wrong.keyboardCode()
        assertFailsWith<PatchException> { wrong.injectBubbleKeyboard() }
        assertEquals(before, wrong.keyboardCode())
    }

    @Test fun everySupportedBuildGetsTheHookOnItsOneMeasureStep() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            val hooks = findBubbleKeyboard(classes)
            assertEquals(1, hooks.size, code)
            assertEquals(activeProfile.hooks.getValue(BUBBLE_KEYBOARD), hooks.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(BUBBLE_KEYBOARD to hooks), setOf(BUBBLE_KEYBOARD))
            val step = MutableMethod(hooks.single())
            val before = step.keyboardCode()
            // The hook lands on the stock read of the frame's top, right after the screen height comes back. 590's Kotlin
            // null check on the context moves it one instruction down from 588's.
            val top = before.indices.single { (before[it] as? ReferenceInstruction)?.reference?.toString() == "Landroid/graphics/Rect;->top:I" }
            assertEquals(top, step.bubbleKeyboardSite()!!.at, code)
            val branches = before.keyboardBranches()
            step.injectBubbleKeyboard()
            assertKeyboardHook(step, before, branches, code)
        }
    }
}
