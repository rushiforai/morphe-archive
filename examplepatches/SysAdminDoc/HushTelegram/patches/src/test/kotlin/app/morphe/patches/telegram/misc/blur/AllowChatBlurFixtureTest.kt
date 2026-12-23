/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blur

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test
import app.morphe.util.names.origRef
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy

/** Telegram's chat blur rating, its speed rating, the windows asking for the top refresh rate, and the runtime. */
class AllowChatBlurFixtureTest {
    @Test fun `the extension answers first and a no runs Telegram's own rating`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val rating = context.resolveAllowChatBlur()
            val old = ImmutableMethod.of(rating)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { allowChatBlurPatch.execute(context) })

            val before = old.controlBody()
            val after = rating.controlBody()
            assertEquals("$name: four instructions", before.size + 4, after.size)
            assertEquals(Opcode.INVOKE_STATIC, after[0].opcode)
            assertEquals("$CHAT_BLUR->allowed()Z", after[0].controlRef())
            assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN), after.subList(1, 4).map { it.opcode })
            assertEquals(listOf(0), after[1].namedRegisters())
            val flow = ControlFlow.of(rating)
            assertEquals("$name: a no runs the stock rating", listOf(3, 4), flow.normal[2].sorted())
            assertStock("$name: blur", before, after.drop(4))
            assertEquals(1L, status(context, "allowChatBlur"))
        }
    }

    @Test fun `the slower-phone answer comes before Telegram's speed rating and a negative runs it`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val speed = context.resolveSlowerPhone().method!!
            val old = ImmutableMethod.of(speed)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { allowChatBlurPatch.execute(context) })

            val after = speed.controlBody()
            assertEquals("$name: four instructions", old.controlBody().size + 4, after.size)
            assertEquals("$SLOWER_PHONE->performanceClass()I", after[0].controlRef())
            assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_LTZ, Opcode.RETURN), after.take(4).map { it.opcode })
            for (i in 1..3) assertEquals("$name: answer register $i", listOf(0), after[i].namedRegisters())
            assertEquals("$name: a negative runs the stock rating", listOf(3, 4), ControlFlow.of(speed).normal[2].sorted())
            assertStock("$name: speed rating", old.controlBody(), after.drop(4))
            assertEquals(1L, status(context, "slowerPhone"))
        }
    }

    @Test fun `every read of the top refresh rate on its way into a window goes past the extension`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveRefreshRate()
            assertEquals("$name: ${plan.missing}", null, plan.missing)
            val reads = plan.sites.groupBy({ it.first }, { it.second })
            assertEquals("$name: both setters", 2, reads.keys.count { it.origName == "setPreferredMaxRefreshRate" })
            val stock = reads.keys.associateWith { ImmutableMethod.of(it).controlBody() }
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { allowChatBlurPatch.execute(context) })

            for ((method, indices) in reads) {
                val where = "$name: ${method.origName}"
                val before = stock.getValue(method)
                val after = method.controlBody()
                assertEquals("$where: two instructions a read", before.size + 2 * indices.size, after.size)
                val hooks = mutableSetOf<Int>()
                for ((n, read) in indices.sorted().withIndex()) {
                    val at = read + 2 * n
                    val rate = before[read].namedRegisters().single()
                    assertEquals("$where: read $read", MAX_REFRESH_RATE, after[at].controlRef())
                    assertEquals("$where: hook $read", Opcode.INVOKE_STATIC_RANGE, after[at + 1].opcode)
                    assertEquals("$REFRESH_RATE->rate(F)F", after[at + 1].controlRef())
                    assertEquals("$where: hook register $read", listOf(rate), after[at + 1].namedRegisters())
                    assertEquals("$where: result $read", listOf(Opcode.MOVE_RESULT to listOf(rate)),
                        listOf(after[at + 2].opcode to after[at + 2].namedRegisters()))
                    hooks += at + 1
                    hooks += at + 2
                }
                assertStock(where, before, after.filterIndexed { i, _ -> i !in hooks })
            }
            assertEquals(1L, status(context, "limit60Hz"))
        }
    }

    @Test fun `a build missing either speed target still gets the blur switch`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            // Without AndroidUtilities nothing reads the top rate, and without its speed rating
            // SharedConfig has nothing to answer.
            val config = FixtureDex.classesWhere(build, { true }) { it.origDefiningClass == SHARED_CONFIG }
            // The build's own name for the speed rating, read through a context that has it.
            val speed = PatchContexts.of(ExtensionDex.classes() + config.map(ImmutableClassDef::of)).resolveSlowerPhone().method!!
            val context = PatchContexts.of(ExtensionDex.classes() + config.map { owner ->
                withMethods(owner, owner.methods.filter { it.name != speed.name || it.parameterTypes.isNotEmpty() || it.returnType != "I" })
            })
            val warnings = PatchLogCapture.warnings { allowChatBlurPatch.execute(context) }
            assertEquals("$name: $warnings", listOf(
                "Allow chat blur on slower phones: Telegram's speed rating changed (0 found). The patch goes on without Treat this phone as a slower one.",
                "Allow chat blur on slower phones: Telegram's refresh rate setters changed (0 read the top rate). The patch goes on without Limit the screen to 60 Hz.",
            ), warnings)
            assertEquals(1L, status(context, "allowChatBlur"))
            assertEquals(0L, status(context, "slowerPhone"))
            assertEquals(0L, status(context, "limit60Hz"))
        }
    }

    /** SharedConfig, AndroidUtilities and every other class that reads the screen's top rate. */
    private fun hosts(build: File) = FixtureDex.classesWhere(build, { true }) { method ->
        method.origDefiningClass == SHARED_CONFIG || method.controlBody().any { it.controlRef() == MAX_REFRESH_RATE }
    }.map(ImmutableClassDef::of)

    private fun status(context: BytecodePatchContext, name: String) =
        (context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral

    private fun withMethods(owner: ClassDef, methods: Iterable<Method>): ClassDef {
        val copy = ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
            owner.annotations, owner.fields, methods)
        // The build's version code is what names the copy's classes and methods.
        return if (owner is FixtureDex.FixtureClassDef) FixtureDex.FixtureClassDef(owner.versionCode, copy) else copy
    }

    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode

    private fun assertStock(what: String, before: List<Instruction>, after: List<Instruction>) {
        assertEquals("$what: length", before.size, after.size)
        for (i in before.indices) {
            assertEquals("$what: stock $i", listOf(kind(before[i].opcode), before[i].namedRegisters(), before[i].origRef()),
                listOf(kind(after[i].opcode), after[i].namedRegisters(), after[i].origRef()))
        }
    }
}
