package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.recordedHooks
import app.hushmessenger.patches.stockApksByProfile
import org.junit.jupiter.api.Tag

private const val SEEN_STEP = "LX/4Ka;"
internal const val SYNTHETIC_INSTANT_SEEN = "$INSTANT_SEEN_WORKER->A00($INSTANT_SEEN_WORKER$SEEN_STEP)Ljava/lang/Object;"

/**
 * The worker's job cut down the way 590 has it: the ids read into a list or, when there are none, the empty list, the
 * join both land on, the list's size asked, then the seen sent for a list that has ids.
 */
internal val INSTANT_SEEN_BODY = """
    invoke-static {p1}, LX/Fixture;->ids($SEEN_STEP)Ljava/util/List;
    move-result-object v2
    if-nez v2, :join
    sget-object v2, Lkotlin/collections/EmptyList;->A00:Lkotlin/collections/EmptyList;
    :join
    invoke-interface {v2}, Ljava/util/List;->size()I
    move-result v3
    if-nez v3, :send
    sget-object v0, LX/Fixture;->done:Ljava/lang/Object;
    return-object v0
    :send
    invoke-static {v2}, LX/Fixture;->send(Ljava/util/List;)Ljava/lang/Object;
    move-result-object v0
    return-object v0
""".trimIndent()

private fun instantSeenMethod(body: String = INSTANT_SEEN_BODY, id: String = SYNTHETIC_INSTANT_SEEN) =
    fixtureMethod(id, body, 6, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

internal fun instantSeenFixture(method: MutableMethod = instantSeenMethod()): List<MutableClass> =
    listOf(fixtureClass(method.definingClass, listOf(method)))

class InstantSeenTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    private fun MutableMethod.code() = implementation!!.instructions.toList()
    private fun reference(at: Int, method: MutableMethod) = (method.code()[at] as? ReferenceInstruction)?.reference?.toString()

    @Test fun theListGoesThroughTheExtensionWhereBothFillsMeet() {
        val classes = instantSeenFixture()
        assertEquals(listOf(SYNTHETIC_INSTANT_SEEN), findInstantSeen(classes).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_INSTANT_SEEN), findControls(classes)[INSTANT_SEEN].orEmpty().map { it.hookId() })
        val method = classes.single().methods.single() as MutableMethod
        val before = method.code()
        val join = before.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == "Ljava/util/List;->size()I" }
        assertEquals(join, before.branchTarget(2))
        injectControl("anonymous_stories", mapOf(INSTANT_SEEN to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 2, code.size)
        val call = code[join] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals(INSTANT_SEEN_CALL, reference(join, method))
        assertEquals(2, call.startRegister)
        assertEquals(1, call.registerCount)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, code[join + 1].opcode)
        assertEquals(2, (code[join + 1] as OneRegisterInstruction).registerA)
        // The full list's jump lands on the call too, and the empty list falls through into it.
        assertEquals(join, code.branchTarget(2))
        assertEquals(Opcode.SGET_OBJECT, code[join - 1].opcode)
        assertEquals(before.drop(join).map { it.opcode }, code.drop(join + 2).map { it.opcode })
        // A second pass changes nothing.
        injectControl("anonymous_stories", mapOf(INSTANT_SEEN to listOf(method)))
        assertEquals(code, method.code())
    }

    @Test fun aJobThatIsntShapedLikeTheSeenWorkersIsNeitherFoundNorHooked() {
        fun changed(old: String, new: String): MutableMethod {
            assertEquals(1, INSTANT_SEEN_BODY.split(old).size - 1, old)
            return instantSeenMethod(INSTANT_SEEN_BODY.replace(old, new))
        }
        val cases = mapOf(
            "the empty list goes in another register" to changed("sget-object v2, Lkotlin", "sget-object v3, Lkotlin"),
            "the full list jumps past the join" to changed("if-nez v2, :join", "if-nez v2, :send"),
            "the list is written before its size is read" to changed("\n:join\n", "\n:join\nconst/4 v2, 0x0\n"),
            "the size is asked of another list" to changed("invoke-interface {v2}, Ljava/util/List;->size()I", "invoke-interface {v1}, Ljava/util/List;->size()I"),
            "two joins" to instantSeenMethod(INSTANT_SEEN_BODY + "\n" + INSTANT_SEEN_BODY.replace(":join", ":again").replace(":send", ":later")),
            "another class" to instantSeenMethod(id = SYNTHETIC_INSTANT_SEEN.replace(INSTANT_SEEN_WORKER, "LX/Fixture;")),
        )
        for ((case, method) in cases) {
            val classes = instantSeenFixture(method)
            assertEquals(emptyList(), findInstantSeen(classes).map { it.hookId() }, case)
            assertEquals(emptyList(), findControls(classes)[INSTANT_SEEN].orEmpty().map { it.hookId() }, case)
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl("anonymous_stories", mapOf(INSTANT_SEEN to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
    }

    /** Each build's seen job, by the id the profile records, takes the call where its list's two fills meet. */
    @Tag("native") @Test fun everySupportedBuildHandsItsInstantsSeenListOver() {
        try {
            for (apk in stockApksByProfile()) {
                val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
                activeProfile = controlProfileFor(code)
                val classes = StockFixtureCache.classes(apk)
                val method = MutableMethod(recordedHooks(apk, INSTANT_SEEN).single())
                val id = method.hookId()
                val call = "Lapp/hushmessenger/extension/UnseenInstants;->toMark(Ljava/util/List;)Ljava/util/List;"
                assertEquals("Lcom/facebook/messaging/quicksnap/worker/viewersync/MsgrQuicksnapMarkSeenSyncWorker;", method.definingClass, code)
                val before = method.implementation!!.instructions.toList()
                injectControl("anonymous_stories", mapOf("instant_seen" to listOf(method)))
                val after = method.implementation!!.instructions.toList()
                assertEquals(before.size + 2, after.size, code)
                val at = after.indices.single { (after[it] as? ReferenceInstruction)?.reference?.toString() == call }
                val list = (after[at] as RegisterRangeInstruction).startRegister
                assertEquals(Opcode.INVOKE_STATIC_RANGE, after[at].opcode, code)
                assertEquals(1, (after[at] as RegisterRangeInstruction).registerCount, code)
                assertEquals(Opcode.MOVE_RESULT_OBJECT, after[at + 1].opcode, code)
                assertEquals(list, (after[at + 1] as OneRegisterInstruction).registerA, code)
                // The empty list falls into the call, the full list's jump lands on it, and the size asked next is the list's.
                assertEquals(Opcode.SGET_OBJECT, after[at - 1].opcode, code)
                assertEquals(list, (after[at - 1] as OneRegisterInstruction).registerA, code)
                assertEquals(Opcode.IF_NEZ, after[at - 2].opcode, code)
                assertEquals(at, after.branchTarget(at - 2), code)
                assertEquals(before.take(at).map { it.opcode }, after.take(at).map { it.opcode }, code)
                assertEquals(before.drop(at).map { it.opcode }, after.drop(at + 2).map { it.opcode }, code)
                assertEquals(setOf(id), activeProfile.hooks["instant_seen"], code)
                assertEquals(listOf(id), findInstantSeen(classes).map { it.hookId() }, code)
            }
        } finally {
            activeProfile = SYNTHETIC_PROFILE
        }
    }
}
