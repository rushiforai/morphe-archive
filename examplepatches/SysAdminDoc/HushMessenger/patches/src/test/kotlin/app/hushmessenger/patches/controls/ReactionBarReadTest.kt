package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.recordedHooks
import app.hushmessenger.patches.stockApksByProfile
import org.junit.jupiter.api.Tag

private const val CAPABILITIES = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;"
private const val REACTION_MODEL = "Lcom/facebook/xapp/messaging/reactions/model/Reaction;"
private const val REACTION_ADD = "A9o($CAPABILITIES${REACTION_MODEL}Ljava/lang/Boolean;Ljava/lang/Long;Ljava/lang/Long;Ljava/lang/String;Ljava/lang/String;)V"
private const val MAILBOX_SENDER = "Lfixture/ReactionBarMailbox;"
private const val ENCRYPTED_SENDER = "Lfixture/ReactionBarEncrypted;"
private const val RELAY_SENDER = "Lfixture/ReactionBarRelay;"
internal const val SYNTHETIC_REACTION_BAR = "$MAILBOX_SENDER->$REACTION_ADD"
internal const val SYNTHETIC_REACTION_BAR_E2EE = "$ENCRYPTED_SENDER->$REACTION_ADD"

/** A sender's add cut down: the removal flag it logs, then the reaction handed to its own send. */
private fun reactionBarSend(id: String, registers: Int, head: String = "", flag: String = "is_removal", flags: Int = AccessFlags.PUBLIC.value) =
    fixtureMethod(id, """
        $head
        const-string v0, "$flag"
        move-object/from16 v1, p0
        move-object/from16 v2, p2
        invoke-virtual {v1, v2}, ${id.substringBefore("->")}->A00($REACTION_MODEL)V
        return-void
    """.trimIndent(), registers, flags)

/**
 * The Mailbox sender with `this` in v4, the encrypted one with it in v16 the way 590's are past v15, and a sender that
 * only passes the reaction on and logs nothing.
 */
internal fun reactionBarFixture(
    sends: List<MutableMethod> = listOf(reactionBarSend(SYNTHETIC_REACTION_BAR, 12), reactionBarSend(SYNTHETIC_REACTION_BAR_E2EE, 24)),
): List<MutableClass> = (sends + fixtureMethod("$RELAY_SENDER->$REACTION_ADD", "return-void", 8))
    .groupBy { it.definingClass }.map { (owner, methods) -> fixtureClass(owner, methods) }

class ReactionBarReadTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    private fun MutableMethod.code() = implementation!!.instructions.toList()

    @Test fun theTwoSendersThatSendAReactionThemselvesAreFound() {
        val classes = reactionBarFixture()
        assertEquals(listOf(SYNTHETIC_REACTION_BAR, SYNTHETIC_REACTION_BAR_E2EE), findReactionBarRead(classes).map { it.hookId() })
        // Discovery finds the same two.
        assertEquals(listOf(SYNTHETIC_REACTION_BAR, SYNTHETIC_REACTION_BAR_E2EE), findControls(classes)[REACTION_BAR_READ].orEmpty().map { it.hookId() })
        validateControls(findControls(classes), setOf(REACTION_BAR_READ))
    }

    @Test fun theSenderGoesToTheExtensionBeforeTheReactionLeaves() {
        val sends = findReactionBarRead(reactionBarFixture()).map { it as MutableMethod }
        assertTrue(sends.any { it.parameterRegister(0) > 15 }, "one sender's `this` sits above v15, so only the range form can pass it")
        for (method in sends) {
            val before = method.code()
            injectControl("hide_read_receipts", mapOf(REACTION_BAR_READ to listOf(method)))
            val code = method.code()
            val call = code[0] as RegisterRangeInstruction
            assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode, method.hookId())
            assertEquals(REACTION_BAR_READ_CALL, (call as ReferenceInstruction).reference.toString())
            assertEquals(method.parameterRegister(0), call.startRegister)
            assertEquals(1, call.registerCount)
            assertEquals(before.map { it.opcode }, code.drop(1).map { it.opcode })
            // A second pass changes nothing.
            injectControl("hide_read_receipts", mapOf(REACTION_BAR_READ to listOf(method)))
            assertEquals(code, method.code())
        }
    }

    @Test fun aMethodThatDoesntSendTheReactionItselfIsNeitherFoundNorHooked() {
        val shorter = "$MAILBOX_SENDER->A9o($CAPABILITIES${REACTION_MODEL}Ljava/lang/Boolean;Ljava/lang/Long;Ljava/lang/String;Ljava/lang/String;)V"
        val cases = mapOf(
            "another flag" to reactionBarSend(SYNTHETIC_REACTION_BAR, 12, flag = "is_removed"),
            "a static add" to reactionBarSend(SYNTHETIC_REACTION_BAR, 12, flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            "another parameter list" to reactionBarSend(shorter, 12),
        )
        for ((case, method) in cases) {
            val classes = listOf(fixtureClass(method.definingClass, listOf(method)))
            assertEquals(emptyList(), findReactionBarRead(classes).map { it.hookId() }, case)
            assertEquals(emptyList(), findControls(classes)[REACTION_BAR_READ].orEmpty().map { it.hookId() }, case)
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl("hide_read_receipts", mapOf(REACTION_BAR_READ to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
    }

    @Test fun aSenderThatJumpsBackToItsStartIsRefusedBeforeAnyEdit() {
        val method = reactionBarSend(SYNTHETIC_REACTION_BAR, 12, head = ":top\nif-eqz p3, :top")
        val before = method.code()
        val failure = assertFailsWith<PatchException> { injectControl("hide_read_receipts", mapOf(REACTION_BAR_READ to listOf(method))) }
        assertTrue(failure.message!!.contains("jumps back to its start"), failure.message)
        assertEquals(before, method.code())
    }

    /** Each build's Mailbox and encrypted senders, by the ids the profile records, take the call at their start. */
    @Tag("native") @Test fun everySupportedBuildHandsBothReactionSendersOver() {
        try {
            for (apk in stockApksByProfile()) {
                val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
                activeProfile = controlProfileFor(code)
                val classes = StockFixtureCache.classes(apk)
                val ids = activeProfile.hooks.getValue("reaction_bar_read")
                val sends = recordedHooks(apk, "reaction_bar_read")
                assertEquals(2, sends.size, code)
                // Both implement the same interface method, whatever name the build gives it (590 A9o, 591 A9l).
                assertEquals(1, sends.map { it.name }.toSet().size, code)
                assertTrue(sends.all { it.parameterTypes.size == 7 && it.isReactionBarSend() }, code)
                for (send in sends) {
                    val method = MutableMethod(send)
                    val before = method.implementation!!.instructions.map { it.opcode }
                    injectControl("hide_read_receipts", mapOf("reaction_bar_read" to listOf(method)))
                    val first = method.implementation!!.instructions.first()
                    assertEquals(Opcode.INVOKE_STATIC_RANGE, first.opcode, code)
                    assertEquals("Lapp/hushmessenger/extension/Settings;->reactionSentBy(Ljava/lang/Object;)V",
                        (first as ReferenceInstruction).reference.toString(), code)
                    assertEquals(method.parameterRegister(0), (first as RegisterRangeInstruction).startRegister, code)
                    assertEquals(1, first.registerCount, code)
                    assertEquals(before, method.implementation!!.instructions.drop(1).map { it.opcode }, code)
                }
                assertEquals(ids, activeProfile.hooks["reaction_bar_read"], code)
                assertEquals(ids, findReactionBarRead(classes).map { it.hookId() }.toSet(), code)
            }
        } finally {
            activeProfile = SYNTHETIC_PROFILE
        }
    }
}
