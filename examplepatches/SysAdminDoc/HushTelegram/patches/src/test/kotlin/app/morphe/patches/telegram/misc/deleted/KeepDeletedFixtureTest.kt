/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.deleted

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.telegram.misc.apps.SECRET_HELPER
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.time.EDITED_MESSAGE
import app.morphe.patches.telegram.misc.time.FAST_DATE_FORMAT
import app.morphe.patches.telegram.misc.time.MESSAGE_TIME_SHOWN
import app.morphe.patches.telegram.misc.time.messageTimePatch
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy

private const val OBJECT = "Ljava/lang/Object;"
/** The sparse array's put: (Object, long) on 13.3, androidx's own (long, Object) on 13.4. */
private val CLEANUP_PUTS = listOf(listOf(OBJECT, "J"), listOf("J", OBJECT))
private const val MESSAGES_STORAGE = "Lorg/telegram/messenger/MessagesStorage;"
/** The options for how kept and edited messages look, and the bots one, each with its own row. */
private val LOOKS = listOf("editedMark", "fadeKept", "keepDeletedSkipBots")

/** The update loop, the push deletion, the bubble's time measuring and the runtime. */
class KeepDeletedFixtureTest {
    private fun shape(i: Instruction): List<Any?> {
        val opcode = if (i.opcode == Opcode.GOTO_16 || i.opcode == Opcode.GOTO_32) Opcode.GOTO else i.opcode
        return listOf(opcode, i.namedRegisters(), i.controlRef())
    }

    /** [after] with the [size] instructions at each of [starts] taken out. */
    private fun without(after: List<Instruction>, starts: List<Int>, size: Int): List<List<Any?>> =
        after.indices.filter { i -> starts.none { i >= it && i < it + size } }.map { shape(after[it]) }

    @Test fun `each deletion is asked about first and the stock code follows unchanged`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            // The label rides the shared time hook, which patches first, without Message times with seconds.
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val plan = context.resolveKeepDeleted()
            assertEquals("$name: the cleanup's sparse array is the one the update loop fills", sparseType(build),
                context.requireNotificationCleanup(plan.updates))

            val updatesBefore = plan.updates.controlBody().map(::shape)
            val pushBefore = plan.push.controlBody().map(::shape)
            val measureBefore = plan.measure.controlBody().map(::shape)
            val startBefore = plan.start.controlBody().map(::shape)
            // 13.2 formats the time in a helper the measuring calls; up to 13.1 the measuring formats it.
            val same = plan.start === plan.measure
            assertEquals("$name: two collections of deleted IDs", 2, plan.branches.size)
            assertEquals("$name: the user branch comes first", listOf("userUpdate", "channelUpdate"), plan.branches.sortedBy { it.insertAt }.map { it.hook })
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { keepDeletedPatch.execute(context) })

            // The update loop: the same eight instructions in front of each branch's work.
            val updates = plan.updates.controlBody()
            val group = listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT,
                Opcode.IF_EQZ, Opcode.MOVE_OBJECT_FROM16, Opcode.GOTO_32, Opcode.NOP)
            assertEquals("$name: ${plan.editsMissing}", null, plan.editsMissing)
            assertEquals("$name: both edit updates", listOf(USER_EDIT, CHANNEL_EDIT), plan.edits.map { it.type })
            assertEquals("$name: eight instructions per branch and three per edit", updatesBefore.size + 16 + 6, updates.size)
            val editStarts = mutableListOf<Int>()
            for (edit in plan.edits) {
                // 13.3.1 reads both edits' new message into the same register, so the hook is told apart by the read before it.
                val start = updates.indices.single { i ->
                    updates[i].controlRef() == "$KEEP_EDITS->edited(Ljava/lang/Object;Ljava/lang/Object;)V" &&
                        updates[i - 2].namedRegisters() == listOf(edit.scratch, edit.message) &&
                        updates[i - 3].controlRef() == "${edit.type}->message:Lorg/telegram/tgnet/TLRPC\$Message;"
                } - 2
                editStarts += start
                assertEquals("$name: ${edit.type} instructions", listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC_RANGE),
                    (start until start + 3).map { updates[it].opcode })
                assertEquals("the controller is this, in the register after", listOf(edit.scratch + 1, plan.updates.localRegisterCount()),
                    updates[start + 1].namedRegisters())
                assertEquals(listOf(edit.scratch, edit.scratch + 1), updates[start + 2].namedRegisters())
                // Read independently: the hook follows the read of the edit's new message, right after its cast.
                assertEquals("$name: ${edit.type}", Opcode.IGET_OBJECT, updates[start - 1].opcode)
                assertEquals("${edit.type}->message:Lorg/telegram/tgnet/TLRPC\$Message;", updates[start - 1].controlRef())
                assertEquals(edit.message, updates[start - 1].namedRegisters().first())
                assertEquals(edit.type, updates[start - 2].controlRef())
                val flow = ControlFlow.of(plan.updates)
                assertTrue("$name: ${edit.type} only the read leads into the hook", flow.normal.indices.none { from ->
                    from != start - 1 && start in flow.normal[from]
                })
            }
            val starts = mutableListOf<Int>()
            for (branch in plan.branches) {
                val call = updates.indices.single { updates[it].controlRef() == "$KEEP_DELETED->${branch.hook}(Ljava/lang/Object;Ljava/lang/Object;)Z" }
                val start = call - 2
                starts += start
                assertEquals("$name: ${branch.hook} instructions", group, (start until start + 8).map { updates[it].opcode })
                assertEquals(listOf(branch.scratch, branch.update), updates[start].namedRegisters())
                assertEquals("the controller is this, in the register after", listOf(branch.scratch + 1, plan.updates.localRegisterCount()), updates[start + 1].namedRegisters())
                assertEquals(listOf(branch.scratch, branch.scratch + 1), updates[call].namedRegisters())
                assertEquals(listOf(branch.scratch), updates[start + 3].namedRegisters())
                assertEquals(listOf(branch.source, branch.dest), updates[start + 5].namedRegisters())
                val flow = ControlFlow.of(plan.updates)
                assertEquals("$name: ${branch.hook} no answer runs the stock code", listOf(start + 5, start + 7), flow.normal[start + 4].sorted())
                val carryOn = flow.normal[start + 6].single()
                assertEquals("$name: ${branch.hook} an answer carries on with the loop's own trailing moves",
                    updatesBefore[branch.tailStart], shape(updates[carryOn]))
            }
            val loopHooks = starts.associateWith { 8 } + editStarts.associateWith { 3 }
            assertEquals("$name: the loop's own code is unchanged", updatesBefore,
                updates.indices.filter { i -> loopHooks.none { (start, size) -> i >= start && i < start + size } }.map { shape(updates[it]) })

            // The push deletion answers first and returns when the extension took it over.
            val push = plan.push.controlBody()
            assertEquals("$name: five instructions", pushBefore.size + 5, push.size)
            assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID, Opcode.NOP), push.take(5).map { it.opcode })
            // 13.2 kept the push deletion with the IDs moved last, so the hook is the one in that order.
            assertTrue("$name: the IDs come last", plan.pushIdsLast)
            assertEquals("$KEEP_DELETED->pushIdsLast(Ljava/lang/Object;JJLjava/util/ArrayList;)Z", push[0].controlRef())
            val first = plan.push.localRegisterCount()
            assertEquals("$name: this and the three parameters, in a range", (first..first + 5).toList(), push[0].namedRegisters())
            assertEquals(listOf(plan.pushResult), push[1].namedRegisters())
            assertEquals("$name: no answer runs the stock deletion", listOf(3, 4), ControlFlow.of(plan.push).normal[2].sorted())
            assertEquals("$name: the push deletion is unchanged", pushBefore, without(push, listOf(0), 5))

            // The bubble's time measuring is told the message first, and still formats through the time hook.
            val measure = plan.measure.controlBody()
            val red = plan.red!!
            assertEquals("$name: ${plan.redMissing}", null, plan.redMissing)
            val returns = measureBefore.indices.filter { measureBefore[it][0] == Opcode.RETURN_VOID }
            assertEquals("$name: every return of the measuring paints", returns, red.returns.map { it.index })
            assertEquals("$name: one instruction, and five in front of each return", measureBefore.size + (if (same) 1 else 0) + 5 * returns.size, measure.size)
            val formatted = plan.start.controlBody()
            assertEquals("$KEEP_DELETED->measuring(Ljava/lang/Object;)V", formatted[0].controlRef())
            assertEquals(listOf(plan.measuredMessage), formatted[0].namedRegisters())
            if (!same) {
                assertEquals("$name: the time formatting is unchanged", startBefore, withoutLook(formatted.drop(1)).map(::shape))
                // Read independently: the measuring hands the formatting its own message in the parameter the hook reads.
                val formatting = "${plan.start.definingClass}->${plan.start.name}("
                val call = measure.single { it.controlRef()?.startsWith(formatting) == true && it.opcode == Opcode.INVOKE_STATIC }
                val parameter = plan.measuredMessage - plan.start.localRegisterCount()
                val passed = call.namedRegisters()[parameter]
                val own = plan.measure.localRegisterCount() + 1
                assertTrue("$name: the measured message is the measuring's own", passed == own || measureBefore.any {
                    it[0] == Opcode.MOVE_OBJECT_FROM16 && it[1] == listOf(passed, own) })
                assertEquals("$name: a message", MESSAGE_OBJECT, plan.start.origParameterTypes[parameter])
            }
            // Read independently: the one CharSequence field of the bubble the measuring writes.
            val field = measureBefore.filter { it[0] == Opcode.IPUT_OBJECT }.map { it[2] as String }
                .filter { it.startsWith("${plan.measure.definingClass}->") && it.endsWith(":Ljava/lang/CharSequence;") }.distinct()
            assertEquals("$name: the time text", listOf(red.field), field)
            val paints = measure.indices.filter { measure[it].controlRef() == PAINTED }
            assertEquals("$name: one paint per return", returns.size, paints.size)
            val self = plan.measure.localRegisterCount()
            val inserted = mutableListOf<Int>()
            for ((call, at) in paints.zip(red.returns.sortedBy { it.index })) {
                val start = call - 2
                inserted += start
                assertEquals("$name: paint at ${at.index}", listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC,
                    Opcode.MOVE_RESULT_OBJECT, Opcode.IPUT_OBJECT, Opcode.RETURN_VOID), (start..start + 5).map { measure[it].opcode })
                assertEquals("this, copied low", listOf(at.bubble, self), measure[start].namedRegisters())
                assertEquals(listOf(at.text, at.bubble), measure[start + 1].namedRegisters())
                assertEquals(red.field, measure[start + 1].controlRef())
                assertEquals(listOf(at.text), measure[call].namedRegisters())
                assertEquals(listOf(at.text, at.bubble), measure[start + 4].namedRegisters())
                assertEquals(red.field, measure[start + 4].controlRef())
                assertTrue("$name: v0 to v15", at.bubble <= 15 && at.text <= 15 && at.bubble != at.text)
            }
            val sizes = inserted.associateWith { 5 } + (if (same) mapOf(0 to 1) else emptyMap())
            assertEquals("$name: the time measuring is unchanged", measureBefore,
                measure.indices.filter { i -> sizes.none { (begin, size) -> i >= begin && i < begin + size } }.map { shape(measure[it]) })
            val flow = ControlFlow.of(plan.measure)
            for (begin in inserted) {
                assertTrue("$name: whatever reached the return reaches the paint", flow.normal.indices.none { from ->
                    from !in begin..begin + 5 && begin + 5 in flow.normal[from]
                })
            }
            assertTrue("$name: its times still go through the extension", formatted.any { it.controlRef() == MESSAGE_TIME_SHOWN })

            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepDeleted" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
            val painted = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "redDeletedLabel" }.controlBody()
            assertEquals(1L, (painted.first() as WideLiteralInstruction).wideLiteral)
            val history = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepEditHistory" }.controlBody()
            assertEquals(1L, (history.first() as WideLiteralInstruction).wideLiteral)
            val timed = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepTimedMedia" }.controlBody()
            assertEquals("$name: the timed media switch shows", 1L, (timed.first() as WideLiteralInstruction).wideLiteral)
            val secretTimed = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepSecretTimed" }.controlBody()
            assertEquals("$name: the secret chat timer switch shows", 1L, (secretTimed.first() as WideLiteralInstruction).wideLiteral)
            // So does its line about the other person's deletes, handed over where they're carried out (#120).
            val secretDeletes = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepSecretDeletes" }.controlBody()
            assertEquals("$name: the secret chat deletes line shows", 1L, (secretDeletes.first() as WideLiteralInstruction).wideLiteral)
            val pending = context.tgMutableClassDefBy(SECRET_HELPER).methods.single { it.origName == "processPendingEncMessages" }.controlBody()
            assertEquals("$name: the waiting deletes go over first", listOf(SECRET_PENDING, SECRET_DELETES), pending.take(2).map { it.controlRef() })
            // And its line about a whole secret chat they delete, asked about before Telegram deletes it (#82).
            val secretHistory = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepSecretHistory" }.controlBody()
            assertEquals("$name: the deleted secret chat line shows", 1L, (secretHistory.first() as WideLiteralInstruction).wideLiteral)
            val update = context.tgMutableClassDefBy(SECRET_HELPER).methods.single { it.origName == "processUpdateEncryption" }.controlBody()
            assertEquals("$name: the deleted chat flag is asked about once", 1, update.count { it.controlRef() == SECRET_HISTORY })
            // And its line about a secret chat's history they clear for both, asked about before Telegram empties it (#82).
            val secretCleared = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepSecretCleared" }.controlBody()
            assertEquals("$name: the cleared secret chat line shows", 1L, (secretCleared.first() as WideLiteralInstruction).wideLiteral)
            // processDecryptedObject, which Plus keeps no name for: the one method that checks for a cleared history
            // (sending one builds the same action, so the check is what tells it apart).
            val decrypted = context.tgMutableClassDefBy(SECRET_HELPER).methods.map { it.controlBody() }
                .single { body -> body.any { it.opcode == Opcode.INSTANCE_OF && it.controlRef() == "Lorg/telegram/tgnet/TLRPC\$TL_decryptedMessageActionFlushHistory;" } }
            assertEquals("$name: the cleared history is asked about once", 1,
                decrypted.count { it.controlRef() == "$KEEP_SECRET_TIMED->historyCleared(Ljava/lang/Object;J)Z" })
            // A group or channel that removes you stays, and so does its chat list row (#71).
            val removed = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepRemovedChats" }.controlBody()
            assertEquals("$name: the removed chats switch shows", 1L, (removed.first() as WideLiteralInstruction).wideLiteral)
            val controller = context.tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.flatMap { it.controlBody() }
            assertEquals("$name: both removals ask first", 2, controller.count { it.controlRef() == REMOVED_REMOVING })
            assertEquals("$name: the whole delete tells first", 1, controller.count { it.controlRef() == REMOVED_DELETING })
            // Message times with seconds wasn't picked, so its switch stays hidden (#49).
            val seconds = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "messageSeconds" }.controlBody()
            assertEquals("$name: no seconds switch without its patch", 0L, (seconds.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `an edit read that moved leaves the edit history out and keeps the rest`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val known = context.resolveKeepDeleted()
            // The channel edit's cast goes, so its message read no longer follows it.
            val cast = known.edits.single { it.type == CHANNEL_EDIT }.insertAt - 2
            assertEquals(CHANNEL_EDIT, known.updates.controlBody()[cast].controlRef())
            known.updates.replaceInstruction(cast, "nop")
            val before = known.updates.controlBody().map(::shape)
            val warnings = PatchLogCapture.warnings { keepDeletedPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "isn't cast right before its message is read" in warnings.single() && "without Keep edit history" in warnings.single())
            val updates = known.updates.controlBody()
            assertEquals("$name: only the deletion hooks", before.size + 16, updates.size)
            assertTrue("$name: no edit hook at all", updates.none { it.controlRef()?.startsWith(KEEP_EDITS) == true })
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods
            assertEquals(1L, (status.single { it.origName == "keepDeleted" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
            assertEquals(0L, (status.single { it.origName == "keepEditHistory" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a moved timed media place leaves that switch out and keeps the rest`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val emptying = context.resolveKeepTimedMedia().sites.single { it.what == "stored media emptying" }.method
            context.tgMutableClassDefBy(emptying.definingClass).methods.removeAll { it.name == "run" }
            val warnings = PatchLogCapture.warnings { keepDeletedPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "stored media emptying" in warnings.single() && "without Keep view-once and timed media" in warnings.single())
            val played = context.tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.single { it.origName == "markMessageContentAsRead" }
            assertTrue("$name: no timed media hook", played.controlBody().none { it.controlRef()?.startsWith(KEEP_TIMED_MEDIA) == true })
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods
            assertEquals(1L, (status.single { it.origName == "keepDeleted" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
            assertEquals(1L, (status.single { it.origName == "keepEditHistory" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
            assertEquals(0L, (status.single { it.origName == "keepTimedMedia" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a moved self-destruct timer leaves that switch out and keeps the rest`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val timer = context.resolveKeepSecretTimed().method!!
            context.tgMutableClassDefBy(timer.definingClass).methods.removeAll { it.name == "run" }
            val warnings = PatchLogCapture.warnings { keepDeletedPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "self-destruct timer" in warnings.single() &&
                "without Keep self-destructing secret chat messages" in warnings.single())
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods
            assertEquals(1L, (status.single { it.origName == "keepDeleted" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
            assertEquals(1L, (status.single { it.origName == "keepTimedMedia" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
            assertEquals(0L, (status.single { it.origName == "keepSecretTimed" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a moved can't-open alert leaves Keep chats you're removed from out and keeps the rest`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            context.breakRemovedAlertCheck()
            val warnings = PatchLogCapture.warnings { keepDeletedPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "isn't checked right after" in warnings.single() &&
                warnings.single().endsWith("The patch goes on without Keep chats you're removed from."))
            val controller = context.tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.flatMap { it.controlBody() }
            assertTrue("$name: no removal hook", controller.none { it.controlRef()?.startsWith(KEEP_REMOVED) == true })
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods
            assertEquals(1L, (status.single { it.origName == "keepDeleted" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
            assertEquals(1L, (status.single { it.origName == "keepSecretTimed" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
            assertEquals(0L, (status.single { it.origName == "keepRemovedChats" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a time text that can't be found leaves the label in the time's own color and keeps the rest`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val known = context.resolveKeepDeleted()
            val field = known.red!!.field
            // Built in a local instead of the field, so the measuring writes no time text of its own.
            known.measure.controlBody().indices.filter { known.measure.controlBody()[it].let { i -> i.opcode == Opcode.IPUT_OBJECT && i.controlRef() == field } }
                .forEach { known.measure.replaceInstruction(it, "nop") }
            val before = known.measure.controlBody().map(::shape)
            val warnings = PatchLogCapture.warnings { keepDeletedPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), "no longer keeps its time text in one field" in warnings.single() && "own color" in warnings.single())
            val measure = known.measure.controlBody()
            assertEquals("$name: only the measuring call", before.size + (if (known.start === known.measure) 1 else 0), measure.size)
            assertEquals("$KEEP_DELETED->measuring(Ljava/lang/Object;)V", known.start.controlBody()[0].controlRef())
            assertTrue(measure.none { it.controlRef() == PAINTED })
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods
            assertEquals(1L, (status.single { it.origName == "keepDeleted" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
            assertEquals(0L, (status.single { it.origName == "redDeletedLabel" }.controlBody().first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a changed notification cleanup or sparse array refuses before any edit`() {
        val changes = linkedMapOf<String, (BytecodePatchContext, String) -> Unit>(
            "missing cleanup" to { context, _ ->
                context.tgMutableClassDefBy(NOTIFICATIONS).methods.removeAll { it.origName == NOTIFICATION_CLEANUP }
            },
            "static cleanup" to { context, _ ->
                val cleanup = context.tgMutableClassDefBy(NOTIFICATIONS).methods.single { it.origName == NOTIFICATION_CLEANUP }
                cleanup.accessFlags = cleanup.accessFlags or AccessFlags.STATIC.value
            },
            "no put" to { context, sparse ->
                context.tgMutableClassDefBy(sparse).methods.removeAll { it.parameterTypes.map(CharSequence::toString) in CLEANUP_PUTS && it.origReturnType == "V" }
            },
            "two puts" to { context, sparse ->
                val owner = context.tgMutableClassDefBy(sparse)
                val put = owner.methods.single { it.parameterTypes.map(CharSequence::toString) in CLEANUP_PUTS && it.origReturnType == "V" }
                owner.methods.add(ImmutableMethod(sparse, "putAgain", put.parameters, put.returnType, put.accessFlags, put.annotations,
                    put.hiddenApiRestrictions, put.implementation).toMutable())
            },
            "no empty constructor" to { context, sparse ->
                context.tgMutableClassDefBy(sparse).methods.removeAll { it.origName == "<init>" && it.parameterTypes.isEmpty() }
            },
            "update loop uses another put" to { context, sparse ->
                val owner = context.tgMutableClassDefBy(sparse)
                val put = owner.methods.single { it.parameterTypes.map(CharSequence::toString) in CLEANUP_PUTS && it.origReturnType == "V" }
                owner.methods.remove(put)
                owner.methods.add(ImmutableMethod(sparse, "renamedPut", put.parameters, put.returnType, put.accessFlags, put.annotations,
                    put.hiddenApiRestrictions, put.implementation).toMutable())
            },
        )
        for (build in Fixtures.declaredBuilds()) for ((change, mutate) in changes) {
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            mutate(context, sparseType(build))
            val before = context.tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.associate { it.toString() to it.controlBody().map(::shape) }
            val failure = assertThrows("${build.name}: $change", PatchException::class.java) { keepDeletedPatch.execute(context) }
            assertTrue("${build.name}: $change refuses for the cleanup: ${failure.message}",
                failure.message.orEmpty().let { "notification cleanup" in it || "sparse array" in it })
            assertEquals("${build.name}: $change leaves the controller as it was", before,
                context.tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.associate { it.toString() to it.controlBody().map(::shape) })
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepDeleted" }.controlBody()
            assertEquals(0L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a bubble on screen is drawn again through its own layout, which only gets the hooks for the bar and the fade`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val plan = context.resolveKeepDeleted()
            val layout = plan.layout
            assertEquals("$name: the bubble's own layout", plan.measure.definingClass, layout.definingClass)
            assertEquals("$name: it's handed the message and its album", listOf(MESSAGE_OBJECT, GROUPED_MESSAGES),
                layout.origParameterTypes.take(2))

            // Read independently: the bubble's one method that reads the mark, before it measures the time, and clears it.
            val bubble = context.tgMutableClassDefBy(layout.definingClass)
            val readers = bubble.methods.filter { m -> m.controlBody().any { it.opcode == Opcode.IGET_BOOLEAN && it.controlRef() == FORCE_UPDATE } }
            assertEquals("$name: one method reads the mark", listOf(layout.name), readers.map { it.name })
            val body = layout.controlBody()
            val read = body.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN && it.controlRef() == FORCE_UPDATE }
            val measured = "${plan.measure.definingClass}->${plan.measure.name}($MESSAGE_OBJECT)V"
            assertTrue("$name: the mark is read before the time is measured", read in 0 until body.indexOfFirst { it.controlRef() == measured })
            assertTrue("$name: and cleared", body.any { it.opcode == Opcode.IPUT_BOOLEAN && it.controlRef() == FORCE_UPDATE })

            // Telegram's own storage posts the event, read here off the fixture's NotificationCenter,
            // with the replaced message's chat, then the messages.
            val found = context.storageReplacedPost()
            assertNotNull("$name: the storage's replaced messages post", found)
            val (host, post) = found!!
            val replace = host.controlBody()
            val value = FixtureDex.classes(build, setOf(NOTIFICATION_CENTER)).getValue(NOTIFICATION_CENTER).fields
                .single { it.origName == "replaceMessagesObjects" }.initialValue.let { (it as? IntEncodedValue)?.value }
            val id = replace[post].namedRegisters()[1]
            val event = (post - 1 downTo 0).first { replace[it].opcode.setsRegister() && replace[it].namedRegisters().firstOrNull() == id }
            assertTrue("$name: the post is handed the event", replace[event].controlRef() == REPLACE_MESSAGES ||
                (value != null && (replace[event] as? NarrowLiteralInstruction)?.narrowLiteral == value))
            val chat = (post - 1 downTo 0).first { replace[it].controlRef() in DIALOG_ID_READS }
            assertTrue("$name: chat $chat, post $post", replace.subList(chat, post).none { it.opcode == Opcode.RETURN_VOID })

            val before = layout.controlBody().map(::shape)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { keepDeletedPatch.execute(context) })
            assertEquals("$name: only the edits bar's and the fade's hooks are in the layout", before, withoutBar(layout.controlBody()))
        }
    }

    /** [body] without what the look of kept and edited messages puts in. */
    private fun withoutLook(body: List<Instruction>): List<Instruction> {
        val put = body.indices.flatMap { at ->
            when (body[at].controlRef()) {
                EDITED_MARK, FADED -> at..at + 1
                SHOWING -> at..at
                else -> IntRange.EMPTY
            }
        }.toSet()
        return body.filterIndexed { at, _ -> at !in put }
    }

    @Test fun `your word for edited and the fade go in where Telegram reads its word, lays out a bubble and sets its strength`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val plan = context.resolveKeepDeleted()
            val bubble = context.tgMutableClassDefBy(plan.layout.definingClass)
            val strength = bubble.methods.single { it.name == "setAlpha" && it.parameterTypes.map(CharSequence::toString) == listOf("F") }
            val strengthBefore = strength.controlBody().map(::shape)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { keepDeletedPatch.execute(context) })

            // Telegram's word is read, goes over, and what comes back is what the time text starts with.
            val format = plan.start.controlBody()
            val asked = format.indices.single { format[it].controlRef() == EDITED_MARK }
            val word = format[asked].namedRegisters().single()
            assertEquals("$name: read right before", listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT_OBJECT),
                (asked - 1..asked + 1).map { format[it].opcode })
            assertEquals("$name: one register all the way", listOf(listOf(word), listOf(word)), listOf(asked - 1, asked + 1).map { format[it].namedRegisters() })
            assertEquals("$name: it's Telegram's word for edited", EDITED_MESSAGE, format.take(asked - 1).last { it.controlRef() != null &&
                it.opcode !in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) }.controlRef())
            val next = format.drop(asked + 2).first { word in it.namedRegisters() }
            assertTrue("$name: the text starts with it: ${next.controlRef()}", next.controlRef()?.contains("StringBuilder;->") == true)
            assertTrue("$name: only the read leads into the hook", ControlFlow.of(plan.start).normal.let { flow ->
                flow.indices.none { from -> from != asked - 1 && asked in flow[from] }
            })

            // Every way out of the layout says which message the bubble shows.
            val layout = plan.layout.controlBody()
            val ends = layout.indices.filter { layout[it].opcode == Opcode.RETURN_VOID }
            assertTrue("$name: it returns", ends.isNotEmpty())
            val self = plan.layout.localRegisterCount()
            val flow = ControlFlow.of(plan.layout).normal
            for (end in ends) {
                assertEquals("$name: told at $end", SHOWING, layout[end - 1].controlRef())
                assertEquals("$name: the bubble and its message", listOf(self, self + 1), layout[end - 1].namedRegisters())
                assertTrue("$name: nothing jumps past it", flow.indices.none { from -> from != end - 1 && end in flow[from] })
            }
            assertEquals("$name: and nowhere else", ends.size, layout.count { it.controlRef() == SHOWING })

            val patched = strength.controlBody()
            val own = strength.localRegisterCount()
            assertEquals("$name: the strength goes over first", FADED, patched[0].controlRef())
            assertEquals(listOf(own, own + 1), patched[0].namedRegisters())
            assertEquals("$name: and comes back in its place", listOf(Opcode.MOVE_RESULT, listOf(own + 1), null), shape(patched[1]))
            assertEquals("$name: Telegram's own setAlpha follows", strengthBefore, patched.drop(2).map(::shape))
            for (status in LOOKS) assertEquals("$name: $status", 1L, context.shows(status))
        }
    }

    @Test fun `a look that can't go in leaves its own row out and keeps the others`() {
        val peer = "Lorg/telegram/tgnet/TLRPC\$Peer;"
        for ((build, status) in Fixtures.declaredBuilds().zip(LOOKS)) {
            val name = "${build.name} $status"
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val plan = context.resolveKeepDeleted()
            val bubble = context.tgMutableClassDefBy(plan.layout.definingClass)
            when (status) {
                "editedMark" -> {
                    val body = plan.start.controlBody()
                    plan.start.replaceInstruction(body.indices.single { body[it].controlRef() == EDITED_MESSAGE } + 2, "nop")
                }
                "fadeKept" -> assertTrue(bubble.methods.removeIf { it.name == "setAlpha" })
                // The edit history reads a user's bot flag too, so it's the sender's ID that goes.
                else -> assertTrue(context.tgMutableClassDefBy(peer).let { sender -> sender.fields.removeIf { it.origName == "user_id" } })
            }
            val warnings = PatchLogCapture.warnings { keepDeletedPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), when (status) {
                "editedMark" -> "without your own word for edited" in warnings.single()
                "fadeKept" -> "without Fade deleted messages" in warnings.single()
                else -> "without Leave out messages from bots" in warnings.single()
            })
            for (look in LOOKS) assertEquals("$name: $look", if (look == status) 0L else 1L, context.shows(look))
            assertEquals("$name: the edited word", if (status == "editedMark") 0 else 1, plan.start.controlBody().count { it.controlRef() == EDITED_MARK })
            assertEquals("$name: a layout with no fade says nothing", status != "fadeKept", plan.layout.controlBody().any { it.controlRef() == SHOWING })
            assertEquals("$name: and messages are still kept", 1L, context.shows("keepDeleted"))
        }
    }

    /** [body] without what the edits bar and the fade put in, and without the empty instructions around it. */
    private fun withoutBar(body: List<Instruction>): List<List<Any?>> {
        val put = body.indices.flatMap { at ->
            when (body[at].controlRef()) {
                "$EDIT_BAR->offered(${OBJECT}II)I" -> at - 3..at + 2
                "$EDIT_BAR->count(${OBJECT}I)I" -> at - 2..at + 1
                "$EDIT_BAR->label(Ljava/lang/String;)Ljava/lang/String;" -> at..at + 1
                "$EDIT_BAR->pressed($OBJECT)I" -> at..at + 3
                SHOWING -> at..at
                else -> IntRange.EMPTY
            }
        }.toSet()
        return body.indices.filter { it !in put && body[it].opcode != Opcode.NOP }.map { shape(body[it]) }
    }

    /** [method] without empty instructions and without the fade's own call in the layout. */
    private fun stockShapes(method: Method) = method.controlBody().filter { it.opcode != Opcode.NOP && it.controlRef() != SHOWING }.map(::shape)

    private fun BytecodePatchContext.shows(status: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == status }.controlBody().first() as WideLiteralInstruction).wideLiteral

    @Test fun `an edited message borrows the comments bar and Telegram's own comments stay as they were`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val (found, missing) = context.resolveEditBar(context.resolveKeepDeleted().layout)
            assertEquals("$name: every place is there", null, missing)
            val plan = found!!
            val empty = TelegramNames.of(context).resourceId("string", NO_COMMENTS)
            val stock = (plan.texts.map { it.method } + plan.pressed).associateWith(::stockShapes)
            // Read independently: every class that says the bar is empty, and how often.
            val replies = "${plan.bubble}->getRepliesCount()I"
            assertEquals("$name: the layout, the compact bubble and the screen reader", 3, plan.texts.size)
            assertEquals("$name: the layout and one more in the bubble, the third outside it", listOf(plan.bubble, plan.bubble),
                plan.texts.map { it.method.definingClass }.filter { it == plan.bubble })
            assertEquals("$name: every text is taken", plan.texts.map { t -> t.method.controlBody().count { (it as? NarrowLiteralInstruction)?.narrowLiteral == empty } },
                plan.texts.map { it.labels.size })
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { keepDeletedPatch.execute(context) })
            for ((method, before) in stock) assertEquals("$name: ${method.name} keeps Telegram's own code", before, withoutBar(method.controlBody()))

            // The question: the bubble, whether the channel has comments and whether this one is linked, and a yes goes to the bar's part.
            val layout = plan.layout.controlBody()
            val asked = layout.indices.single { layout[it].controlRef() == "$EDIT_BAR->offered(${OBJECT}II)I" }
            assertEquals("$name: asked right before Telegram's own two branches", listOf(Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.IF_EQZ, Opcode.IF_NEZ),
                (asked + 1..asked + 4).map { layout[it].opcode })
            val flow = ControlFlow.of(plan.layout)
            val bar = (flow.normal[asked + 4] - (asked + 5)).single()
            assertEquals("$name: a yes goes where Telegram's own yes goes", listOf(asked + 3, bar), flow.normal[asked + 2].sorted())
            assertTrue("$name: the bar's part counts next", (bar until bar + 40).any { layout[it].controlRef() == replies })
            val own = layout.take(asked).last { it.opcode == Opcode.IGET_BOOLEAN && it.namedRegisters().first() == layout[asked + 3].namedRegisters().single() }
            assertEquals("$name: the bubble, then the two answers",
                listOf(own.namedRegisters()[1], layout[asked + 3].namedRegisters().single(), layout[asked + 4].namedRegisters().single()),
                (asked - 3..asked - 1).map { layout[it].namedRegisters()[1] })

            for (text in plan.texts) {
                val body = text.method.controlBody()
                val counted = body.indices.filter { body[it].controlRef() == "$EDIT_BAR->count(${OBJECT}I)I" }
                assertEquals("$name: ${text.method.name} counts", text.counts.size, counted.size)
                for (call in counted) {
                    assertEquals("$name: ${text.method.name} asks Telegram first", replies, body[call - 4].controlRef())
                    val answer = body[call - 3].namedRegisters().single()
                    assertEquals("$name: the bubble and its answer", listOf(body[call - 4].namedRegisters().first(), answer),
                        listOf(body[call - 2].namedRegisters()[1], body[call - 1].namedRegisters()[1]))
                    assertEquals("$name: and what comes back is what it shows", listOf(answer), body[call + 1].namedRegisters())
                }
                val named = body.indices.filter { body[it].controlRef() == "$EDIT_BAR->label(Ljava/lang/String;)Ljava/lang/String;" }
                assertEquals("$name: ${text.method.name} names", text.labels.size, named.size)
                for (call in named) {
                    assertEquals("$name: right after the text is read", Opcode.MOVE_RESULT_OBJECT, body[call - 1].opcode)
                    assertEquals(body[call - 1].namedRegisters(), body[call].namedRegisters())
                    assertEquals(body[call - 1].namedRegisters(), body[call + 1].namedRegisters())
                }
            }

            // A tap: the bubble goes over first, and only a no opens the comments.
            val tap = plan.pressed.controlBody()
            assertEquals("$EDIT_BAR->pressed($OBJECT)I", tap[0].controlRef())
            assertEquals("$name: the bubble", listOf(plan.pressed.localRegisterCount() + 1), tap[0].namedRegisters())
            assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), (1..3).map { tap[it].opcode })
            assertEquals("$name: a no runs Telegram's own", listOf(3, 4), ControlFlow.of(plan.pressed).normal[2].sorted())
            assertTrue("$name: which opens the comments", tap.drop(4).any { it.controlRef() == COMMENTS_READ })

            // Whether the chat screen takes the bubble's taps, which its class has to be public for.
            val opens = context.tgMutableClassDefBy(EDIT_BAR).methods.single { it.name == "chatOpens" }.controlBody()
            assertEquals("$name: ${opens.map { it.opcode }}", listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.INSTANCE_OF, Opcode.RETURN), opens.map { it.opcode })
            assertEquals(listOf(plan.bubble, plan.delegate, plan.chat, null), opens.map { it.controlRef() })
            assertEquals("$name: the taps class", plan.pressed.definingClass, plan.chat)
            assertTrue("$name: the extension can name it", AccessFlags.PUBLIC.isSet(context.tgMutableClassDefBy(plan.chat).accessFlags))
            assertEquals("$name: the bar shows in the settings", 1L, context.shows("editHistoryBar"))
        }
    }

    @Test fun `a moved comments bar leaves the bar out and keeps the edit history`() {
        class Case(val name: String, val reason: String, val change: (BytecodePatchContext, EditBarPlan) -> Unit)
        val cases = listOf(
            Case("the layout never says it's empty", "no longer says its comments bar is empty") { context, plan ->
                val empty = TelegramNames.of(context).resourceId("string", NO_COMMENTS)
                val body = plan.layout.controlBody()
                body.indices.filter { (body[it] as? NarrowLiteralInstruction)?.narrowLiteral == empty }
                    .forEach { plan.layout.replaceInstruction(it, "const v${body[it].namedRegisters().first()}, 0x7f010203") }
            },
            Case("the chat screen's tap goes elsewhere", "the chat screen's tap on the comments bar") { context, plan ->
                context.tgMutableClassDefBy(plan.chat).methods.removeAll { it === plan.pressed || it.name == plan.pressed.name && it.parameterTypes == plan.pressed.parameterTypes }
            },
            Case("the question is another one", "the bubble's question whether it has a comments bar") { _, plan ->
                val body = plan.layout.controlBody()
                body.indices.filter { body[it].controlRef() == LINKED }.forEach { at ->
                    plan.layout.replaceInstruction(at, "invoke-virtual/range {v${body[at].namedRegisters().first()} .. v${body[at].namedRegisters().first()}}, $MESSAGE_OBJECT->getId()I")
                }
            },
        )
        for (build in Fixtures.declaredBuilds()) for (case in cases) {
            val where = "${build.name} ${case.name}"
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
            val layout = context.resolveKeepDeleted().layout
            val plan = context.resolveEditBar(layout).first!!
            case.change(context, plan)
            val before = plan.texts.map { stockShapes(it.method) }
            val warnings = PatchLogCapture.warnings { keepDeletedPatch.execute(context) }
            assertEquals("$where: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), case.reason in warnings.single() &&
                warnings.single().endsWith("The patch goes on with the edit history in the message menu only."))
            assertEquals("$where: no hook of the bar", before, plan.texts.map { stockShapes(it.method) })
            assertEquals("$where: the history stays", 1L, context.shows("keepEditHistory"))
            assertEquals("$where: the bar's own line doesn't show", 0L, context.shows("editHistoryBar"))
        }
    }

    @Test fun `a moved redraw refuses before any edit`() {
        val changes = linkedMapOf<String, (BytecodePatchContext, Method) -> Unit>(
            "storage no longer posts the replacement" to { context, _ ->
                context.tgMutableClassDefBy(MESSAGES_STORAGE).methods.removeAll {
                    it.origName.startsWith(REPLACE_IF_EXISTS) || it.origName == "replaceMessageIfExists"
                }
            },
            "the bubble has no layout for a marked message" to { context, layout ->
                context.tgMutableClassDefBy(layout.definingClass).methods.removeAll {
                    it.origName == layout.origName && it.parameterTypes.map(CharSequence::toString) == layout.parameterTypes.map(CharSequence::toString)
                }
            },
        )
        for (build in Fixtures.declaredBuilds()) {
            val known = context(build).let { messageTimePatch.execute(it); it.resolveKeepDeleted().layout }
            for ((change, mutate) in changes) {
                val context = context(build)
                assertEquals(emptyList<String>(), PatchLogCapture.warnings { messageTimePatch.execute(context) })
                mutate(context, known)
                val before = context.tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.associate { it.toString() to it.controlBody().map(::shape) }
                val failure = assertThrows("${build.name}: $change", PatchException::class.java) { keepDeletedPatch.execute(context) }
                assertTrue("${build.name}: $change refuses for the redraw: ${failure.message}",
                    failure.message.orEmpty().let { "replaced" in it || "fresh layout" in it })
                assertEquals("${build.name}: $change leaves the controller as it was", before,
                    context.tgMutableClassDefBy(MESSAGES_CONTROLLER).methods.associate { it.toString() to it.controlBody().map(::shape) })
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "keepDeleted" }.controlBody()
                assertEquals(0L, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    private fun context(build: File): BytecodePatchContext {
        val read = KEEP_DELETED_TYPES + KEPT_LOOK_TYPES
        val telegram = FixtureDex.classes(build, read)
        assertEquals("${build.name}: every class the extension reads", read, telegram.keys)
        val sparse = FixtureDex.classes(build, setOf(sparseType(build)))
        assertEquals("${build.name}: the renamed sparse array", setOf(sparseType(build)), sparse.keys)
        val dialog = FixtureDex.classes(build, setOf(TIMED_DIALOG_OBJECT))
        assertEquals("${build.name}: the chat kinds", setOf(TIMED_DIALOG_OBJECT), dialog.keys)
        // The deleting task's runnable too, which the self-destruct timer runs (#82).
        val runnables = (pushRunnables(build, telegram.getValue(MESSAGES_CONTROLLER)) +
            runnablesOf(build, telegram.getValue(MESSAGES_CONTROLLER), "checkDeletingTask") +
            replaceRunnables(build, telegram.getValue(MESSAGES_STORAGE))).distinctBy { it.type }
        // The bubble and time hosts, the chat that opens and expires timed media, and what empties it from storage.
        val hosts = FixtureDex.classesWhere(build, { true }) { m ->
            m.origDefiningClass == FAST_DATE_FORMAT || m.controlBody().any { it.controlRef().let { ref ->
                ref == EDITED_MESSAGE || ref == TIMED_OPENED || ref in TIMED_SHOW_ONCE_CALLS
            } || it.controlString() == TIMED_EMPTY_QUERY }
        }.filter { it.origType !in telegram.keys && it.origType !in sparse.keys && it.origType != TIMED_DIALOG_OBJECT }
            .distinctBy { it.type }.filter { host -> runnables.none { it.type == host.type } }.map(ImmutableClassDef::of)
        // The comments bar's own classes: what says it's empty, and the chat screen's tap on it (#137).
        val bar = FixtureDex.classesWhere(build, { true }) { m ->
            val empty = TelegramNames.ambient?.resourceId("string", NO_COMMENTS)
            m.controlBody().let { body -> body.any { it.controlRef() == COMMENTS_READ } && m.parameterTypes.size == 1 && m.returnType == "V" ||
                body.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == empty } && body.any { it.controlRef()?.endsWith("->getRepliesCount()I") == true } }
        }.map(ImmutableClassDef::of)
        // And what Keep chats you're removed from reads (#71), and where a secret chat's deletes wait (#120).
        val secret = FixtureDex.classes(build, setOf(SECRET_HELPER))
        assertEquals("${build.name}: SecretChatHelper", setOf(SECRET_HELPER), secret.keys)
        return PatchContexts.of((ExtensionDex.classes() + telegram.values + sparse.values + dialog.values + hosts + runnables +
            bar + removedHosts(build) + secret.values).distinctBy { it.type })
    }

    /** 13.2: what replaceMessageIfExists queues, and what that posts to the UI thread, where the event went. */
    private fun replaceRunnables(build: File, storage: ClassDef): Collection<ClassDef> {
        val out = linkedMapOf<String, ClassDef>()
        var from: List<Method> = storage.methods.filter { it.origName == "replaceMessageIfExists" }
        repeat(2) {
            val made = from.flatMap { it.implementation?.instructions?.toList() ?: emptyList() }
                .filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }.toSet() - out.keys - storage.type
            val found = FixtureDex.classes(build, made)
            out.putAll(found)
            from = found.values.flatMap { c -> c.methods.filter { it.name == "run" && it.parameterTypes.isEmpty() } }
        }
        return out.values.map(ImmutableClassDef::of)
    }

    /** What the push deletion posts: 13.2 moved the lambda's body into that runnable's run(). */
    private fun pushRunnables(build: File, controller: ClassDef) = runnablesOf(build, controller, "deleteMessagesByPush")

    /** What MessagesController's [method] builds, read independently of the patch. */
    private fun runnablesOf(build: File, controller: ClassDef, method: String): Collection<ClassDef> {
        val made = controller.methods.filter { it.origName == method }
            .flatMap { it.implementation?.instructions?.toList() ?: emptyList() }
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }.toSet() - controller.type
        return FixtureDex.classes(build, made).values.map(ImmutableClassDef::of)
    }

    /** Read independently of the patch: the cleanup's first parameter, as the fixture declares it. */
    private fun sparseType(build: File) = FixtureDex.classes(build, setOf(NOTIFICATIONS)).getValue(NOTIFICATIONS).methods
        .single { it.origName == NOTIFICATION_CLEANUP }.parameterTypes[0].toString()
}
