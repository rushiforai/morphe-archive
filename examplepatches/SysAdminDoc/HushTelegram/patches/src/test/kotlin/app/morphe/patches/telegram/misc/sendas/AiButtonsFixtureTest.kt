/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendas

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.namedRegisters
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import java.io.File
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every class that shows Telegram's AI star, the voice field's host and the runtime. */
class AiButtonsFixtureTest {
    @Test fun `every AI button asks the extension where Telegram settles it`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val edits = context.resolveAiButtons().edits
            assertEquals(name, listOf("the message box", "the photo viewer's caption", "the attach menu's captions", "dictation",
                "the send button's menu", "the send button's menu", "the voice field", "the voice field",
                "the format bar", "the format editor's selection bar", "the format bar", "the format editor's selection bar"), edits.map { it.what })
            val byMethod = edits.groupBy { it.method }
            assertEquals("$name: each decision has a method of its own", 8, byMethod.size)
            val stock = byMethod.keys.associateWith { it.controlBody().toList() to ControlFlow.of(it).normal.toList() }
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { hideSendAsPatch.execute(context) })

            for ((method, all) in byMethod) {
                val (before, paths) = stock.getValue(method)
                val after = method.controlBody()
                val flow = ControlFlow.of(method)
                fun AiButtonEdit.added() = if (view) 1 else 2
                /** A jump to a decision lands on the hook in front of it. */
                fun lands(i: Int) = i + all.filter { it.at < i }.sumOf { it.added() }
                fun sits(i: Int) = i + all.filter { it.at <= i }.sumOf { it.added() }
                val what = "$name: ${all.first().what}"
                assertEquals(what, before.size + all.sumOf { it.added() }, after.size)
                for (i in before.indices) {
                    assertEquals("$what stock $i", before[i].settled(), after[sits(i)].settled())
                    assertEquals("$what path $i", paths[i].map(::lands).sorted(), flow.normal[sits(i)].sorted())
                }
                for (edit in all) {
                    val at = lands(edit.at)
                    assertEquals(what, listOf(Opcode.INVOKE_STATIC, edit.hook, listOf(edit.register)),
                        listOf(after[at].opcode, after[at].controlRef(), after[at].namedRegisters()))
                    if (edit.view) {
                        // The button Telegram just added, or for the one alone in its bar, that bar.
                        val add = before[edit.at - 1]
                        assertEquals("$what is told after the button is in", "addView", add.controlRef()!!.substringAfter("->").substringBefore('('))
                        assertEquals(what, add.namedRegisters()[if (edit.what == "the format bar") 1 else 0], edit.register)
                        continue
                    }
                    assertEquals(what, listOf(Opcode.MOVE_RESULT, listOf(edit.register)), listOf(after[at + 1].opcode, after[at + 1].namedRegisters()))
                    // Everything that acts on the answer reads the extension's, never the one before it.
                    val reads = (edit.at until before.size).filter { i ->
                        val acts = before[i].opcode in listOf(Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.RETURN, Opcode.IPUT_BOOLEAN)
                        acts && edit.register == before[i].namedRegisters().let { if (before[i].opcode == Opcode.IPUT_BOOLEAN) it.take(1) else it }.firstOrNull { it == edit.register } &&
                            flow.writesReaching(sits(i), edit.register).any { it == at + 1 }
                    }
                    assertTrue("$what is acted on", reads.isNotEmpty())
                    for (read in reads) assertEquals("$what read at $read", setOf(at + 1), flow.writesReaching(sits(read), edit.register))
                }
            }
            assertEquals("$name: the switch shows", 1L, context.flag("aiButtons"))
        }
    }

    /** The star is made in nine classes. The two not edited draw it on a style someone picked, not on a button. */
    @Test fun `no AI button is left out`() {
        for (build in Fixtures.declaredBuilds()) {
            val makers = AiButtonHosts.makers(build).map { it.type }
            val edited = context(build).resolveAiButtons().edits.map { it.method.definingClass }.toSet()
            assertEquals("${build.name}: $makers", 9, makers.size)
            assertEquals("${build.name}: besides $edited", 2, (makers - edited).size - 1 /* the voice field, answered by its host */)
        }
    }

    @Test fun `a button settled another way costs only the AI switch`() {
        for (build in Fixtures.declaredBuilds()) {
            fun List<AiButtonEdit>.of(what: String) = first { it.what == what }
            fun breaks(what: String, offset: Int): Pair<String, (BytecodePatchContext, List<AiButtonEdit>) -> Unit> =
                what to { _, all -> all.of(what).let { it.method.replaceInstruction(it.at + offset, "nop") } }
            val cases = listOf(
                breaks("the message box", 1),
                breaks("the photo viewer's caption", 1),
                breaks("the attach menu's captions", 1),
                breaks("dictation", 1),
                breaks("the send button's menu", 0),
                breaks("the voice field", 0),
                breaks("the format bar", -1),
                breaks("the format editor's selection bar", -1),
                "missing hook" to { c, _ -> c.tgMutableClassDefBy(MESSAGE_BAR).methods.removeAll { it.origName == "aiView" } },
                "missing build flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "aiButtons" } },
            )
            for ((case, change) in cases) {
                val context = context(build)
                val edits = context.resolveAiButtons().edits
                change(context, edits)
                val warned = PatchLogCapture.warnings { hideSendAsPatch.execute(context) }
                assertTrue("${build.name}: $case: $warned", warned.single().endsWith("The patch goes on without the AI button switch."))
                val calls = edits.map { it.method }.distinct().flatMap { m -> m.controlBody().mapNotNull { it.controlRef() } }
                assertEquals("${build.name}: $case", emptyList<String>(), calls.filter { it == AI_HOOK || it == AI_VIEW_HOOK })
                assertEquals("${build.name}: $case", listOf(1L, 1L), listOf("hideSendAs", "messageBarButtons").map { context.flag(it) })
                if (case != "missing build flag") assertEquals("${build.name}: $case", 0L, context.flag("aiButtons"))
            }
        }
    }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + AiButtonHosts.of(build))

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral

    /** What an instruction does, with a goto's size left out, which grows when an insert puts its target out of reach. */
    private fun Instruction.settled() =
        listOf(if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode, namedRegisters(), controlRef())

    companion object {
        @AfterClass @JvmStatic fun release() = AiButtonHosts.release()
    }
}

/** What "Hide Send as button" needs of a build: its message box, peers and every class with an AI button. */
internal object AiButtonHosts {
    private val HOSTS = KeptClasses<String, ClassDef>()

    fun release() = HOSTS.kept.clear()

    fun of(build: File): List<ClassDef> = HOSTS.hostsOf(build.path) {
        val makers = makers(build)
        val field = makers.single { owner -> owner.methods.any { it.origName == "setPillHidden" } }
        val host = field.methods.single { it.origName == "<init>" }.parameterTypes.last().toString()
        val more = FixtureDex.classes(build, setOf(ENTER_VIEW, PEER, PEER_USER, host)).values
        (makers + icon(build) + more).distinctBy { it.type }
    }

    /** The classes that make Telegram's AI star, the message box among them. */
    fun makers(build: File): List<ClassDef> = HOSTS.hostsOf("makers " + build.path) {
        val make = "${icon(build).single().origType}-><init>(Landroid/content/Context;)V"
        FixtureDex.classesWhere(build, { true }) { m -> m.controlBody().any { it.controlRef() == make } }
    }

    private fun icon(build: File): List<ClassDef> = HOSTS.hostsOf("icon " + build.path) {
        FixtureDex.classesWhere(build, { true }) { m ->
            m.name == "<init>" && m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;") && m.controlBody().any { it.controlRef() == AI_ICON }
        }
    }
}
