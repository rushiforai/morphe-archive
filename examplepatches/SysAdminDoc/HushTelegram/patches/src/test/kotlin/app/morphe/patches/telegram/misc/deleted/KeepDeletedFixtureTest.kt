/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.deleted

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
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
                assertEquals("$name: the time formatting is unchanged", startBefore, formatted.drop(1).map(::shape))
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

    @Test fun `a bubble on screen is drawn again through its own layout, which the patch leaves alone`() {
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
            assertEquals("$name: the layout isn't edited", before, layout.controlBody().map(::shape))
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
        val telegram = FixtureDex.classes(build, KEEP_DELETED_TYPES)
        assertEquals("${build.name}: every class the extension reads", KEEP_DELETED_TYPES, telegram.keys)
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
        // And what Keep chats you're removed from reads (#71), and where a secret chat's deletes wait (#120).
        val secret = FixtureDex.classes(build, setOf(SECRET_HELPER))
        assertEquals("${build.name}: SecretChatHelper", setOf(SECRET_HELPER), secret.keys)
        return PatchContexts.of((ExtensionDex.classes() + telegram.values + sparse.values + dialog.values + hosts + runnables +
            removedHosts(build) + secret.values).distinctBy { it.type })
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
