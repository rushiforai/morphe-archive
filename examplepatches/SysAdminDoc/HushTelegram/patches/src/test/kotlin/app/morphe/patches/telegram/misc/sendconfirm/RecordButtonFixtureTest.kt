/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendconfirm

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Hide the record button and Record voice messages only (#140): where each hook goes in on every build, and what a changed build loses. */
class RecordButtonFixtureTest {
    private val enterView = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
    private val slideProgress = "$enterView->setSlideToCancelProgress(F)V"
    private val hidden = "$RECORD_BUTTON->hidden(Ljava/lang/Object;)Z"
    private val camera = "$RECORD_BUTTON->camera(I)I"
    private val voice = "$RECORD_BUTTON->voice(I)I"

    /**
     * The record button's touch handler: the one outside the chat bar and its slide text that moves the
     * slide-to-cancel text (13.3's also let go of a camera still starting, a call 13.4's R8 inlines away).
     */
    private fun isRecordTouch(m: Method) = m.name == "onTouchEvent" && m.returnType == "Z" && "ChatActivityEnterView" !in m.definingClass &&
        m.implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference?.toString() == slideProgress } == true

    private class Hosts(val context: BytecodePatchContext, val touch: MutableMethod)

    /** Whether [m] reads [field], as the dex names it. */
    private fun reads(m: Method, field: String) = m.implementation?.instructions?.any {
        it.opcode == Opcode.IGET_BOOLEAN && (it as ReferenceInstruction).reference.toString() == field
    } == true

    /** The record button's frame and the chat bar, plus every class with a method [also] picks. */
    private fun hosts(build: File, also: (Method) -> Boolean = { false }, change: (ImmutableClassDef) -> ImmutableClassDef = { it }): Hosts {
        val found = FixtureDex.classesWhere(build, { true }) { isRecordTouch(it) || also(it) }
        val frames = found.filter { it.methods.any(::isRecordTouch) }
        assertEquals("${build.name}: one record button", 1, frames.size)
        val classes = (FixtureDex.classes(build, setOf(enterView)).values + found).distinctBy { it.type }.map { change(ImmutableClassDef.of(it)) }
        val context = PatchContexts.of(ExtensionDex.classes() + classes)
        val touch = context.tgMutableClassDefBy(frames.single().type).methods.single { it.name == "onTouchEvent" }
        return Hosts(context, touch)
    }

    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode
    private fun shapes(body: List<Instruction>) = body.filter { it.opcode != Opcode.NOP }.map { listOf(kind(it.opcode), it.namedRegisters(), it.origRef()) }

    /** [body] without Record round video messages only's hooks, each a call and the move of its answer. */
    private fun withoutVoice(body: List<Instruction>) =
        body.filterIndexed { i, it -> it.controlRef() != voice && (i == 0 || body[i - 1].controlRef() != voice) }

    @Test fun `each record button hook goes in where it was found and leaves telegram's code as it was`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            // The chat bar's record of whether a chat takes voice messages, then every class that reads it.
            val field = hosts(build).let { it.context.resolveRecordButton(it.touch).roundOnly }?.field
            assertNotNull(name, field)
            val hosts = hosts(build, also = { reads(it, field!!) })
            val sites = hosts.context.resolveRecordButton(hosts.touch)
            assertNull("$name: ${sites.hideMissing}", sites.hideMissing)
            assertNull("$name: ${sites.voiceOnlyMissing}", sites.voiceOnlyMissing)
            assertNull("$name: ${sites.roundOnlyMissing}", sites.roundOnlyMissing)
            val hide = sites.hide!!
            val voiceOnly = sites.voiceOnly!!
            val roundOnly = sites.roundOnly!!
            assertEquals("$name: the same record", field, roundOnly.field)
            // Every read of it in the app, the round video check's and the record button's own among them.
            val readers = hosts.context.classDefsMentioning(Mention.reference(field!!)).filter { !it.type.startsWith("Lapp/hushtelegram/") }
                .flatMap { cls -> hosts.context.tgMutableClassDefBy(cls.type).methods }
            val stockReads = readers.associateWith { m -> m.controlBody().count { it.opcode == Opcode.IGET_BOOLEAN && it.controlRef() == field } }
                .filterValues { it > 0 }
            assertEquals("$name: every read", stockReads.values.sum(), roundOnly.reads.size)
            assertTrue("$name: the round video check's", roundOnly.reads.any { it.first.name == voiceOnly.check.name && it.first.definingClass == enterView })
            assertTrue("$name: the record button's", roundOnly.reads.any { it.first === hosts.touch })
            assertTrue("$name: the chat bar's other reads too", stockReads.keys.count { it.definingClass == enterView } >= 2)
            val readersBefore = stockReads.keys.associateWith { ImmutableMethod.of(it).controlBody() }
            assertEquals("$name: the record button's own draw", "dispatchDraw", hide.draw.name)
            assertEquals("$name: the same frame", hide.touch.definingClass, hide.draw.definingClass)
            assertEquals("$name: the chat bar's round video check", enterView, voiceOnly.check.definingClass)
            assertEquals("$name: the in-app camera switch", INAPP_CAMERA, voiceOnly.check.controlBody()[voiceOnly.at].controlRef())

            val drawBefore = ImmutableMethod.of(hide.draw).controlBody()
            val touchBefore = ImmutableMethod.of(hide.touch).controlBody()
            val checkBefore = ImmutableMethod.of(voiceOnly.check).controlBody()
            hide.rehearse()
            voiceOnly.rehearse()
            roundOnly.rehearse()
            assertEquals("$name: a rehearsal leaves the draw alone", shapes(drawBefore), shapes(hide.draw.controlBody()))
            assertEquals("$name: a rehearsal leaves the check alone", shapes(checkBefore), shapes(voiceOnly.check.controlBody()))
            for ((method, before) in readersBefore) assertEquals("$name ${method.name}: a rehearsal leaves it alone", shapes(before), shapes(method.controlBody()))
            // The patch's order: the camera switch's read first, then the button, then the voice message record.
            voiceOnly.apply()
            hide.apply()
            roundOnly.apply()

            for ((method, before) in readersBefore) {
                val key = "$name ${method.definingClass}->${method.name}"
                val body = method.controlBody()
                val reads = body.indices.filter { body[it].opcode == Opcode.IGET_BOOLEAN && body[it].controlRef() == field }
                assertEquals(key, stockReads.getValue(method), reads.size)
                for (at in reads) {
                    val register = body[at].namedRegisters().first()
                    assertEquals("$key @$at", listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT), body.subList(at + 1, at + 3).map { it.opcode })
                    assertEquals("$key @$at: the record handed over", voice, body[at + 1].controlRef())
                    assertEquals("$key @$at: in its own register", listOf(listOf(register), listOf(register)), body.subList(at + 1, at + 3).map { it.namedRegisters() })
                }
                val hooks = reads.flatMap { listOf(it + 1, it + 2) }.toSet()
                // The record button's touch also takes Hide's question first; the round video check also the camera switch's.
                val others = body.indices.filter { i -> body[i].controlRef() in setOf(hidden, camera) }.flatMap { i ->
                    if (body[i].controlRef() == hidden) (i until i + 3 + (if (method === hide.touch) 2 else 1)).toList() else listOf(i, i + 1)
                }.toSet()
                assertEquals("$key: Telegram's code as it was", shapes(before), shapes(body.filterIndexed { i, _ -> i !in hooks && i !in others }))
            }

            for ((method, before, answer) in listOf(Triple(hide.draw, drawBefore, listOf(Opcode.RETURN_VOID)),
                    Triple(hide.touch, touchBefore, listOf(Opcode.CONST_4, Opcode.RETURN)))) {
                val key = "$name ${method.name}"
                val body = method.controlBody()
                val hook = 3 + answer.size
                assertEquals(key, listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ) + answer, body.take(hook).map { it.opcode })
                assertEquals("$key: asked with the button itself", hidden, body[0].controlRef())
                assertEquals("$key: this", listOf(method.implementation!!.registerCount - 2), body[0].namedRegisters())
                assertEquals("$key: the answer tested", listOf(listOf(0), listOf(0)), body.subList(1, 3).map { it.namedRegisters() })
                assertEquals("$key: no goes on to Telegram's own first instruction", setOf(3, hook), ControlFlow.of(method).normal[2].toSet())
                if (answer.size == 2) assertEquals("$key: the touch isn't taken", 0, (body[3] as NarrowLiteralInstruction).narrowLiteral)
                assertEquals("$key: Telegram's code as it was", shapes(before), shapes(withoutVoice(body.drop(hook))))
            }

            val check = voiceOnly.check.controlBody()
            val at = voiceOnly.at
            val register = check[at].namedRegisters().single()
            assertEquals("$name check", listOf(Opcode.SGET_BOOLEAN, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT),
                check.subList(at, at + 3).map { it.opcode })
            assertEquals("$name check: the switch handed over", camera, check[at + 1].controlRef())
            assertEquals("$name check: in its own register", listOf(listOf(register), listOf(register)), check.subList(at + 1, at + 3).map { it.namedRegisters() })
            assertEquals("$name check: then Telegram's own test of it", listOf(register), check[at + 3].namedRegisters())
            assertEquals("$name check: Telegram's code as it was", shapes(checkBefore),
                shapes(withoutVoice(check.filterIndexed { i, _ -> i != at + 1 && i != at + 2 })))
        }
    }

    @Test fun `a round video check that no longer keeps whether a chat takes voice messages leaves only round only out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = hosts(build)
            val check = hosts.context.resolveRecordButton(hosts.touch).voiceOnly!!.check
            // The answer of Telegram's voice message check no longer stored.
            val body = check.controlBody()
            val ask = body.indexOfFirst { it.controlRef() == CAN_SEND_VOICE }
            check.replaceInstruction(ask + 2, "nop")
            val sites = hosts.context.resolveRecordButton(hosts.touch)
            assertEquals(name, "the chat bar's record of whether a chat takes voice messages is missing or ambiguous", sites.roundOnlyMissing)
            assertNull(name, sites.roundOnly)
            assertNotNull("$name: ${sites.hideMissing}", sites.hide)
            assertNotNull("$name: ${sites.voiceOnlyMissing}", sites.voiceOnly)
        }
    }

    @Test fun `a record button without its own draw leaves only hide out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            var frame = ""
            val hosts = hosts(build) { host ->
                if (host.methods.none(::isRecordTouch)) host else ImmutableClassDef(host.type, host.accessFlags, host.superclass, host.interfaces,
                    host.sourceFile, host.annotations, host.fields, host.methods.filter { it.name != "dispatchDraw" }).also { frame = host.type }
            }
            assertEquals("$name: the frame changed", hosts.touch.definingClass, frame)
            val sites = hosts.context.resolveRecordButton(hosts.touch)
            assertEquals(name, "the record button's draw is missing or ambiguous", sites.hideMissing)
            assertNull(name, sites.hide)
            assertNotNull("$name: ${sites.voiceOnlyMissing}", sites.voiceOnly)
        }
    }

    @Test fun `a round video check that no longer tests the camera switch right away leaves only voice only out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = hosts(build)
            val found = hosts.context.resolveRecordButton(hosts.touch).voiceOnly!!
            // The switch read into its register, then something else before the test.
            val register = found.check.controlBody()[found.at].namedRegisters().single()
            found.check.replaceInstruction(found.at + 1, "const/4 v$register, 0x1")
            val sites = hosts.context.resolveRecordButton(hosts.touch)
            assertEquals(name, "the round video check no longer tests the in-app camera switch right after reading it", sites.voiceOnlyMissing)
            assertNull(name, sites.voiceOnly)
            assertNotNull("$name: ${sites.hideMissing}", sites.hide)
        }
    }

    @Test fun `a chat bar that reads the camera switch elsewhere too leaves only voice only out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = hosts(build)
            val found = hosts.context.resolveRecordButton(hosts.touch).voiceOnly!!
            // Another of the chat bar's methods with a local to read it into.
            val other = hosts.context.tgMutableClassDefBy(enterView).methods.first {
                it !== found.check && it.implementation != null && it.localRegisterCount() >= 1
            }
            other.addInstructions(0, "sget-boolean v0, $INAPP_CAMERA")
            val sites = hosts.context.resolveRecordButton(hosts.touch)
            assertEquals(name, "the chat bar reads the in-app camera switch outside its round video check", sites.voiceOnlyMissing)
            assertNotNull("$name: ${sites.hideMissing}", sites.hide)
        }
    }
}
