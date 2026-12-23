/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.channelpull

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.branchTarget
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private const val MESSAGE = "Lorg/telegram/messenger/MessageObject;"
private const val CHAT_ROW = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private val SHORT = listOf("I", "I", "I", "I", "Z", "Z")
private val FULL = SHORT + listOf("Ljava/lang/Integer;", "Ljava/lang/Runnable;", "[B")

/** The chat screen, whatever holds a tap shaped like the pinned bar's, the message row and what the stubs read. */
internal object PinnedReturnHosts {
    internal val kept = KeptClasses<String, ClassDef>()

    fun of(build: File): List<ClassDef> = kept.hostsOf(build.path) {
        val first = FixtureDex.classesWhere(build, { true }) { it.isFullScroll() || it.isTap() }
        val chat = first.single { owner -> owner.methods.any { it.isFullScroll() } }
        val checked = chat.methods.flatMap { it.controlBody() }.filter { it.opcode == Opcode.INSTANCE_OF }.mapNotNull { it.buildRef() }.toSet()
        val rows = FixtureDex.classesWhere(build, { true }) { it.definingClass in checked && it.origName == "getMessageObject" }
        val above = mutableListOf<ClassDef>()
        var parent = chat.superclass
        while (parent != null && above.none { up -> up.methods.any { it.origName == "getFragmentView" } }) {
            above += FixtureDex.classes(build, setOf(parent)).values.singleOrNull() ?: break
            parent = above.last().superclass
        }
        (first + rows + above + FixtureDex.classes(build, setOf(MESSAGE, CHAT_ROW)).values).distinctBy { it.type }
    }

    private fun Method.isFullScroll() = returnType == "V" && parameterTypes.size == FULL.size && origParameterTypes.sorted() == FULL.sorted()

    private fun Method.isTap() = name == "onClick" && parameterTypes.size == 1 && controlBody().count { line ->
        line.call()?.let { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString).sorted() == SHORT.sorted() } == true
    } >= 2
}

private fun Instruction.buildRef() = (this as? ReferenceInstruction)?.reference?.toString()

/** A tap on the pinned bar and the chat's Back, on the real chat screen of each build. */
class PinnedReturnFixtureTest {
    @Test fun `a tap on the pinned bar says where it comes from and Back asks before it leaves`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val chat = context.resolveChannelPullSites().chat.definingClass
            val scroll = context.resolvePinnedScroll(chat)
            val taps = context.resolvePinnedTaps(chat, scroll)
            val back = context.resolvePinnedBack(chat)
            val stockTaps = ImmutableMethod.of(taps.method)
            val stockBack = ImmutableMethod.of(back.method)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { disableChannelPullPatch.execute(context) })

            assertEquals("$name: to a topic's first message and to a pinned one", 2, taps.taps.size)
            val before = stockTaps.controlBody()
            val after = taps.method.controlBody()
            val flow = ControlFlow.of(taps.method)
            assertKept("$name: the pinned bar", stockTaps, taps.method, taps.taps.map { it.at to 2 })
            taps.taps.sortedBy { it.at }.forEachIndexed { n, tap ->
                val at = tap.at + 2 * n
                assertEquals("$name: the chat and the message it goes to", listOf(Opcode.INVOKE_STATIC, PINNED_FROM, listOf(tap.chat, tap.id)),
                    listOf(after[at].opcode, after[at].controlRef(), after[at].namedRegisters()))
                assertEquals(listOf(Opcode.MOVE_RESULT, listOf(tap.from)), listOf(after[at + 1].opcode, after[at + 1].namedRegisters()))
                assertEquals("$name: the scroll follows", scroll.short.toString(), after[at + 2].buildRef())
                assertEquals("$name: from nowhere before", 0, (ControlFlow.of(stockTaps).writesReaching(tap.at, tap.from).single()
                    .let { before[it] } as NarrowLiteralInstruction).narrowLiteral)
                assertEquals("$name: the extension's answer is where it comes from", setOf(at + 1), flow.writesReaching(at + 2, tap.from))
            }

            val left = back.method.controlBody()
            val leaving = ControlFlow.of(back.method)
            assertKept("$name: Back", stockBack, back.method, listOf(back.at to BACK))
            assertEquals("$name: this and whether it was pressed", listOf(Opcode.INVOKE_STATIC, PINNED_BACK, listOf(back.chat, back.invoked)),
                listOf(left[back.at].opcode, left[back.at].controlRef(), left[back.at].namedRegisters()))
            for (register in listOf(back.chat, back.invoked)) {
                assertEquals("$name: the method's own", setOf(-1), leaving.writesReaching(back.at, register))
            }
            val (answer) = left[back.at + 1].namedRegisters()
            assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN, Opcode.NOP),
                left.subList(back.at + 1, back.at + BACK).map { it.opcode })
            assertEquals("$name: a no goes on to leave the chat", back.at + BACK - 1, left.branchTarget(back.at + 2) { error(it) })
            assertEquals("$name: a yes keeps it open", listOf(listOf(answer), 0, listOf(answer)),
                listOf(left[back.at + 3].namedRegisters(), (left[back.at + 3] as NarrowLiteralInstruction).narrowLiteral, left[back.at + 4].namedRegisters()))
            assertEquals("$name: the chat is only left past the hook", listOf(back.at + BACK - 1),
                leaving.normal.indices.filter { back.at + BACK in leaving.normal[it] })
            assertEquals("$name: the switch shows", 1L, context.flag("pinnedReturn"))
        }
    }

    /** The field is right when Telegram's own down button scrolls to what it holds. */
    @Test fun `the place is where Telegram's down button goes`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val chat = context.resolveChannelPullSites().chat.definingClass
            val scroll = context.resolvePinnedScroll(chat)
            val id = context.resolvePinnedTaps(chat, scroll).id
            val full = scroll.fullParameter.getValue(id)
            val returns = context.tgMutableClassDefBy(chat).methods.filter { m ->
                val body = m.controlBody()
                val calls = body.indices.filter { body[it].buildRef() in setOf(scroll.full.toString(), scroll.short.toString()) }
                if (calls.isEmpty() || body.none { it.opcode == Opcode.IGET && it.buildRef() == scroll.place.toString() }) return@filter false
                val flow = ControlFlow.of(m)
                calls.any { at ->
                    val to = body[at].namedRegisters()[1 + if (body[at].buildRef() == scroll.full.toString()) full else id]
                    flow.writesReaching(at, to).any { it >= 0 && body[it].opcode == Opcode.IGET && body[it].buildRef() == scroll.place.toString() }
                }
            }
            assertTrue("$name: nothing scrolls to ${scroll.place}", returns.isNotEmpty())
            assertEquals("$name: only Plus Messenger keeps a list of them", name.startsWith("plus-"), scroll.history != null)
        }
    }

    @Test fun `the extension reads the chat it's given and scrolls it the way the bar does`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val sites = context.resolveChannelPullSites()
            val chat = sites.chat.definingClass
            val scroll = context.resolvePinnedScroll(chat)
            val id = context.resolvePinnedTaps(chat, scroll).id
            disableChannelPullPatch.execute(context)
            fun stub(stub: String) = context.tgMutableClassDefBy(PINNED_RETURN).methods.single { it.origName == stub }.controlBody()
            assertTrue("$name: the group", stub("group").map { it.buildRef() }.containsAll(listOf(chat, sites.chat.toString())))
            assertTrue("$name: a group's dialog ID is its chat ID negated", stub("group").any { it.opcode == Opcode.NEG_LONG })
            assertTrue("$name: a message's ID and chat", "$MESSAGE->getId()I" in stub("messageId").map { it.controlRef() } &&
                "$MESSAGE->getDialogId()J" in stub("dialog").map { it.controlRef() })
            assertEquals("$name: a row says which message it shows, anything else nothing", listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST,
                Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT), stub("rowMessage").map { it.opcode })
            assertTrue("$name: the chat's view", stub("fragmentView").any { it.call()?.origName == "getFragmentView" })
            assertEquals("$name: the place", listOf(chat, scroll.place.toString()), stub("place").mapNotNull { it.buildRef() })
            assertEquals("$name: Plus Messenger's list", scroll.history?.let { listOf(chat, it.toString()) } ?: emptyList<String>(),
                stub("places").mapNotNull { it.buildRef() })

            val body = stub("scroll")
            val call = body.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
            assertEquals("$name: the chat's own scroll", scroll.full.toString(), body[call].buildRef())
            val flow = ControlFlow.of(context.tgMutableClassDefBy(PINNED_RETURN).methods.single { it.origName == "scroll" })
            val given = body[call].namedRegisters().map { register -> body[flow.writesReaching(call, register).single()] }
            assertEquals("$name: the chat first", Opcode.MOVE_OBJECT, given[0].opcode)
            scroll.full.parameterTypes.forEachIndexed { at, type ->
                val value = given[at + 1]
                if (at == scroll.fullParameter.getValue(id)) assertEquals("$name: the message", Opcode.MOVE, value.opcode)
                else assertEquals("$name: parameter $at", if (type.toString() == "Z") 1 else 0, (value as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    @Test fun `a chat that works another way costs only this switch`() {
        val cases: List<Pair<String, (BytecodePatchContext, PinnedScroll, PinnedTaps, PinnedBack) -> Unit>> = listOf(
            "the bar's second scroll is gone" to { _, _, taps, _ -> taps.method.replaceInstruction(taps.taps.maxOf { it.at }, "nop") },
            "the bar's scroll comes from somewhere already" to { _, _, taps, _ ->
                val tap = taps.taps.maxBy { it.at }
                val zero = ControlFlow.of(taps.method).writesReaching(tap.at, tap.from).single()
                taps.method.replaceInstruction(zero, "const/4 v${tap.from}, 0x7")
            },
            "nothing empties the place" to { context, scroll, _, _ ->
                for (method in context.tgMutableClassDefBy(scroll.place.definingClass).methods) {
                    if (method.name == scroll.full.name && method.parameterTypes == scroll.full.parameterTypes) continue
                    val body = method.controlBody()
                    for (at in body.indices) if (body[at].opcode == Opcode.IPUT && body[at].buildRef() == scroll.place.toString()) method.replaceInstruction(at, "nop")
                }
            },
            "Back doesn't end on leaving the chat" to { _, _, _, back -> back.method.replaceInstruction(back.method.controlBody().lastIndex, "return v${back.invoked}") },
            "Back stops asking whether it was pressed" to { _, _, _, back -> back.method.replaceInstruction(back.at, "nop") },
            "missing hook" to { context, _, _, _ -> context.tgMutableClassDefBy(PINNED_RETURN).methods.removeAll { it.origName == "back" } },
            "missing build flag" to { context, _, _, _ -> context.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "pinnedReturn" } },
        )
        for (build in Fixtures.declaredBuilds()) for ((case, change) in cases) {
            val context = context(build)
            val chat = context.resolveChannelPullSites().chat.definingClass
            val scroll = context.resolvePinnedScroll(chat)
            val taps = context.resolvePinnedTaps(chat, scroll)
            val back = context.resolvePinnedBack(chat)
            change(context, scroll, taps, back)
            val warned = PatchLogCapture.warnings { disableChannelPullPatch.execute(context) }
            assertTrue("${build.name}: $case: $warned", warned.single().endsWith("The patch goes on without Back from a pinned message."))
            val calls = listOf<MutableMethod>(taps.method, back.method).flatMap { m -> m.controlBody().mapNotNull { it.controlRef() } }
            assertEquals("${build.name}: $case", emptyList<String>(), calls.filter { it.startsWith("$PINNED_RETURN->") })
            assertEquals("${build.name}: $case: the pulls still stop", 1L, context.flag("disableChannelPull"))
            if (case != "missing build flag") assertEquals("${build.name}: $case", 0L, context.flag("pinnedReturn"))
        }
    }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() +
        (DisableChannelPullFixtureTest().hosts(build) + PinnedReturnHosts.of(build)).distinctBy { it.type })

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral

    /** [stock] kept in [changed] around [added], places in it with how many instructions went in front of each. A jump to such a place lands on what went in. */
    private fun assertKept(what: String, stock: Method, changed: Method, added: List<Pair<Int, Int>>) {
        fun sits(i: Int) = i + added.filter { it.first <= i }.sumOf { it.second }
        fun lands(i: Int) = i + added.filter { it.first < i }.sumOf { it.second }
        val before = stock.controlBody()
        val after = changed.controlBody()
        val paths = ControlFlow.of(stock)
        val now = ControlFlow.of(changed)
        // An odd-sized insert moves the padding in front of a switch table, which nothing runs.
        val real = before.indices.filter { before[it].opcode != Opcode.NOP && !before[it].opcode.format.isPayloadFormat }
        assertEquals("$what keeps its registers", stock.implementation!!.registerCount, changed.implementation!!.registerCount)
        for (i in real) {
            assertEquals("$what: stock $i", before[i].settled(), after[sits(i)].settled())
            assertEquals("$what: path $i", paths.normal[i].map(::lands).sorted(), now.normal[sits(i)].sorted())
        }
    }

    /** What an instruction does, with a goto's size left out, which grows when an insert puts its target out of reach. */
    private fun Instruction.settled() =
        listOf(if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode, namedRegisters(), controlRef())

    companion object {
        /** The call, its answer and branch, the no and its return, and where it goes on. */
        private const val BACK = 6

        @AfterClass @JvmStatic fun letGo() = PinnedReturnHosts.kept.kept.clear()
    }
}
