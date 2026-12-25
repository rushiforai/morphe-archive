package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag

private const val HOLDER = "LX/BcHolder;"
private const val TRACER = "LX/BcTrace;"
internal const val SYNTHETIC_BUBBLE_CORNERS = "$HOLDER-><init>()V"
private const val CONSTRUCTOR = 0x10001

/** 591's holder constructor (LX/BmN): the small radius first, then the big one, with a branch onto its return. */
private val HOLDER_BODY = """
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    sget-object v2, LX/App;->A00:Landroid/app/Application;
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
    move-result-object v1
    const v0, 0x7f1a000a
    invoke-virtual {v1, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I
    move-result v0
    iput v0, p0, $HOLDER->A01:I
    if-eqz v2, :end
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
    move-result-object v1
    const/high16 v0, 0x7f1a0000
    invoke-virtual {v1, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I
    move-result v0
    iput v0, p0, $HOLDER->A00:I
    :end
    return-void
""".trimIndent()

/** The renderer's corner lookup as 591 traces it, asking the holder's picker. */
private val TRACER_BODY = """
    const-string v1, "$BUBBLE_CORNERS_TRACE"
    const/4 v4, 0x1
    invoke-virtual/range {v0 .. v7}, $HOLDER->A00(LX/BcBubble;LX/BcSide;ZZZZZ)LX/BcCorners;
    move-result-object v1
    return-object v1
""".trimIndent()

private fun holder(body: String = HOLDER_BODY, registers: Int = 4) = fixtureMethod(SYNTHETIC_BUBBLE_CORNERS, body, registers, CONSTRUCTOR)

internal fun bubbleCornersFixture(method: MutableMethod = holder(), tracer: String = TRACER_BODY): List<MutableClass> = listOf(
    fixtureClass(HOLDER, listOf(method)),
    fixtureClass(TRACER, listOf(fixtureMethod("$TRACER->A00(LX/BcBubble;LX/BcSide;Z)LX/BcCorners;", tracer, 12))),
)

private fun MutableMethod.code(): List<Instruction> = implementation!!.instructions.toList()

/** Where each branch lands, by index, read before the hook goes in: dexlib2's targets move with the code. */
private fun MutableMethod.landings(): Map<Int, Int> = code().withIndex()
    .mapNotNull { (at, instruction) -> (instruction as? BuilderOffsetInstruction)?.let { at to it.target.location.index } }.toMap()

private fun String.swapOnce(old: String, new: String): String {
    assertEquals(1, split(old).size - 1, "\"$old\" in the fixture")
    return replace(old, new)
}

/**
 * Both radii go through the extension right before the return, each beside the other, a branch onto the return now lands
 * on the hook, and the stock body is untouched.
 */
private fun assertCornersHook(
    method: MutableMethod, before: List<Instruction>, landings: Map<Int, Int>, first: String, second: String, label: String,
) {
    val after = method.code()
    val end = before.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
    val self = method.implementation!!.registerCount - 1
    assertEquals(listOf(Opcode.IGET, Opcode.IGET, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT,
        Opcode.IPUT, Opcode.IPUT, Opcode.RETURN_VOID), after.drop(end).map { it.opcode }, label)
    assertEquals(listOf(first, second, BUBBLE_CORNERS_HELPER, BUBBLE_CORNERS_HELPER, first, second),
        listOf(0, 1, 2, 4, 6, 7).map { (after[end + it] as ReferenceInstruction).reference.toString() }, label)
    val ask = after[end + 2] as FiveRegisterInstruction
    val other = after[end + 4] as FiveRegisterInstruction
    assertEquals(listOf(0, 1, 1, 0), listOf(ask.registerC, ask.registerD, other.registerC, other.registerD), label)
    for (at in listOf(0, 1, 6, 7)) assertEquals(self, (after[end + at] as TwoRegisterInstruction).registerB, label)
    assertEquals(before.take(end).map { it.opcode }, after.take(end).map { it.opcode }, label)
    // A branch that went to the return now goes through the hook first; the rest land where they did.
    for ((at, landing) in landings) assertEquals(landing, (after[at] as BuilderOffsetInstruction).target.location.index, label)
}

class BubbleCornersTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun bothRadiiGoThroughTheExtensionBeforeTheHolderReturnsAndTheSecondSwitchFindsItInPlace() {
        val method = holder()
        assertEquals(listOf(SYNTHETIC_BUBBLE_CORNERS), findBubbleCorners(bubbleCornersFixture(method)).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_BUBBLE_CORNERS), findControls(bubbleCornersFixture()).getValue(BUBBLE_CORNERS).map { it.hookId() })
        val before = method.code()
        val landings = method.landings()
        assertEquals(mapOf(8 to before.indexOfFirst { it.opcode == Opcode.RETURN_VOID }), landings)
        injectControl("round_bubbles", mapOf(BUBBLE_CORNERS to listOf(method)))
        assertCornersHook(method, before, landings, "$HOLDER->A01:I", "$HOLDER->A00:I", "round")
        injectControl("square_bubbles", mapOf(BUBBLE_CORNERS to listOf(method)))
        assertCornersHook(method, before, landings, "$HOLDER->A01:I", "$HOLDER->A00:I", "square after round")
    }

    @Test fun aChangedHolderIsNotTakenAndOneWithoutRoomIsRefusedBeforeAnyEdit() {
        for ((case, fixture) in listOf(
            "a third radius" to bubbleCornersFixture(holder(HOLDER_BODY.swapOnce("\n:end\n", "\n" + """
                invoke-virtual {v1, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I
                move-result v0
                iput v0, p0, $HOLDER->A02:I
                :end
            """.trimIndent() + "\n"))),
            "one radius" to bubbleCornersFixture(holder(HOLDER_BODY.swapOnce("iput v0, p0, $HOLDER->A00:I\n", ""))),
            "the tracer asks a different picker too" to bubbleCornersFixture(tracer = TRACER_BODY.swapOnce("move-result-object v1\n",
                "move-result-object v1\ninvoke-virtual/range {v0 .. v7}, LX/BcOther;->A00(LX/BcBubble;LX/BcSide;ZZZZZ)LX/BcCorners;\nmove-result-object v1\n")),
        )) assertEquals(emptyList(), findBubbleCorners(fixture).map { it.hookId() }, case)
        val tight = holder(HOLDER_BODY.replace("v2", "v1"), registers = 3)
        val before = tight.code()
        assertFailsWith<PatchException> { injectControl("square_bubbles", mapOf(BUBBLE_CORNERS to listOf(tight))) }
        assertEquals(before, tight.code())
    }

    @Tag("native") @Test fun everySupportedBuildSendsTheBubbleRadiiThroughTheExtension() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val holders = findBubbleCorners(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(BUBBLE_CORNERS), holders.map { it.hookId() }.toSet(), code)
            val method = MutableMethod(holders.single())
            val radii = method.validateBubbleCorners()
            val before = method.code()
            val landings = method.landings()
            injectControl("round_bubbles", mapOf(BUBBLE_CORNERS to listOf(method)))
            assertCornersHook(method, before, landings, radii[0], radii[1], code)
        }
    }
}
