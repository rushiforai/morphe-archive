/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.paste

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

private val COUNTERS = KeptClasses<String, ClassDef>()
private const val COUNTED = "Ljava/lang/Character;->codePointCount(Ljava/lang/CharSequence;II)I"
private const val BAR = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val SHOW_NUMBER = "Lorg/telegram/ui/Components/NumberTextView;"

/** Every text watcher that counts characters the way Telegram's limits do. */
internal fun counterHosts(build: File): List<ClassDef> = COUNTERS.hostsOf(build.path) {
    FixtureDex.classesWhere(build, { true }) { m -> m.origName == "afterTextChanged" && m.controlBody().any { it.controlRef() == COUNTED } }
}

/** Telegram's counters for messages and captions, where they'd hide. */
class LengthCounterFixtureTest {
    private fun Method.code() = controlBody().filter { it.opcode != Opcode.NOP }

    /** The attach menu's class and the caption view's, told by how many captions each counts. */
    private fun owners(build: File): Pair<String, String> {
        val stored = counterHosts(build).flatMap { cls ->
            val body = cls.methods.single { it.origName == "afterTextChanged" }.controlBody()
            body.indices.filter { body[it].controlRef() == COUNTED && body[it + 2].opcode == Opcode.IPUT }.map { body[it + 2].controlRef()!!.substringBefore("->") }
        }.groupingBy { it }.eachCount()
        val attach = stored.filter { it.value == 2 }.keys.single()
        val view = counterHosts(build).flatMap { it.methods }.flatMap { it.controlBody() }.mapNotNull { it.controlRef() }
            .first { it.endsWith(";->getCaptionLimit()I") }.substringBefore("->")
        return attach to view
    }

    @Test fun `each counter is asked where it would hide and nothing else of it changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val (attach, view) = owners(build)
            val sites = PatchContexts.of(ExtensionDex.classes() + counterHosts(build)).resolveLengthCounter(attach, view)
            assertEquals("$name: the message box, two captions in the attach menu and one in the viewer", 4, sites.map { it.method.definingClass }.distinct().size)
            for (site in sites) {
                val what = "$name ${site.method.definingClass}"
                val before = ImmutableMethod.of(site.method)
                site.insert()
                val after = site.method
                val added = after.code().size - before.code().size
                assertEquals("$what: stock is whole up to the hook", before.controlBody().take(site.at).map { it.opcode to it.controlRef() },
                    after.controlBody().take(site.at).map { it.opcode to it.controlRef() })
                val asked = after.controlBody().indices.single { after.controlBody()[it].controlRef() in setOf(LENGTH_COUNTER_SHOWN, LENGTH_COUNTER_CAPTION) }
                assertEquals("$what: and whole after it", before.code().map { it.opcode to it.controlRef() },
                    after.controlBody().filterIndexed { i, _ -> i !in site.at until site.at + after.controlBody().size - before.controlBody().size }
                        .filter { it.opcode != Opcode.NOP }.map { it.opcode to it.controlRef() })

                // Only the ways into the hidden counter come here, and the answer goes either on to it or to the shown one.
                val flow = ControlFlow.of(after)
                val into = after.controlBody().indices.filter { site.at in flow.normal[it] }
                val stockInto = ControlFlow.of(before).let { old -> before.controlBody().indices.filter { site.at in old.normal[it] } }
                assertEquals("$what: every way in is asked", stockInto, into)
                assertEquals("$what: one question", site.at + if (added > 3) 1 else 0, asked)
                val body = after.controlBody()
                if (added > 3) {
                    val back = (asked until asked + 6).single { body[it].opcode == Opcode.GOTO || body[it].opcode == Opcode.GOTO_16 }
                    val shown = flow.normal[back].single()
                    assertTrue("$what: the counter shows, not hides", shown < site.at)
                    assertEquals("$what: right after Telegram's own lowest number", Opcode.MOVE, body[shown - 1].opcode)
                    assertEquals("$what: with the count where the characters left go", body[shown - 1].namedRegisters()[0], body[back - 1].namedRegisters()[0])
                } else {
                    val given = flow.normal[asked + 2]
                    assertEquals("$what: no text, as before, or the count", setOf(asked + 3, asked + 4), given.toSet())
                    assertEquals("$what: no text", Opcode.MOVE_OBJECT, body[asked + 3].opcode)
                }
            }
            val box = sites.single { site -> site.method.controlBody().any { it.controlRef()?.startsWith("$BAR->") == true } }
            assertTrue("$name: the message box shows Telegram's own number view",
                box.method.controlBody().any { it.controlRef()?.startsWith(SHOW_NUMBER) == true })
        }
    }

    @Test fun `a counter that's gone or counted twice stops it before the app is touched`() {
        for (build in Fixtures.declaredBuilds()) {
            val (attach, view) = owners(build)
            for (missing in counterHosts(build).filter { cls -> cls.methods.any { m -> m.controlBody().any { b ->
                b.opcode == Opcode.IPUT && listOf(BAR, attach, view).any { b.controlRef()?.startsWith("$it->") == true } } } }) {
                val context = PatchContexts.of(ExtensionDex.classes() + counterHosts(build).filter { it.type != missing.type })
                assertThrows("${build.name} without ${missing.type}", PatchException::class.java) { context.resolveLengthCounter(attach, view) }
            }
        }
    }
}
