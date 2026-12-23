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
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

private const val BAR = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private val BARS = KeptClasses<String, ClassDef>()

/** The message bar, whose chat, account and message being edited undo keeps to. */
internal fun messageBarHosts(build: File): List<ClassDef> =
    BARS.hostsOf(build.path) { FixtureDex.classes(build, setOf(BAR)).values.toList() }

class MessageUndoFixtureTest {
    private fun context(hosts: List<ClassDef>) = PatchContexts.of(ExtensionDex.classes() + hosts)

    private fun BytecodePatchContext.stub(name: String) =
        tgMutableClassDefBy(MESSAGE_BOX).methods.single { it.origName == name }.controlBody().filter { it.opcode != Opcode.NOP }

    @Test fun `the message box's place is the chat it sends to, its account and the message being edited`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(messageBarHosts(build))
            val site = context.resolveMessagePlace()
            // The account is the number the bar's own code gets each of Telegram's per-account classes with, all over.
            val asked = context.tgMutableClassDefBy(BAR).methods.flatMap { method ->
                method.controlBody().zipWithNext().filter { (load, call) -> load.opcode == Opcode.IGET && call.opcode == Opcode.INVOKE_STATIC &&
                    call.controlRef()!!.let { it.substringBefore("->") == it.substringAfter("(I)", "") } && call.namedRegisters() == load.namedRegisters().take(1) }
                    .map { (load, _) -> load.controlRef()!! }
            }
            val most = asked.groupingBy { it }.eachCount().maxByOrNull { it.value }!!
            assertEquals("$name: $most", site.account, most.key)
            assertTrue("$name: $most", most.value > 30)
            assertTrue("$name: a chat's id", site.dialog.startsWith("$BAR->") && site.dialog.endsWith(":J"))

            site.insert(context)
            assertEquals(name, listOf(BAR, site.dialog), context.stub("barDialog").mapNotNull { it.controlRef() })
            assertEquals(name, listOf(BAR, site.account), context.stub("barAccount").mapNotNull { it.controlRef() })
            // Google Play's build has another name for the message's class, so it's read back under Telegram's own.
            assertEquals(name, listOf(BAR, "$BAR->getEditingMessageObject()Lorg/telegram/messenger/MessageObject;"),
                context.stub("barEdited").mapNotNull { it.controlRef() })
        }
    }

    @Test fun `a message bar that no longer says which chat it is in is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            assertThrows("${build.name}: no bar", PatchException::class.java) { context(emptyList()).resolveMessagePlace() }
            for (gone in listOf(listOf("I", "J"), emptyList())) {
                val hosts = messageBarHosts(build).map { cls ->
                    if (cls.origType != BAR) cls else FixtureDex.FixtureClassDef((cls as FixtureDex.FixtureClassDef).versionCode, ImmutableClassDef(cls.type, cls.accessFlags,
                        cls.superclass, cls.interfaces, cls.sourceFile, cls.annotations, cls.fields, cls.methods.filterNot { method ->
                            if (gone.isEmpty()) method.origName == "getEditingMessageObject"
                            else method.returnType == "V" && method.parameterTypes.map { it.toString() }.sorted() == gone
                        }))
                }
                assertThrows("${build.name}: $gone", PatchException::class.java) { context(hosts).resolveMessagePlace() }
            }
        }
    }
}
