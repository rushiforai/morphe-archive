package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Tag
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val UP_PICKER = "LX/Chv;"
private const val UP_SINK = "LX/5Hh;"
private const val UP_ITEM = "LX/6Bf;"
private const val UP_BAR = "LX/5wV;"
private const val UP_KEY = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
private const val UP_CAPABILITIES = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;"
private const val UP_TELL = "invoke-interface {p2, v3}, $UP_SINK->Amc($PICKING_COMPOSER_EVENT)V"
private const val UP_READ_ID = "invoke-interface {p3}, $UP_ITEM->getId()Ljava/lang/String;"
private const val UP_SIBLING = "$UP_PICKER->A01($UP_KEY$UP_SINK${UP_ITEM}Z)V"
internal const val SYNTHETIC_UNSEND_PICK = "$UP_PICKER->A00($UP_KEY$UP_SINK${UP_ITEM}Z)V"
internal const val SYNTHETIC_UNSEND_PICKING_EVENT = "$UP_BAR->Diu(${UP_CAPABILITIES}LX/6Be;LX/4nJ;$PICKING_COMPOSER_EVENT)V"

/**
 * The circle tap's call cut down from 591's, sixteen registers with the chat, the count's sink, the message and the tick
 * in p1 to p4: the message's id read, a one-entry map that gets the message only when it's ticked, and the
 * EnterBulkDeleteEvent with the map's size handed to the sink.
 */
internal val UNSEND_PICK_BODY = """
    $UP_READ_ID
    move-result-object v0
    new-instance v1, Ljava/util/HashMap;
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V
    if-eqz p4, :untick
    invoke-virtual {v1, v0, p3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :untick
    invoke-virtual {v1}, Ljava/util/HashMap;->size()I
    move-result v2
    new-instance v3, $ENTER_BULK_DELETE
    invoke-direct {v3, v2, p4}, $ENTER_BULK_DELETE-><init>(IZ)V
    $UP_TELL
    return-void
""".trimIndent()

/** The Delete bar's event handler as 591 starts it, nineteen registers with the event in p4, checked against Enter and Exit. */
internal val UNSEND_PICKING_EVENT_BODY = """
    move-object/from16 v10, p4
    instance-of v0, v10, $ENTER_BULK_DELETE
    if-eqz v0, :not_enter
    return-void
    :not_enter
    instance-of v0, v10, $EXIT_BULK_DELETE
    if-eqz v0, :done
    return-void
    :done
    return-void
""".trimIndent()

/** The picker with its circle tap and a same-shaped sibling that tells nothing, and the Delete bar with its handler. */
internal fun unsendPickingFixture(
    pick: String = UNSEND_PICK_BODY,
    event: String = UNSEND_PICKING_EVENT_BODY,
    pickSignature: String = SYNTHETIC_UNSEND_PICK,
    eventSignature: String = SYNTHETIC_UNSEND_PICKING_EVENT,
    pickFlags: Int = AccessFlags.PUBLIC.value,
    sibling: String = "return-void",
): List<MutableClass> = listOf(
    fixtureClass(UP_PICKER, listOf(fixtureMethod(UP_SIBLING, sibling, 16), fixtureMethod(pickSignature, pick, 16, pickFlags))),
    fixtureClass(UP_BAR, listOf(fixtureMethod(eventSignature, event, 19))),
)

class UnsendPickingTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
        unsendPickingRecipe = null
    }

    private fun MutableMethod.code() = implementation!!.instructions.toList()
    private fun methodOf(classes: List<MutableClass>, id: String) = classes.flatMap { it.methods }.single { it.hookId() == id }
    private fun reference(at: Int, code: List<Instruction>) = (code[at] as ReferenceInstruction).reference.toString()
    private fun landings(code: List<Instruction>) = code.indices.filter { code[it].opcode == Opcode.IF_EQZ }.map { code.branchTarget(it) }

    /** The hook at the start: a range call from p0 over [words] registers, then the stock body moved down one. */
    private fun assertHooked(method: MutableMethod, before: List<Instruction>, hook: String, words: Int, case: String) {
        val code = method.code()
        assertEquals(before.size + 1, code.size, case)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[0].opcode, case)
        assertEquals(hook, reference(0, code), case)
        val call = code[0] as RegisterRangeInstruction
        assertEquals(method.implementation!!.registerCount - 5, call.startRegister, case)
        assertEquals(words, call.registerCount, case)
        assertEquals(before.map { it.opcode }, code.drop(1).map { it.opcode }, case)
    }

    /**
     * The circle tap hands the extension who picks, the chat, the sink and the message, and the Delete bar hands it
     * itself, its three arguments and the event, both before anything else runs. The branches land where they did, the
     * sibling isn't found, and a second pass changes nothing.
     */
    @Test fun theCircleTapAndTheDeleteBarHandTheExtensionTheirArgumentsFirst() {
        val classes = unsendPickingFixture()
        val found = findControls(classes)
        assertEquals(activeProfile.hooks.getValue(UNSEND_MORE_PICKING), found.getValue(UNSEND_MORE_PICKING).map { it.hookId() }.toSet())
        validateControls(found, setOf(UNSEND_MORE_PICKING))
        val pick = methodOf(classes, SYNTHETIC_UNSEND_PICK)
        val event = methodOf(classes, SYNTHETIC_UNSEND_PICKING_EVENT)
        val pickBefore = pick.code()
        val eventBefore = event.code()
        val pickLandings = landings(pickBefore)
        val eventLandings = landings(eventBefore)
        injectControl(UNSEND_MORE_PICKING, mapOf(UNSEND_MORE_PICKING to listOf(pick, event)))
        assertHooked(pick, pickBefore, UNSEND_PICKING_PICKED, 4, "pick")
        assertHooked(event, eventBefore, UNSEND_PICKING_EVENT, 5, "event")
        assertEquals(pickLandings.map { it + 1 }, landings(pick.code()))
        assertEquals(eventLandings.map { it + 1 }, landings(event.code()))
        val pickAfter = pick.code()
        val eventAfter = event.code()
        injectControl(UNSEND_MORE_PICKING, mapOf(UNSEND_MORE_PICKING to listOf(pick, event)))
        assertEquals(pickAfter, pick.code())
        assertEquals(eventAfter, event.code())
    }

    @Test fun aCircleTapOrDeleteBarThatIsntShapedLikeMessengersIsRefusedBeforeAnyEdit() {
        // Each case's find text has to be in its body exactly once, so no case can run on the body unchanged.
        fun swapped(body: String, swaps: Array<out Pair<String, String>>): String {
            var changed = body
            for ((old, new) in swaps) {
                assertEquals(1, changed.split(old).size - 1, old)
                changed = changed.replace(old, new)
            }
            return changed
        }
        fun pick(vararg swaps: Pair<String, String>) = unsendPickingFixture(pick = swapped(UNSEND_PICK_BODY, swaps)) to SYNTHETIC_UNSEND_PICK
        fun event(vararg swaps: Pair<String, String>) =
            unsendPickingFixture(event = swapped(UNSEND_PICKING_EVENT_BODY, swaps)) to SYNTHETIC_UNSEND_PICKING_EVENT
        val keyLast = "$UP_PICKER->A00($UP_SINK$UP_ITEM${UP_KEY}Z)V"
        val intLast = "$UP_PICKER->A00($UP_KEY$UP_SINK${UP_ITEM}I)V"
        val staticPick = UNSEND_PICK_BODY.replace("p1", "p0").replace("p2", "p1").replace("p3", "p2").replace("p4", "p3")
        val eventFirst = "$UP_BAR->Diu($PICKING_COMPOSER_EVENT${UP_CAPABILITIES}LX/6Be;LX/4nJ;)V"
        val intArgument = "$UP_BAR->Diu(${UP_CAPABILITIES}ILX/4nJ;$PICKING_COMPOSER_EVENT)V"
        val cases = mapOf(
            "no Enter event made" to pick("new-instance v3, $ENTER_BULK_DELETE" to "new-instance v3, $EXIT_BULK_DELETE"),
            "two Enter events made" to pick("move-result v2\n" to "move-result v2\nnew-instance v3, $ENTER_BULK_DELETE\n"),
            "the event goes somewhere other than the sink" to pick("{p2, v3}" to "{v1, v3}"),
            "the sink is told twice" to pick("$UP_TELL\n" to "$UP_TELL\n$UP_TELL\n"),
            "the message's id isn't read" to pick("->getId()" to "->getKey()"),
            "something jumps onto the start" to pick("$UP_READ_ID\n" to ":start\n$UP_READ_ID\n", "return-void" to "if-nez v2, :start\nreturn-void"),
            "the chat isn't first" to (unsendPickingFixture(pickSignature = keyLast) to keyLast),
            "the tick isn't a boolean" to (unsendPickingFixture(pickSignature = intLast) to intLast),
            "a static circle tap" to (unsendPickingFixture(pick = staticPick,
                pickFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value) to SYNTHETIC_UNSEND_PICK),
            "the bar never checks for Exit" to event("instance-of v0, v10, $EXIT_BULK_DELETE" to "instance-of v0, v10, $UP_ITEM"),
            "the bar never checks for Enter" to event("instance-of v0, v10, $ENTER_BULK_DELETE" to "instance-of v0, v10, $UP_ITEM"),
            "something jumps onto the bar's start" to event("move-object/from16 v10, p4" to ":start\nmove-object/from16 v10, p4",
                "\n:done\nreturn-void" to "\n:done\nif-eqz v0, :start\nreturn-void"),
            "the event isn't last" to (unsendPickingFixture(eventSignature = eventFirst) to eventFirst),
            "a primitive among the bar's arguments" to (unsendPickingFixture(eventSignature = intArgument) to intArgument),
        )
        for ((case, fixture) in cases) {
            val (classes, broken) = fixture
            // With either method missing the other isn't hooked either.
            assertEquals(emptyList(), findControls(classes)[UNSEND_MORE_PICKING].orEmpty(), case)
            assertNull(resolveUnsendPicking(classes), case)
            val method = methodOf(classes, broken)
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl(UNSEND_MORE_PICKING, mapOf(UNSEND_MORE_PICKING to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
        // Two circle taps shaped alike leave nothing to choose between.
        val twice = unsendPickingFixture(sibling = UNSEND_PICK_BODY)
        assertEquals(emptyList(), findControls(twice)[UNSEND_MORE_PICKING].orEmpty(), "two circle taps")
        assertNull(resolveUnsendPicking(twice), "two circle taps")
    }

    /**
     * pick casts what the extension hands it back to the circle tap's types and makes the call with 1 or 0 for the tick,
     * and pickId reads the id of a picking mode message and gives null for anything else.
     */
    @Test fun theStubsMakeTheCircleTapsCallAndReadOnlyAMessagesId() {
        val recipe = assertNotNull(resolveUnsendPicking(unsendPickingFixture()))
        assertEquals(SYNTHETIC_UNSEND_PICK, recipe.pick)
        assertEquals(listOf(UP_PICKER, UP_SINK, UP_ITEM), listOf(recipe.picker, recipe.sink, recipe.message))
        val built = unsendPickingBuilders(recipe) { id -> pinnedBarStub(id) }
        assertEquals(listOf(UNSEND_PICKING_PICK, UNSEND_PICKING_ID), built.map { it.first.hookId() })
        assertEquals(listOf(UNSEND_PICKING_PICK, UNSEND_PICKING_ID), built.map { it.second.hookId() })
        assertTrue(built.all { AccessFlags.STATIC.isSet(it.second.accessFlags) })

        val pick = built[0].second.code()
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.CHECK_CAST, Opcode.CHECK_CAST, Opcode.CHECK_CAST, Opcode.CONST_4, Opcode.IF_EQZ,
            Opcode.CONST_4, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), pick.map { it.opcode })
        assertEquals(listOf(UP_PICKER, UP_KEY, UP_SINK, UP_ITEM), pick.take(4).map { ((it as ReferenceInstruction).reference as TypeReference).type })
        assertEquals(listOf(1, 2, 3, 4), pick.take(4).map { (it as OneRegisterInstruction).registerA })
        assertEquals(5, (pick[5] as OneRegisterInstruction).registerA)
        assertEquals(7, pick.branchTarget(5))
        val call = pick[7] as FiveRegisterInstruction
        assertEquals(SYNTHETIC_UNSEND_PICK, reference(7, pick))
        assertEquals(listOf(1, 2, 3, 4, 0), listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG))

        val id = built[1].second.code()
        assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT,
            Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT), id.map { it.opcode })
        assertEquals(UP_ITEM, ((id[0] as ReferenceInstruction).reference as TypeReference).type)
        assertEquals(6, id.branchTarget(1))
        assertEquals("$UP_ITEM->getId()Ljava/lang/String;", reference(3, id))

        // A stub that isn't as the extension ships it, or isn't there, stops the patch.
        val changed = mapOf(
            "pick does something" to pinnedBarStub(UNSEND_PICKING_PICK, body = "nop\nreturn-void"),
            "pick isn't static" to pinnedBarStub(UNSEND_PICKING_PICK, flags = AccessFlags.PUBLIC.value),
            "pickId gives something" to pinnedBarStub(UNSEND_PICKING_ID, body = "const/4 v0, 0x1\nreturn-object v0"),
        )
        for ((case, stub) in changed) {
            assertFailsWith<PatchException>(case) { unsendPickingBuilders(recipe) { id -> if (id == stub.hookId()) stub else pinnedBarStub(id) } }
        }
        assertFailsWith<PatchException>("no stubs") { unsendPickingBuilders(recipe) { null } }
    }

    @Tag("native") @Test fun everySupportedBuildHandsOverItsPicksAndItsDeleteBar() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val recipe = assertNotNull(resolveUnsendPicking(StockFixtureCache.classes(apk)), code)
            val (pick, event) = recipe.sites
            assertEquals(controlProfileFor(code).hooks.getValue(UNSEND_MORE_PICKING), recipe.sites.map { it.hookId() }.toSet(), code)
            assertEquals(pick.hookId(), recipe.pick, code)
            for ((site, hook, words) in listOf(Triple(pick, UNSEND_PICKING_PICKED, 4), Triple(event, UNSEND_PICKING_EVENT, 5))) {
                val method = MutableMethod(site)
                val before = method.code()
                method.injectUnsendPicking()
                assertHooked(method, before, hook, words, "$code ${site.hookId()}")
            }
            assertEquals(2, unsendPickingBuilders(recipe) { id -> pinnedBarStub(id) }.size, code)
        }
    }
}
