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
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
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
private const val QR_RING = "LX/MnX;"
private const val QR_SECOND_RING = "LX/MnY;"
internal const val SYNTHETIC_QUICK_REACTION_RING = "$QR_RING->render($CONTEXT)$COMPONENT"
private val QR_PIECE_TYPES = listOf(LIKE, STICKER, TIMED)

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

/** A round button's render the way 591 writes it: a null check on the context, its own settings, then the piece it holds. */
private fun qrRingBody(type: String = QR_RING, child: String = "A02") = """
    const/4 v1, 0x0
    invoke-static {p1, v1}, LX/Vka;->A17(Ljava/lang/Object;I)V
    iget v0, p0, $type->A01:I
    iget-object v0, p0, $type->$child:$COMPONENT
    if-eqz v0, :empty
    return-object v0
    :empty
    return-object v1
""".trimIndent()

private fun qrRingRender(type: String = QR_RING, body: String = qrRingBody(type)) = fixtureMethod("$type->render($CONTEXT)$COMPONENT", body, 4)

private fun qrRingField(type: String, name: String, fieldType: String) =
    ImmutableField(type, name, fieldType, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, null)

/** 591's round button (LX/MnX on profile 500): it keeps the piece it's handed first and draws a circle behind it. */
private fun qrRingClass(type: String = QR_RING, render: MutableMethod = qrRingRender(type), keepsTwice: Boolean = false) = fixtureClass(type, listOf(
    render,
    fixtureMethod("$type-><init>(${COMPONENT}I)V", listOfNotNull(
        "invoke-direct {p0}, $PIECE-><init>()V",
        "iput-object p1, p0, $type->A02:$COMPONENT",
        if (keepsTwice) "iput-object p1, p0, $type->A03:$COMPONENT" else null,
        "iput p2, p0, $type->A01:I",
        "return-void",
    ).joinToString("\n"), 3, AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value),
), superclass = PIECE, extraFields = listOf(qrRingField(type, "A01", "I"), qrRingField(type, "A02", COMPONENT), qrRingField(type, "A03", COMPONENT)))

private fun qrComposer(type: String, body: String) =
    fixtureClass(type, listOf(fixtureMethod("$type->render($CONTEXT)$COMPONENT", body, 5)), superclass = PIECE)

/**
 * 591's quick reaction pieces: the like (its class starts the hold-to-grow animation), the timed like and a sticker, all
 * made by one class of static builders, which also has a helper that makes nothing. A composer asks a builder for one:
 * the classic one puts the like in the round button, a plugin one jumps to the same wrapping for the timed like, the
 * sticker's goes out bare, and the inline composer adds its timed like to a list and reuses the register for a row.
 */
internal fun quickReactionFixture(
    like: MutableMethod = render(SYNTHETIC_QUICK_REACTION),
    stickerElsewhere: Boolean = false,
    secondMark: Boolean = false,
    ringRender: MutableMethod = qrRingRender(),
    ringKeepsTwice: Boolean = false,
    secondRing: Boolean = false,
): List<MutableClass> = listOf(
    fixtureClass(LIKE, listOf(like, fixtureMethod("$LIKE->A06($LIKE)V", """
        const-string v0, "$HOT_LIKE_MARK"
        return-void
    """.trimIndent(), 2, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)), superclass = PIECE),
    fixtureClass(TIMED, listOf(render(SYNTHETIC_QUICK_REACTION_TIMED)), superclass = PIECE),
    fixtureClass(STICKER, listOf(render(SYNTHETIC_QUICK_REACTION_STICKER)), superclass = PIECE),
    fixtureClass(BUILDERS, listOf(builder("A03", STICKER), builder("A04", LIKE), builder("A05", TIMED),
        fixtureMethod("$BUILDERS->A00()I", "const/4 v0, 0x1\nreturn v0", 1, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value))),
    qrComposer("LX/9Uc;", """
        invoke-static {}, $BUILDERS->A04()$LIKE
        move-result-object v0
        new-instance v1, $QR_RING
        const/4 v2, 0x0
        invoke-direct {v1, v0, v2}, $QR_RING-><init>(${COMPONENT}I)V
        return-object v1
    """.trimIndent()),
    qrComposer("LX/Z8b;", """
        invoke-static {}, $BUILDERS->A05()$TIMED
        move-result-object v0
        goto :wrap
        :done
        return-object v1
        :wrap
        new-instance v1, ${if (secondRing) QR_SECOND_RING else QR_RING}
        const/4 v2, 0x0
        invoke-direct {v1, v0, v2}, ${if (secondRing) QR_SECOND_RING else QR_RING}-><init>(${COMPONENT}I)V
        goto :done
    """.trimIndent()),
    qrComposer("LX/Z8Z;", """
        invoke-static {}, $BUILDERS->A03()$STICKER
        move-result-object v0
        return-object v0
    """.trimIndent()),
    qrComposer("LX/TZi;", """
        invoke-static {}, $BUILDERS->A05()$TIMED
        move-result-object v0
        new-instance v1, Ljava/util/ArrayList;
        invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V
        invoke-virtual {v1, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        move-object v0, v1
        new-instance v2, LX/QrRow;
        invoke-direct {v2, v0}, LX/QrRow;-><init>(Ljava/util/List;)V
        return-object v2
    """.trimIndent()),
    qrRingClass(render = ringRender, keepsTwice = ringKeepsTwice),
) + listOfNotNull(
    if (secondRing) qrRingClass(QR_SECOND_RING) else null,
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

/**
 * The round button reads what it holds from its own field first; holding one of [pieces] it asks the question and a yes
 * renders nothing, holding anything else it skips to the first stock instruction, all of them kept.
 */
private fun assertRingHook(method: MutableMethod, before: List<Instruction>, pieces: List<String>, label: String) {
    val after = method.code()
    val ask = 2 + 2 * pieces.size
    assertEquals(Opcode.MOVE_OBJECT_FROM16, after[0].opcode, label)
    assertEquals(0, (after[0] as TwoRegisterInstruction).registerA, label)
    assertEquals(method.parameterRegister(0), (after[0] as TwoRegisterInstruction).registerB, label)
    assertEquals(Opcode.IGET_OBJECT, after[1].opcode, label)
    assertEquals(method.ringChild().toString(), (after[1] as ReferenceInstruction).reference.toString(), label)
    pieces.forEachIndexed { i, type ->
        assertEquals(Opcode.INSTANCE_OF, after[2 + 2 * i].opcode, label)
        assertEquals(type, ((after[2 + 2 * i] as ReferenceInstruction).reference as TypeReference).type, label)
        val last = i == pieces.lastIndex
        assertEquals(if (last) Opcode.IF_EQZ else Opcode.IF_NEZ, after[3 + 2 * i].opcode, label)
        assertEquals(if (last) ask + 5 else ask, (after[3 + 2 * i] as BuilderOffsetInstruction).target.location.index, label)
    }
    assertEquals(Opcode.INVOKE_STATIC, after[ask].opcode, label)
    assertEquals(QUICK_REACTION_HELPER, (after[ask] as ReferenceInstruction).reference.toString(), label)
    assertEquals(Opcode.MOVE_RESULT, after[ask + 1].opcode, label)
    assertEquals(Opcode.IF_EQZ, after[ask + 2].opcode, label)
    assertEquals(ask + 5, (after[ask + 2] as BuilderOffsetInstruction).target.location.index, label)
    assertEquals(Opcode.CONST_4, after[ask + 3].opcode, label)
    assertEquals(Opcode.RETURN_OBJECT, after[ask + 4].opcode, label)
    assertStockKept(before, after.drop(ask + 5), label)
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

    // #439: with the pieces hidden, the round button some composers put the like in still drew its dark circle.
    @Test fun theRoundButtonAroundAPieceAsksTheSwitchAndDrawsAnythingElseAsBefore() {
        val found = findControls(quickReactionFixture())
        assertEquals(listOf(SYNTHETIC_QUICK_REACTION_RING), found.getValue(QUICK_REACTION_RING).map { it.hookId() })
        val pieces = listOf(SYNTHETIC_QUICK_REACTION, SYNTHETIC_QUICK_REACTION_STICKER, SYNTHETIC_QUICK_REACTION_TIMED).map { render(it) }
        val ring = qrRingRender()
        val before = ring.code()
        injectControl(QUICK_REACTION, mapOf(QUICK_REACTION to pieces, QUICK_REACTION_RING to listOf(ring)))
        assertRingHook(ring, before, QR_PIECE_TYPES, ring.hookId())
    }

    @Test fun aSecondRoundButtonOrAnotherHeldFieldFindsNoneAndAMissingPieceOrALoopStopsBeforeAnyEdit() {
        for ((case, fixture) in listOf(
            "the timed like goes into another round button" to quickReactionFixture(secondRing = true),
            "the constructor keeps the piece twice" to quickReactionFixture(ringKeepsTwice = true),
            "the render draws another field" to quickReactionFixture(ringRender = qrRingRender(body = qrRingBody(child = "A03"))),
            "no quick reaction pieces" to quickReactionFixture(secondMark = true),
        )) {
            assertEquals(emptyList(), findQuickReactionRing(fixture).map { it.hookId() }, case)
            assertEquals(emptyList(), findControls(fixture).getValue(QUICK_REACTION_RING), case)
        }
        // Without the pieces' classes there's nothing to check the held piece against.
        val alone = qrRingRender()
        val stock = alone.code()
        assertFailsWith<PatchException> { injectControl(QUICK_REACTION, mapOf(QUICK_REACTION_RING to listOf(alone))) }
        assertEquals(stock, alone.code())
        // A loop back to the start would read the piece again on every pass.
        val looping = qrRingRender(body = qrRingBody().replace("const/4 v1, 0x0\n", ":top\nconst/4 v1, 0x0\nif-nez v1, :top\n"))
        val before = looping.code()
        assertFailsWith<PatchException> {
            injectControl(QUICK_REACTION, mapOf(QUICK_REACTION to listOf(render(SYNTHETIC_QUICK_REACTION)), QUICK_REACTION_RING to listOf(looping)))
        }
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

    @Tag("native") @Test fun everySupportedBuildTakesTheRoundButtonWithAHiddenPiece() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            val pieces = findQuickReaction(classes).map { MutableMethod(it) }
            val rings = findQuickReactionRing(classes)
            assertEquals(1, rings.size, code)
            assertEquals(activeProfile.hooks.getValue(QUICK_REACTION_RING), rings.map { it.hookId() }.toSet(), code)
            val ring = MutableMethod(rings.single())
            val before = ring.code()
            injectControl(QUICK_REACTION, mapOf(QUICK_REACTION to pieces, QUICK_REACTION_RING to listOf(ring)))
            assertRingHook(ring, before, pieces.map { it.definingClass }, "$code ${ring.hookId()}")
        }
    }
}
