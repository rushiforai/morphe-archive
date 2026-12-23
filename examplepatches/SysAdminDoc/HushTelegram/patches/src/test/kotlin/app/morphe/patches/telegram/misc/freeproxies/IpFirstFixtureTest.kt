/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.freeproxies

import app.morphe.Fixtures
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** IPv4 or IPv6 first: the extension answers between Telegram's own pick and its connection code, and nowhere else. */
class IpFirstFixtureTest {
    private val fixture = FreeProxiesFixtureTest()

    @Test fun `the extension's answer is the one that reaches Telegram's connection code`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = fixture.contextOf(build)
            fun check() = context.tgMutableClassDefBy(CONNECTIONS_MANAGER).methods.single { it.origName == "checkConnection" && it.parameterTypes.isEmpty() }
            val stock = ImmutableMethod.of(check()).controlBody()
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { freeProxiesPatch.execute(context) })

            val method = check()
            val now = method.controlBody()
            val pick = stock.indexOfFirst { it.controlRef() == IP_STRATEGY }
            val (answer) = stock[pick + 1].namedRegisters()
            assertEquals("$name: two instructions", stock.size + 2, now.size)
            assertEquals("$name: Telegram's pick goes to the extension", listOf(Opcode.INVOKE_STATIC, IP_FIRST_STRATEGY, listOf(answer)),
                listOf(now[pick + 2].opcode, now[pick + 2].controlRef(), now[pick + 2].namedRegisters()))
            assertEquals("$name: and comes back in its place", listOf(Opcode.MOVE_RESULT, listOf(answer)), listOf(now[pick + 3].opcode, now[pick + 3].namedRegisters()))
            for (i in stock.indices) {
                val j = if (i <= pick + 1) i else i + 2
                assertEquals("$name: stock $i", listOf(stock[i].opcode, stock[i].namedRegisters(), stock[i].origRef()),
                    listOf(now[j].opcode, now[j].namedRegisters(), now[j].origRef()))
            }
            val set = now.indices.single { now[it].controlRef() == SET_IP_STRATEGY }
            assertEquals("$name: nothing else reaches the call", setOf(pick + 3), ControlFlow.of(method).writesReaching(set, now[set].namedRegisters()[1]))
            assertEquals("$name: the build flag", 1L, fixture.run { context.flag("ipFirst") })
        }
    }

    @Test fun `a build that picks its address some other way leaves the choice out and the rest in`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = fixture.contextOf(build)
            context.tgMutableClassDefBy(CONNECTIONS_MANAGER).methods.removeAll { it.origName == "checkConnection" }
            val warnings = PatchLogCapture.warnings { freeProxiesPatch.execute(context) }
            assertTrue("$name: $warnings", warnings.single().endsWith("The patch goes on without IPv4 or IPv6 first."))
            assertEquals("$name: the choice stays off", 0L, fixture.run { context.flag("ipFirst") })
            for (flag in listOf("freeProxies", "proxyOrder", "proxyCheckAll")) assertEquals("$name: $flag", 1L, fixture.run { context.flag(flag) })
        }
    }
}
