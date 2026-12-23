/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.links

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Open links in Instant View on every declared build: the browser says when a page has loaded, and only the phone's half of its loader runs. */
class InstantViewLinksFixtureTest {
    @Test fun `every build's browser says when a page has loaded and keeps every stock instruction`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val (site, missing) = context.resolveInstantViewLinks()
            assertNull("$name: $missing", missing)
            val stock = ImmutableMethod.of(site!!.loaded)
            assertEquals("$name: no warning", emptyList<String>(), PatchLogCapture.warnings { instantViewLinksPatch.execute(context) })

            val loaded = context.tgMutableClassDefBy(site.container).methods.single { it.signature() == stock.signature() }
            val now = loaded.instructions()
            val registers = stock.implementation!!.registerCount
            assertEquals("$name: the extension hears it first", listOf(Opcode.INVOKE_STATIC, INSTANT_VIEW_LOADED), listOf(now[0].opcode, now[0].origRef()))
            assertEquals("$name: with the page's own view", listOf(registers - 3), now[0].namedRegisters())
            assertEquals("$name: every stock instruction follows", stock.instructions().map(::operands), now.drop(1).map(::operands))
            assertEquals("$name: registers are kept", registers, loaded.implementation!!.registerCount)
            assertEquals("$name: the build flag", 1, context.flag())
        }
    }

    @Test fun `a page is built on the phone and Telegram's server isn't asked for it`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val site = context.resolveInstantViewLinks().first!!
            instantViewLinksPatch.execute(context)

            // The menu makes the same request itself, so what the stub calls of the loader has to leave it out.
            val building = stub(context, "buildHere")
            val loader = context.tgMutableClassDefBy(site.loader)
            val called = building.mapNotNull { it.call()?.toString() }.filter { it.startsWith("${site.loader}->") }
            assertEquals("$name: makes a loader and starts its build", listOf("${site.loader}-><init>(I)V", site.build), called)
            for (method in loader.methods.filter { it.signature() in called }) {
                assertTrue("$name: ${method.name} asks nobody", method.instructions().none { it.origRef() == ASK_FOR_PAGE })
            }
            assertEquals("$name: the server's half counts as over", listOf(site.answered), building.filter { it.opcode == Opcode.IPUT_BOOLEAN }.map { it.reference() })

            // It reads the browser through the menu's own fields, and opens the page the way its row does.
            assertTrue(name, site.open in stub(context, "openBuilt").mapNotNull { it.call()?.toString() })
            val menu = context.tgMutableClassDefBy(menuOf(build).definingClass).methods.single { it.origName == PAGE_LOADER }.instructions().mapNotNull { it.reference() }
            for (field in listOf(site.tabViewer, site.front, site.account, site.kept, site.web, site.isWeb)) assertTrue("$name: $field", field in menu)
        }
    }

    @Test fun `a build whose browser changed leaves the switch out and the browser alone`() {
        class Case(val name: String, val reason: String, val hosts: (MutableList<ClassDef>) -> Unit = {}, val context: (BytecodePatchContext) -> Unit = {})
        for (build in Fixtures.declaredBuilds()) {
            val site = PatchContexts.of(ExtensionDex.classes() + hosts(build)).resolveInstantViewLinks().first!!
            fun without(member: String) = { context: BytecodePatchContext ->
                val left = context.tgMutableClassDefBy(member.substringBefore("->")).methods
                assertTrue("${build.name}: $member", left.removeAll { it.signature() == member })
            }
            val cases = listOf(
                Case("no menu loader", "the in-app browser's Instant View loader", hosts = { hosts ->
                    hosts.removeAll { cls -> cls.methods.any { it.origName == PAGE_LOADER } }
                }),
                Case("no page heard", "where the browser hears that a page has loaded", hosts = { hosts -> hosts.removeAll { it.type == site.container } }),
                Case("no open", "Telegram's own open of an Instant View", context = without(site.open)),
                Case("no cancel", "the loader's cancel", context = without(site.cancel)),
            )
            for (case in cases) {
                val where = "${build.name} ${case.name}"
                val hosts = hosts(build).toMutableList()
                case.hosts(hosts)
                val context = PatchContexts.of(ExtensionDex.classes() + hosts)
                case.context(context)
                val watched = hosts.map { it.type }.filter { it == site.container }
                fun bodies() = watched.map { type -> context.tgMutableClassDefBy(type).methods.map { m -> m.instructions().map(::operands) } }
                val before = bodies()
                val warnings = PatchLogCapture.warnings { instantViewLinksPatch.execute(context) }
                assertTrue("$where: $warnings", case.reason in warnings.single())
                assertTrue(warnings.single(), warnings.single().endsWith("The patch goes on without opening links in Instant View."))
                assertEquals("$where: the browser stays as it was", before, bodies())
                assertEquals("$where: the switch stays off", 0, context.flag())
            }
        }
    }

    /** The menu's loader, which the browser's web pages all inherit an empty one of. */
    private fun menuOf(build: File): Method = hosts(build).flatMap { it.methods }.single(::isTheMenus)

    private fun isTheMenus(method: Method) = method.origName == PAGE_LOADER && method.instructions().any { it.opcode == Opcode.NEW_INSTANCE }

    /** The menu's loader, the browser and its tab, what they read, and the class that hears a page has loaded. */
    private fun hosts(build: File): List<ClassDef> = KEPT.hostsOf(build.name) {
        val menu = FixtureDex.classesWhere(build, { true }, ::isTheMenus)
        val body = menu.flatMap { it.methods }.single(::isTheMenus).instructions()
        val loader = body.first { it.opcode == Opcode.NEW_INSTANCE }.reference()!!
        val calls = body.mapNotNull { it.call() }
        val web = calls.first { it.name == "getWebView" }.returnType
        val types = calls.map { it.definingClass } + body.filter { it.opcode == Opcode.IGET_OBJECT }.map { it.reference()!!.substringAfter(':').removePrefix("[") } +
            listOf(loader, web, "Lorg/telegram/tgnet/TLRPC\$WebPage;", "Lorg/telegram/tgnet/tl/TL_iv\$Page;")
        val named = FixtureDex.classes(build, types.filter { it.startsWith("L") && !it.startsWith("Ljava/") && !it.startsWith("Landroid/") }.toSet()).values
        val hears = FixtureDex.classesWhere(build, { true }) { method ->
            method.instructions().any { it.call()?.let { call -> call.definingClass == loader && call.parameterTypes.map(CharSequence::toString) == listOf(web) } == true }
        }
        (menu + named + hears).distinctBy { it.type }
    }

    private fun stub(context: BytecodePatchContext, name: String) =
        context.tgMutableClassDefBy(INSTANT_VIEW_LINKS).methods.single { it.origName == name }.instructions()

    private fun BytecodePatchContext.flag() =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "instantViewLinks" }.instructions()[0] as NarrowLiteralInstruction).narrowLiteral

    private fun operands(instruction: Instruction): List<Any?> = listOf(instruction.opcode, instruction.namedRegisters(), instruction.origRef())

    private fun Instruction.reference(): String? = (this as? ReferenceInstruction)?.reference?.toString()

    private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    private companion object {
        val KEPT = KeptClasses<String, ClassDef>()
    }
}
