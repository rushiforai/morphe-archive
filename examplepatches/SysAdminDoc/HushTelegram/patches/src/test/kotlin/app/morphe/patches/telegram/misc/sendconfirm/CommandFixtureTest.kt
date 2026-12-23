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
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origRef
import app.morphe.util.names.origString
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private const val BAR = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val BOX = "$BAR->getFieldText()Ljava/lang/CharSequence;"

/** The chat bar's send of a command: the message, the command, a long press and whether the bot's name goes on it. */
private fun isCommand(params: List<String>) = params.size == 4 && params[0].startsWith("L") && params.drop(1) == listOf("Ljava/lang/String;", "Z", "Z")

/** A method that hands the chat bar a command and then reads its message box, which only the chat does. */
internal fun readsBoxAfterCommand(m: Method): Boolean {
    val calls = m.controlBody().mapNotNull { it.call() }
    val send = calls.indexOfFirst { it.origString().startsWith("$BAR->") && it.returnType == "V" && isCommand(it.origParameterTypes) }
    return send >= 0 && calls.drop(send).any { it.origString() == BOX }
}

/** Ask before a tapped command: where the question stands on every build, what reaches Telegram, and what a changed build loses. */
class CommandFixtureTest {
    private fun hosts(build: File): List<FixtureDex.FixtureClassDef> {
        val callers = FixtureDex.classesWhere(build, { true }, ::readsBoxAfterCommand)
        val chats = callers.flatMap { it.methods }.filter(::readsBoxAfterCommand).flatMap { m -> m.controlBody().mapNotNull { it.call()?.definingClass } }
        return (FixtureDex.classes(build, setOf(BAR) + chats).values + callers).distinctBy { it.type }.map { it as FixtureDex.FixtureClassDef }
    }

    private fun context(hosts: List<ImmutableClassDef>): BytecodePatchContext = PatchContexts.of(ExtensionDex.classes() + hosts)

    private fun shape(i: Instruction) = listOf(i.opcode, i.namedRegisters(), i.origRef())

    @Test fun `the question stands where a tap goes out and hands over the bar's own arguments`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(hosts(build))
            val site = context.resolveCommand()
            assertNull("$name: ${site.missing}", site.missing)
            val send = site.send!!
            val before = ImmutableMethod.of(send).controlBody()
            val top = send.implementation!!.registerCount
            // Telegram's slow mode notice comes first, and its long press never gets here.
            val notice = (0 until site.at).last { before[it].opcode == Opcode.RETURN_VOID }
            assertEquals("$name: right after the notice's own return", site.at - 1, notice)
            val flow = ControlFlow.of(send)
            val reached = mutableSetOf<Int>()
            val pending = ArrayDeque(listOf(site.at))
            while (pending.isNotEmpty()) pending.removeFirst().let { if (reached.add(it)) pending += flow.normal[it] }
            assertTrue("$name: every send of a message comes after it", before.indices.filter { before[it].call()?.origString()?.contains("SendMessagesHelper;->") == true &&
                before[it].call()!!.returnType == "V" }.let { sends -> sends.isNotEmpty() && sends.all { it in reached } })
            assertTrue("$name: and no write to the message box does", before.indices.none { it in reached && before[it].controlRef()?.contains("->setText(") == true })

            val fields = site.fields.map { (method, at) -> Triple(method, at, ImmutableMethod.of(method).controlBody()) }
            assertEquals("$name: a message and a bot's description", 2, fields.size)
            site.rehearse()
            assertEquals("$name: a rehearsal leaves it alone", before.map(::shape), send.controlBody().map(::shape))
            site.apply()
            val after = send.controlBody()
            val added = after.size - before.size
            assertEquals("$name: Telegram's code up to the question", before.take(site.at).filter { it.opcode !in GOTOS }.map(::shape),
                after.take(site.at).filter { it.opcode !in GOTOS }.map(::shape))
            val code = after.subList(site.at, site.at + added)
            assertEquals(name, COMMAND_HOOK, code[0].controlRef())
            assertEquals("$name: the bar, the message, the command and both flags", (top - 5 until top).toList(), code[0].namedRegisters())
            assertEquals("$name: false goes no further", listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_NEZ, Opcode.RETURN_VOID),
                code.take(4).map { it.opcode })
            assertEquals("$name: Telegram's code after it", before.drop(site.at).filter { it.opcode !in GOTOS }.map(::shape),
                after.drop(site.at + added).filter { it.opcode !in GOTOS }.map(::shape))

            for ((method, at, stock) in fields) {
                val key = "$name ${method.definingClass}->${method.name}"
                val now = method.controlBody()
                val box = stock[at].namedRegisters()
                assertEquals(key, listOf(BOX, null, COMMAND_FIELD_HOOK), listOf(now[at - 1], now[at], now[at + 1]).map { it.controlRef() })
                assertEquals("$key: the box's text goes in and the answer takes its place", listOf(box, box, box), (at..at + 2).map { now[it].namedRegisters() })
                assertEquals("$key: which Telegram tests as it did", listOf(Opcode.IF_NEZ, box), now[at + 3].let { listOf(it.opcode, it.namedRegisters()) })
                assertEquals("$key: and closes the reply through", site.hide, now[at + 4].controlRef())
                assertEquals("$key: nothing else changes", stock.filter { it.opcode !in GOTOS }.map(::shape),
                    now.filterIndexed { i, _ -> i != at + 1 && i != at + 2 }.filter { it.opcode !in GOTOS }.map(::shape))
            }
        }
    }

    /** A goto widens when code between it and its target grows. */
    private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.NOP)

    @Test fun `Send calls the bar's own send as a tap does and closes the reply only over an empty box`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(hosts(build))
            val site = context.resolveCommand()
            fun stub(n: String) = context.tgMutableClassDefBy(SEND_CONFIRM).methods.single { it.origName == n }.controlBody()
            val empty = stub("resumeCommand").map(::shape)
            site.writeStubs(context, install = false)
            assertEquals("$name: a check writes nothing", empty, stub("resumeCommand").map(::shape))
            site.writeStubs(context, install = true)
            val resume = stub("resumeCommand")
            val call = resume.single { it.opcode == Opcode.INVOKE_VIRTUAL }
            assertEquals("$name: the bar's send of a command", site.send!!.origString(), call.controlRef())
            assertEquals("$name: the bar, the message, the command, no long press and the bot's name as it was", listOf(1, 2, 3, 0, 4), call.namedRegisters())
            assertEquals("$name: v0 is false", listOf(Opcode.CONST_4, listOf(0)), resume.single { it.opcode == Opcode.CONST_4 }.let { listOf(it.opcode, it.namedRegisters()) })
            val close = stub("closeReply")
            assertEquals(name, listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_NEZ, Opcode.INVOKE_VIRTUAL,
                Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), close.map { it.opcode })
            assertEquals(name, BOX, close[1].controlRef())
            assertEquals("$name: the chat's own close, as it runs after a tap", site.hide, close[8].controlRef())
        }
    }

    /** A chat bar whose slow mode test looks different can't say where a tap goes out, so nothing is hooked. */
    @Test fun `a build without one of its parts leaves the whole switch out`() {
        val build = Fixtures.declaredBuilds().first()
        val stock = hosts(build)
        val site = context(stock).resolveCommand()
        val send = site.send!!
        fun without(change: (ImmutableClassDef) -> List<ImmutableMethod>) = context(stock.map { host ->
            FixtureDex.FixtureClassDef(host.versionCode, ImmutableClassDef(host.type, host.accessFlags, host.superclass, host.interfaces,
                host.sourceFile, host.annotations, host.fields, change(host)))
        }).resolveCommand()
        val gone = without { host -> host.methods.filter { m -> host.type != BAR || m.controlBody().none { it.controlString()?.startsWith("^/[a-zA-Z") == true } } }
        assertEquals("the chat bar's send of a command is missing or ambiguous (0)", gone.missing)
        val caller = site.fields.first().first
        val once = without { host -> host.methods.filter { m -> host.type != caller.definingClass || m.name != caller.name || m.parameterTypes != caller.parameterTypes } }
        assertEquals("the chat sends a tapped command from 1 places, not 2", once.missing)
        for (unfit in listOf(gone, once)) {
            assertTrue(unfit.fields.isEmpty() && unfit.send == null)
            // Nothing to do, and no complaint about it either.
            unfit.rehearse()
            unfit.apply()
        }
        assertEquals("the real build is still whole", 4, send.parameterTypes.size)
    }
}
