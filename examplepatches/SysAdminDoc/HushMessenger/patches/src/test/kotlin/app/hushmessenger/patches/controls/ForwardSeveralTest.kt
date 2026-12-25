package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.jupiter.api.Tag

private const val FS_MESSAGE = "LX/PbW;"
private const val FS_BASE = "LX/Pav;"
private const val FS_ADAPTER = "LX/SfE;"
private const val FS_OPENER_CLASS = "LX/R6r;"
private const val FS_TAKES = "Landroid/content/Context;Lcom/facebook/auth/usersession/FbUserSession;Lcom/facebook/messaging/model/threadkey/ThreadKey;"
internal const val SYNTHETIC_FORWARD_SEVERAL = "$FS_OPENER_CLASS->A00($FS_TAKES$FS_ADAPTER$FORWARD_EVENT)V"
private const val FS_FACTORY = "$FORWARD_EVENT->A00($FORWARD_TRIGGER$FS_MESSAGE)$FORWARD_EVENT"
private const val FS_GET_ID = "$FS_MESSAGE->getId()Ljava/lang/String;"
private const val FS_STATIC = 0x8

/** 591's R6r.A00 cut down: Messenger's null checks, then the coroutine that ends in its share screen. */
private val OPENER_BODY = """
    move-object v2, p0
    invoke-static {p3, p2, v2}, LX/1AO;->A1I(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
    invoke-static {p1}, LX/Z9B;->A1B(Ljava/lang/Object;)V
    new-instance v0, LX/SUt;
    invoke-direct {v0, p4}, LX/SUt;-><init>($FORWARD_EVENT)V
    invoke-static {v0}, LX/1Fn;->A07(Ljava/lang/Object;)V
    return-void
""".trimIndent()

/** Pav.toString as 591 writes it: the id, then ", timeSent=" and the sent time appended as a long. */
private val TO_STRING_BODY = """
    iget-object v1, p0, $FS_BASE->A08:Ljava/lang/String;
    iget-wide v2, p0, $FS_BASE->A02:J
    const-string v0, "[AbstractMessage id="
    invoke-static {v0, v1}, LX/001;->A0y(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v1
    const-string v0, "$FORWARD_TIME_SENT"
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;
    const-string v0, "]"
    invoke-static {v0, v1}, LX/001;->A0k(Ljava/lang/String;Ljava/lang/StringBuilder;)Ljava/lang/String;
    move-result-object v0
    return-object v0
""".trimIndent()

private fun opener(body: String = OPENER_BODY, registers: Int = 11) = fixtureMethod(SYNTHETIC_FORWARD_SEVERAL, body, registers, 0x19)

private fun field(owner: String, name: String, type: String) = ImmutableField(owner, name, type, 0x11, null, null, null)

private fun baseClass(type: String = FS_BASE, toString: String = TO_STRING_BODY.replace(FS_BASE, type)): MutableClass =
    fixtureClass(type, listOf(fixtureMethod("$type->toString()Ljava/lang/String;", toString, 7)), interfaces = listOf(FS_MESSAGE),
        extraFields = listOf(field(type, "A02", "J"), field(type, "A08", "Ljava/lang/String;")),
        flags = AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value)

private fun eventClass(fields: List<ImmutableField> = listOf(field(FORWARD_EVENT, "A00", FORWARD_TRIGGER), field(FORWARD_EVENT, "A01", FS_MESSAGE))) =
    fixtureClass(FORWARD_EVENT, listOf(fixtureMethod(FS_FACTORY, """
        new-instance v0, $FORWARD_EVENT
        invoke-direct {v0, p0, p1}, $FORWARD_EVENT-><init>($FORWARD_TRIGGER$FS_MESSAGE)V
        return-object v0
    """.trimIndent(), 3, AccessFlags.PUBLIC.value or FS_STATIC)), extraFields = fields)

private val messageInterface: MutableClass
    get() = fixtureClass(FS_MESSAGE, listOf<Method>(ImmutableMethod(FS_MESSAGE, "getId", emptyList(), "Ljava/lang/String;",
        AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value, null, null, null)),
        flags = AccessFlags.PUBLIC.value or AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value)

internal fun forwardSeveralFixture(): List<MutableClass> = forwardSeveralFixture(opener())

internal fun forwardSeveralFixture(vararg openers: MutableMethod): List<MutableClass> =
    listOf(fixtureClass(FS_OPENER_CLASS, openers.toList()), eventClass(), messageInterface, baseClass())

/** The extension's stubs as they ship: nothing, null, false or zero. */
internal fun forwardSeveralStub(id: String, flags: Int = FS_STATIC, body: String? = null): MutableMethod = pinnedBarStub(id, flags, body ?: when {
    id.endsWith(")Z") -> "const/4 v0, 0x0\nreturn v0"
    id.endsWith(")J") -> "const-wide/16 v0, 0x0\nreturn-wide v0"
    else -> null
})

private fun Method.code(): List<Instruction> = implementation!!.instructions.toList()

private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference?.toString()

/** A body's opcodes without alignment nops, every goto read as one kind: an insert can widen one. */
private fun List<Instruction>.kinds() = filter { it.opcode != Opcode.NOP }
    .map { if (it.opcode == Opcode.GOTO_16 || it.opcode == Opcode.GOTO_32) Opcode.GOTO else it.opcode }

/** The extension is asked first with the opener's five parameters, a zero answer goes on to the opener's own first instruction. */
private fun assertForwardHook(method: MutableMethod, before: List<Instruction>, label: String) {
    val after = method.code()
    val call = after[0] as RegisterRangeInstruction
    assertEquals(Opcode.INVOKE_STATIC_RANGE, after[0].opcode, label)
    assertEquals(FORWARD_SEVERAL_HOOK, after[0].ref(), label)
    assertEquals(method.implementation!!.registerCount - 5 to 5, call.startRegister to call.registerCount, label)
    assertEquals(Opcode.MOVE_RESULT to 0, after[1].opcode to (after[1] as OneRegisterInstruction).registerA, label)
    assertEquals(Opcode.IF_EQZ to 0, after[2].opcode to (after[2] as OneRegisterInstruction).registerA, label)
    assertEquals(4, (after[2] as BuilderOffsetInstruction).target.location.index, label)
    assertEquals(Opcode.RETURN_VOID, after[3].opcode, label)
    assertEquals(before.kinds(), after.drop(4).kinds(), label)
}

class ForwardSeveralTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
        forwardSeveralRecipe = null
    }

    @Test fun theOpenerAsksTheExtensionFirstAndAZeroAnswerGoesOnAsBefore() {
        val method = opener()
        assertEquals(listOf(SYNTHETIC_FORWARD_SEVERAL), findForwardSeveral(forwardSeveralFixture(method)).map { it.hookId() })
        val recipe = assertNotNull(forwardSeveralRecipe)
        assertEquals(listOf("$FORWARD_EVENT->A00:$FORWARD_TRIGGER", "$FORWARD_EVENT->A01:$FS_MESSAGE", FS_FACTORY, FS_MESSAGE, FS_GET_ID, FS_BASE, "$FS_BASE->A02:J"),
            listOf(recipe.trigger, recipe.message, recipe.factory, recipe.messageType, recipe.messageId, recipe.base, recipe.timeSent))
        assertEquals(listOf(SYNTHETIC_FORWARD_SEVERAL), findControls(forwardSeveralFixture()).getValue(FORWARD_SEVERAL).map { it.hookId() })
        val before = method.code()
        injectControl("forward_several", mapOf(FORWARD_SEVERAL to listOf(method)))
        assertForwardHook(method, before, "first")
        injectControl("forward_several", mapOf(FORWARD_SEVERAL to listOf(method)))
        assertForwardHook(method, before, "a second inject leaves it as it was")
    }

    @Test fun theStubsAreFilledInWithThisBuildsOpenerEventAndMessages() {
        findForwardSeveral(forwardSeveralFixture())
        val recipe = assertNotNull(forwardSeveralRecipe)
        val built = forwardSeveralBuilders(recipe) { forwardSeveralStub(it) }
        assertEquals(FORWARD_SEVERAL_STUBS, built.map { it.first.hookId() })
        assertEquals(FORWARD_SEVERAL_STUBS, built.map { it.second.hookId() })
        val codes = built.map { it.second.code() }
        val open = codes[0]
        val event = codes[1]
        val message = codes[2]
        val id = codes[3]
        val isMessage = codes[4]
        val sentAt = codes[5]
        assertEquals(FS_TAKES.split(";").filter { it.isNotEmpty() }.map { "$it;" } + listOf(FS_ADAPTER, FORWARD_EVENT, SYNTHETIC_FORWARD_SEVERAL),
            open.mapNotNull { it.ref() })
        assertEquals(0 to 5, (open[5] as RegisterRangeInstruction).let { it.startRegister to it.registerCount })
        assertEquals(listOf(FORWARD_EVENT, "$FORWARD_EVENT->A00:$FORWARD_TRIGGER", FS_MESSAGE, FS_FACTORY), event.mapNotNull { it.ref() })
        assertEquals(listOf(FORWARD_EVENT, "$FORWARD_EVENT->A01:$FS_MESSAGE"), message.mapNotNull { it.ref() })
        assertEquals(listOf(FS_MESSAGE, FS_GET_ID), id.mapNotNull { it.ref() })
        assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.RETURN), isMessage.map { it.opcode })
        assertEquals(listOf(FS_MESSAGE), isMessage.mapNotNull { it.ref() })
        assertEquals(listOf(FS_BASE, FS_BASE, "$FS_BASE->A02:J"), sentAt.mapNotNull { it.ref() })
        // A message outside the base class skips the read and answers zero.
        assertEquals(Opcode.CONST_WIDE_16, sentAt[(sentAt[1] as BuilderOffsetInstruction).target.location.index].opcode)
    }

    @Test fun aChangedForwardIsNotTakenAndAChangedStubOrHookSiteStopsTheBuildBeforeAnyEdit() {
        val event = listOf(field(FORWARD_EVENT, "A00", FORWARD_TRIGGER), field(FORWARD_EVENT, "A01", FS_MESSAGE))
        for ((case, fixture) in listOf(
            "the event holds a third thing" to listOf(fixtureClass(FS_OPENER_CLASS, listOf(opener())), eventClass(event + field(FORWARD_EVENT, "A02", "J")), messageInterface, baseClass()),
            "two openers" to forwardSeveralFixture(opener(), fixtureMethod("$FS_OPENER_CLASS->A01($FS_TAKES$FS_ADAPTER$FORWARD_EVENT)V", OPENER_BODY, 11, 0x19)),
            "no local for the answer" to forwardSeveralFixture(opener(OPENER_BODY.replace("v2", "p0").replace("new-instance v0, LX/SUt;\n", "")
                .replace("invoke-direct {v0, p4}, LX/SUt;-><init>($FORWARD_EVENT)V\n", "").replace("{v0}", "{p4}"), 5)),
            "two classes with a sent time" to forwardSeveralFixture(opener()) + baseClass("LX/Pau;"),
        )) {
            assertEquals(emptyList(), findForwardSeveral(fixture).map { it.hookId() }, case)
            assertNull(forwardSeveralRecipe, case)
        }
        // A branch back onto the opener's first instruction would land on the hook.
        val looped = opener(OPENER_BODY.replace("move-object v2, p0\n", ":top\nmove-object v2, p0\nif-eqz v2, :top\n"))
        assertEquals(listOf(SYNTHETIC_FORWARD_SEVERAL), findForwardSeveral(forwardSeveralFixture(looped)).map { it.hookId() })
        val before = looped.code()
        assertFailsWith<PatchException> { injectControl("forward_several", mapOf(FORWARD_SEVERAL to listOf(looped))) }
        assertEquals(before, looped.code())
        findForwardSeveral(forwardSeveralFixture())
        val recipe = assertNotNull(forwardSeveralRecipe)
        for (id in FORWARD_SEVERAL_STUBS) {
            val body = if (id == FORWARD_SEVERAL_OPEN) "nop\nreturn-void" else "const/4 v0, 0x1\nreturn-object v0"
            val cases = listOf<Pair<String, (String) -> MutableMethod?>>(
                "not static" to { s -> if (s == id) forwardSeveralStub(s, flags = AccessFlags.PUBLIC.value) else forwardSeveralStub(s) },
                "private" to { s -> if (s == id) forwardSeveralStub(s, flags = AccessFlags.PRIVATE.value or FS_STATIC) else forwardSeveralStub(s) },
                "with a body" to { s -> if (s == id) forwardSeveralStub(s, body = body) else forwardSeveralStub(s) },
                "missing" to { s -> if (s == id) null else forwardSeveralStub(s) },
            )
            for ((case, stub) in cases) assertFailsWith<PatchException>("$id $case") { forwardSeveralBuilders(recipe, stub) }
        }
    }

    @Tag("native") @Test fun everySupportedBuildAsksTheExtensionBeforeItsForwardScreen() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = findForwardSeveral(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(FORWARD_SEVERAL), found.map { it.hookId() }.toSet(), code)
            val recipe = assertNotNull(forwardSeveralRecipe, code)
            val method = MutableMethod(found.single())
            val before = method.code()
            injectControl("forward_several", mapOf(FORWARD_SEVERAL to listOf(method)))
            assertForwardHook(method, before, code)
            assertEquals(FORWARD_SEVERAL_STUBS, forwardSeveralBuilders(recipe) { forwardSeveralStub(it) }.map { it.second.hookId() }, code)
        }
    }
}

