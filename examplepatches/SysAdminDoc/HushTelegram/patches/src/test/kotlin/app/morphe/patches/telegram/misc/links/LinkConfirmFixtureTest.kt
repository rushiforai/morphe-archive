/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.links

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Open links without asking (#154) on every declared build: Telegram's Open this link? question asks the switch first. */
class LinkConfirmFixtureTest {
    @Test fun `every build's Open this link question asks the switch first and keeps every stock instruction`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + questionHosts(build))
            val (plan, missing) = context.resolveLinkConfirm()
            assertNull("$name: $missing", missing)
            val method = plan!!.method
            val stock = ImmutableMethod.of(method)
            val registers = stock.implementation!!.registerCount
            // Static, so the link is the second parameter: context, link, four flags, a long, then three objects.
            assertEquals("$name: the link's register", registers - 10, plan.url)
            assertEquals("$name: the ask flag's register", plan.url + 3, plan.ask)
            assertEquals("$name: no warning", emptyList<String>(), PatchLogCapture.warnings { linkConfirmPatch.execute(context) })

            val before = stock.instructions()
            val after = method.instructions()
            assertEquals("$name: the switch is asked with the link through the ask flag",
                listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT), after.take(2).map { it.opcode })
            assertEquals(LINK_CONFIRM_ASK, after[0].origRef())
            assertEquals((plan.url..plan.ask).toList(), after[0].namedRegisters())
            assertEquals("$name: its answer goes where the question reads the flag", listOf(plan.ask), after[1].namedRegisters())
            assertEquals("$name: every stock instruction follows", before.map(::operands), after.drop(2).map(::operands))
            assertEquals("$name: registers are kept", registers, method.implementation!!.registerCount)

            // The one read of the flag still chooses between the dialog and the browser dispatcher.
            val flow = ControlFlow.of(method)
            val test = after.indices.single { at ->
                after[at].opcode in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ) && (after[at] as OneRegisterInstruction).registerA == plan.ask
            }
            assertEquals("$name: the test reads the answer", 2, flow.normal[test].size)
            assertFlag(context, "linkConfirmSkip", true)
        }
    }

    @Test fun `a build whose question moved keeps the rest of the patch and leaves the switch out`() {
        class Case(val name: String, val reason: String, val hosts: (MutableList<ClassDef>) -> Unit = {},
                   val context: (BytecodePatchContext) -> Unit = {})
        val cases = listOf(
            Case("no question", "Telegram's Open this link? question is missing or ambiguous", hosts = { hosts ->
                hosts.removeAll { cls -> cls.methods.any(::isTheQuestion) }
            }),
            // A flag overwritten before it's read would leave the switch's answer unread.
            Case("flag overwritten", "writes over parameter 4", context = { context ->
                val method = question(context)
                method.addInstructions(0, "const/16 v${method.implementation!!.registerCount - 7}, 0x1")
            }),
            // A second test of the flag means Telegram reads it for something more than the dialog.
            Case("flag read twice", "no longer reads its ask flag once", context = { context ->
                val method = question(context)
                val ask = method.implementation!!.registerCount - 7
                method.addInstructionsWithLabels(0, "if-eqz v$ask, :hush_next", ExternalLabel("hush_next", method.getInstruction(0)))
            }),
            // A branch back to the question's first instruction would go round the switch.
            Case("jump to the start", "something jumps back to the start of the question", context = { context ->
                val method = question(context)
                method.addInstructionsWithLabels(method.instructions().size, "goto :hush_back", ExternalLabel("hush_back", method.getInstruction(0)))
            }),
        )
        for (build in Fixtures.declaredBuilds()) for (case in cases) {
            val where = "${build.name} ${case.name}"
            val hosts = questionHosts(build).toMutableList()
            case.hosts(hosts)
            val context = PatchContexts.of(ExtensionDex.classes() + hosts)
            case.context(context)
            val before = hosts.filter { cls -> cls.methods.any(::isTheQuestion) }.map { it.origType }
                .associateWith { type -> context.tgMutableClassDefBy(type).methods.map { it.instructions().map(::operands) } }
            val warnings = PatchLogCapture.warnings { linkConfirmPatch.execute(context) }
            assertEquals("$where: $warnings", 1, warnings.size)
            assertTrue("$where: ${warnings.single()}", case.reason in warnings.single())
            assertTrue(warnings.single(), "The patch goes on without opening links without asking." in warnings.single())
            assertEquals("$where: Telegram's question stays as it was", before,
                before.keys.associateWith { type -> context.tgMutableClassDefBy(type).methods.map { it.instructions().map(::operands) } })
            assertFlag(context, "linkConfirmSkip", false)
        }
    }

    private fun question(context: BytecodePatchContext): MutableMethod =
        context.resolveLinkConfirm().first?.method ?: error("the question resolves before the case changes it")

    /** The question as the fixtures write it: the title, the mailto check and the ask flag, the fifth parameter. */
    private fun isTheQuestion(method: Method) = method.parameterTypes.size == 10 &&
        method.instructions().any { it.origRef() == OPEN_URL_TITLE } && method.instructions().any { it.origRef() == "mailto" }

    /** The classes that load the Open this link? title: Telegram's question and its two lookalikes. */
    private fun questionHosts(build: File): List<ClassDef> {
        val hosts = FixtureDex.classesWhere(build, HOST_CENSUS, { true }) { method ->
            method.instructions().any { it.origRef() == OPEN_URL_TITLE }
        }
        assertEquals("${build.name}: the question's class", 1, hosts.count { cls -> cls.methods.any(::isTheQuestion) })
        return hosts
    }

    private fun assertFlag(context: BytecodePatchContext, name: String, enabled: Boolean) {
        val body = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.instructions()
        assertEquals(Opcode.CONST_4, body[0].opcode)
        assertEquals(name, if (enabled) 1 else 0, (body[0] as NarrowLiteralInstruction).narrowLiteral)
    }

    private fun operands(instruction: Instruction): List<Any?> = listOf(
        instruction.opcode, instruction.namedRegisters(), instruction.origRef(),
        (instruction as? WideLiteralInstruction)?.wideLiteral,
    )

    private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    private companion object {
        val HOST_CENSUS = FixtureDex.ClassCensus()
    }
}
