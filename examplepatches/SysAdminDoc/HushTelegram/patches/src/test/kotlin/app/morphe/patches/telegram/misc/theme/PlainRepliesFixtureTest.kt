/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.theme

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import app.morphe.util.namedRegisters
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Plain replies and quotes: the one question in a reply line's color lookup, on every build. */
class PlainRepliesFixtureTest {
    private fun hosts(build: File): List<ClassDef> = HOSTS.hostsOf(build.path) {
        FixtureDex.classesWhere(build, { true }) { it.picksReplyColors() }
    }

    private fun context(build: File): BytecodePatchContext = PatchContexts.of(ExtensionDex.classes() + hosts(build).map(ImmutableClassDef::of))

    private fun shapes(body: List<Instruction>) = body.map { listOf(it.opcode, it.namedRegisters(), it.origRef(), (it as? WideLiteralInstruction)?.wideLiteral) }

    @Test fun `the hook sits where every line that has a person comes by and jumps to the theme's own color`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            assertEquals("$name: one reply line", 1, hosts(build).size)
            val site = context(build).resolvePlainReplies()
            val stock = ImmutableMethod.of(site.method)
            val before = stock.controlBody()
            val a = ControlFlow.of(stock)
            site.rehearse()
            assertEquals("$name: a rehearsal leaves it alone", shapes(before), shapes(site.method.controlBody()))
            site.apply()
            val after = site.method.controlBody()
            val b = ControlFlow.of(site.method)
            assertEquals("$name: registers", stock.implementation!!.registerCount, site.method.implementation!!.registerCount)
            assertEquals("$name: four instructions", before.size + 4, after.size)

            val at = site.at
            val hook = after.subList(at, at + 4)
            assertEquals(name, listOf(Opcode.IGET, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_NEZ), hook.map { it.opcode })
            assertEquals("$name: the color Telegram reads next", before[at + 1].controlRef(), hook[0].controlRef())
            assertEquals(name, PLAIN_HOOK, hook[1].controlRef())
            val (scratch, message) = hook[0].namedRegisters()
            val type = before[at].namedRegisters()[0]
            assertEquals("$name: the color first, the kind of line second", listOf(scratch, type), hook[1].namedRegisters())
            assertEquals(name, listOf(listOf(scratch), listOf(scratch)), hook.drop(2).map { it.namedRegisters() })
            assertEquals("$name: the message Telegram reads next", before[at + 1].namedRegisters()[1], message)
            // The kind of line is the method's one number.
            val copy = a.writesReaching(at, type).single()
            assertEquals("$name: the kind of line", stock.parameterRegisterNumber(stock.origParameterTypes.indexOf("I")), before[copy].namedRegisters()[1])

            fun moved(i: Int) = if (i < at) i else i + 4
            assertEquals("$name: yes takes the plain answer, no goes on", setOf(at + 4, moved(site.plain)), b.normal[at + 3].toSet())
            assertEquals("$name: Telegram's code as it was", shapes(before), shapes(after.subList(0, at) + after.drop(at + 4)))
            for (i in before.indices) {
                assertEquals("$name: stock path $i", a.normal[i].map { if (it == at) at else moved(it) }, b.normal[moved(i)])
            }
            // The plain answer reads nothing the hook wrote or skipped.
            val wanted = RegisterLiveness.of(stock).liveInto(site.plain)
            assertTrue("$name: the scratch register is nobody's", scratch !in wanted && scratch !in RegisterLiveness.of(stock).liveInto(at))
            for (register in wanted) assertEquals("$name: v$register at the plain answer", a.writesReaching(site.plain, register), a.writesReaching(at, register))

            // From there nothing looks a person up: the line, tint and name are theme colors.
            val plain = before.subList(site.plain, site.plain + 15)
            assertEquals("$name: no second or third color", 0L, before[a.writesReaching(site.plain, plain[0].namedRegisters()[0]).single()].let { (it as WideLiteralInstruction).wideLiteral })
            assertEquals("$name: the line color, its tint and the name color", 3, plain.count { it.opcode == Opcode.INVOKE_STATIC })
            assertEquals("$name: two theme colors", 2, plain.filter { it.opcode == Opcode.SGET }.map { it.controlRef() }.distinct().size)
        }
    }

    @Test fun `a lookup that changed is refused before anything is written`() {
        for (build in Fixtures.declaredBuilds()) {
            val cases = listOf<Pair<String, (PlainRepliesSite) -> Unit>>(
                "a reply's color lookup asks which kind of line it is another way (0)" to { s -> s.method.replaceInstruction(s.at + 1, "nop") },
                "a reply's plain colors are missing or ambiguous (0)" to { s -> s.method.replaceInstruction(s.plain, "nop") },
            )
            for ((why, change) in cases) {
                val context = context(build)
                val site = context.resolvePlainReplies()
                change(site)
                val changed = shapes(site.method.controlBody())
                assertEquals(build.name, why, assertThrows(PatchException::class.java) { context.resolvePlainReplies() }.message)
                assertEquals("${build.name}: untouched", changed, shapes(site.method.controlBody()))
            }
        }
    }

    companion object {
        private val HOSTS = KeptClasses<String, ClassDef>()
        @AfterClass @JvmStatic fun releaseFixtures() { HOSTS.kept.clear() }
    }
}
