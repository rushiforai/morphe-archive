package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag

private const val PIECE = "LX/1Rh;"
private const val COMPONENT = "LX/1HM;"
private const val CONTEXT = "LX/2KW;"
private const val LIKE = "LX/9VR;"
private const val TIMED = "LX/9y9;"
private const val STICKER = "LX/Awu;"
private const val BUILDERS = "LX/9VQ;"
internal const val SYNTHETIC_QUICK_REACTION = "$LIKE->render($CONTEXT)$COMPONENT"
internal const val SYNTHETIC_QUICK_REACTION_TIMED = "$TIMED->render($CONTEXT)$COMPONENT"
internal const val SYNTHETIC_QUICK_REACTION_STICKER = "$STICKER->render($CONTEXT)$COMPONENT"

/** A piece's render cut down to its start the way 591 writes it: a null check on the context, then its own work. */
private val RENDER_BODY = """
    const/4 v1, 0x0
    invoke-static {p1, v1}, LX/Vka;->A17(Ljava/lang/Object;I)V
    iget-object v0, p1, LX/2KW;->A0E:LX/1Wa;
    return-object v1
""".trimIndent()

private fun render(id: String, body: String = RENDER_BODY) = fixtureMethod(id, body, 4)

private fun builder(name: String, type: String) = fixtureMethod("$BUILDERS->$name()$type", """
    new-instance v0, $type
    invoke-direct {v0}, $type-><init>()V
    return-object v0
""".trimIndent(), 1, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

/**
 * 591's quick reaction pieces: the like (its class starts the hold-to-grow animation), the timed like and a sticker, all
 * made by one class of static builders, which also has a helper that makes nothing. A composer asks a builder for one.
 */
internal fun quickReactionFixture(
    like: MutableMethod = render(SYNTHETIC_QUICK_REACTION),
    stickerElsewhere: Boolean = false,
    secondMark: Boolean = false,
): List<MutableClass> = listOf(
    fixtureClass(LIKE, listOf(like, fixtureMethod("$LIKE->A06($LIKE)V", """
        const-string v0, "$HOT_LIKE_MARK"
        return-void
    """.trimIndent(), 2, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)), superclass = PIECE),
    fixtureClass(TIMED, listOf(render(SYNTHETIC_QUICK_REACTION_TIMED)), superclass = PIECE),
    fixtureClass(STICKER, listOf(render(SYNTHETIC_QUICK_REACTION_STICKER)), superclass = PIECE),
    fixtureClass(BUILDERS, listOf(builder("A03", STICKER), builder("A04", LIKE), builder("A05", TIMED),
        fixtureMethod("$BUILDERS->A00()I", "const/4 v0, 0x1\nreturn v0", 1, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value))),
    fixtureClass("LX/9Uc;", listOf(fixtureMethod("LX/9Uc;->render($CONTEXT)$COMPONENT", """
        invoke-static {}, $BUILDERS->A04()$LIKE
        move-result-object v0
        return-object v0
    """.trimIndent(), 2)), superclass = PIECE),
) + listOfNotNull(
    if (stickerElsewhere) fixtureClass("LX/QrStray;", listOf(fixtureMethod("LX/QrStray;->A00()$STICKER",
        "new-instance v0, $STICKER\ninvoke-direct {v0}, $STICKER-><init>()V\nreturn-object v0", 1,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value))) else null,
    if (secondMark) fixtureClass("LX/QrMark;", listOf(fixtureMethod("LX/QrMark;->A00()V", "const-string v0, \"$HOT_LIKE_MARK\"\nreturn-void", 1))) else null,
)

private fun MutableMethod.code(): List<Instruction> = implementation!!.instructions.toList()

/** The question went in first, a yes renders nothing, and a no goes on to the first stock instruction, all of them kept. */
private fun assertQuickReactionHook(method: MutableMethod, before: List<Instruction>, label: String) {
    val after = method.code()
    assertEquals(Opcode.INVOKE_STATIC, after[0].opcode, label)
    assertEquals(QUICK_REACTION_HELPER, (after[0] as ReferenceInstruction).reference.toString(), label)
    assertEquals(Opcode.MOVE_RESULT, after[1].opcode, label)
    assertEquals(0, (after[1] as OneRegisterInstruction).registerA, label)
    assertEquals(Opcode.IF_EQZ, after[2].opcode, label)
    assertEquals(5, (after[2] as BuilderOffsetInstruction).target.location.index, label)
    assertEquals(Opcode.CONST_4, after[3].opcode, label)
    assertEquals(Opcode.RETURN_OBJECT, after[4].opcode, label)
    assertEquals(0, (after[4] as OneRegisterInstruction).registerA, label)
    assertStockKept(before, after.drop(5), label)
}

class QuickReactionTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theLikeAndEveryPieceItsBuildersMakeAskTheSwitchFirst() {
        assertEquals(listOf(SYNTHETIC_QUICK_REACTION, SYNTHETIC_QUICK_REACTION_STICKER, SYNTHETIC_QUICK_REACTION_TIMED),
            findControls(quickReactionFixture()).getValue(QUICK_REACTION).map { it.hookId() })
        val methods = listOf(SYNTHETIC_QUICK_REACTION, SYNTHETIC_QUICK_REACTION_STICKER, SYNTHETIC_QUICK_REACTION_TIMED).map { render(it) }
        val before = methods.map { it.code() }
        injectControl(QUICK_REACTION, mapOf(QUICK_REACTION to methods))
        methods.forEachIndexed { i, method -> assertQuickReactionHook(method, before[i], method.hookId()) }
    }

    @Test fun aPieceMadeElsewhereOrABranchOntoTheStartIsRefusedBeforeAnyEdit() {
        for ((case, fixture) in listOf(
            "a sticker piece something else makes too" to quickReactionFixture(stickerElsewhere = true),
            "two classes start the like's animation" to quickReactionFixture(secondMark = true),
        )) {
            assertEquals(emptyList(), findQuickReaction(fixture).map { it.hookId() }, case)
            assertEquals(emptyList(), findControls(fixture).getValue(QUICK_REACTION), case)
        }
        // A loop back to the start would ask again on every pass, so the patch stops first.
        val looping = render(SYNTHETIC_QUICK_REACTION, RENDER_BODY.replace("const/4 v1, 0x0\n", ":top\nconst/4 v1, 0x0\nif-nez v0, :top\n"))
        val before = looping.code()
        assertEquals(listOf(SYNTHETIC_QUICK_REACTION, SYNTHETIC_QUICK_REACTION_STICKER, SYNTHETIC_QUICK_REACTION_TIMED),
            findControls(quickReactionFixture(like = looping)).getValue(QUICK_REACTION).map { it.hookId() })
        assertFailsWith<PatchException> { injectControl(QUICK_REACTION, mapOf(QUICK_REACTION to listOf(looping))) }
        assertEquals(before, looping.code())
    }

    @Tag("native") @Test fun everySupportedBuildGetsTheQuestionOnEachPiece() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val hooks = findQuickReaction(StockFixtureCache.classes(apk))
            assertEquals(3, hooks.size, code)
            assertEquals(activeProfile.hooks.getValue(QUICK_REACTION), hooks.map { it.hookId() }.toSet(), code)
            val methods = hooks.map { MutableMethod(it) }
            val before = methods.map { it.code() }
            injectControl(QUICK_REACTION, mapOf(QUICK_REACTION to methods))
            methods.forEachIndexed { i, method -> assertQuickReactionHook(method, before[i], "$code ${method.hookId()}") }
        }
    }
}
