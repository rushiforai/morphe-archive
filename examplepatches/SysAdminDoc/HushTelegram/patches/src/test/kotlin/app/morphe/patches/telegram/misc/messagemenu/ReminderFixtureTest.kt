/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.namedRegisters
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private val HOSTS = KeptClasses<String, ClassDef>()

/** The class holding Telegram's time picker, the interface it answers and the colors it's drawn in. */
internal fun reminderHosts(build: File, base: List<ClassDef>): List<ClassDef> {
    val have = base.map { it.type }.toSet()
    val owners = FixtureDex.classesWhere(build, { true }) { it.isReminderPicker() }
    val picker = owners.flatMap { it.methods }.single { it.isReminderPicker() }
    val parts = FixtureDex.classes(build, picker.origParameterTypes.let { setOf(it[5], it[7]) }).values
    return (owners + parts).filter { it.type !in have }.distinctBy { it.type }.map(ImmutableClassDef::of)
}

/** Remind me: the picker it opens, the two scheduled sends behind it, and a clean refusal on a build without them. */
class ReminderFixtureTest {
    companion object {
        @AfterClass @JvmStatic fun letGo() = HOSTS.kept.clear()
    }

    private fun hosts(build: File) = HOSTS.getOrPut(build.name) { MessageMenuFixtureTest().hosts(build) }

    /** What each register of a stub's one call holds: "pN" for the stub's own argument register, a number for a literal, or what made it. */
    private fun arguments(stub: Method, call: String): List<String> {
        val first = stub.implementation!!.registerCount - stub.parameterTypes.fold(0) { sum, type -> sum + if (type.toString() == "J" || type.toString() == "D") 2 else 1 }
        val holds = mutableMapOf<Int, String>()
        for (instruction in stub.controlBody()) {
            val registers = instruction.namedRegisters()
            if (instruction.controlRef() == call) return registers.map { holds[it] ?: "?" }
            when (instruction.opcode) {
                Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_FROM16 -> holds[registers[0]] = "p${registers[1] - first}"
                Opcode.MOVE_WIDE_FROM16 -> { holds[registers[0]] = "p${registers[1] - first}"; holds[registers[0] + 1] = "p${registers[1] - first + 1}" }
                Opcode.CONST_4, Opcode.CONST_16 -> holds[registers[0]] = (instruction as NarrowLiteralInstruction).narrowLiteral.toString()
                Opcode.CONST_WIDE_16 -> (instruction as WideLiteralInstruction).wideLiteral.toString().let { holds[registers[0]] = it; holds[registers[0] + 1] = it }
                Opcode.NEW_INSTANCE -> holds[registers[0]] = "new ${instruction.controlRef()}"
                Opcode.MOVE_RESULT_OBJECT -> holds[registers[0]] = "result"
                else -> {}
            }
        }
        throw AssertionError("${stub.name} never calls $call")
    }

    @Test fun `the item opens the picker behind Set reminder for your own chat and sends with Telegram's two scheduled sends`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })
            val stubs = context.tgMutableClassDefBy(REMINDER).methods.associateBy { it.origName }
            val picker = hosts(build).flatMap { it.methods }.single { it.isReminderPicker() }
            val types = picker.origParameterTypes
            val open = "${picker.origDefiningClass}->${picker.origName}${picker.origDescriptor}"
            // Your own chat, no date chosen yet, no repeat and no repeat choice, the caller's answer, nothing on closing, and the plain colors.
            assertEquals("$name: the picker's arguments",
                listOf("p0", "p1", "p2", "-1", "-1", "0", "1", "p3", "0", "new ${types[7]}", "0"), arguments(stubs.getValue("pick"), open))
            assertEquals("$name: the answer it takes", types[5],
                stubs.getValue("pick").controlBody().single { it.opcode == Opcode.CHECK_CAST }.controlRef())
            assertEquals("$name: the answer the extension makes", types[5],
                stubs.getValue("pickerAnswer").controlBody().single { it.opcode == Opcode.CONST_CLASS }.controlRef())

            // The forward keeps names and captions, makes a sound, goes to your own chat at the date and never repeats.
            assertEquals("$name: the scheduled forward",
                listOf("result", "p1", "p2", "p3", "0", "0", "1", "p4", "0", "0", "-1", "0", "0", "0", "0", "0"),
                arguments(stubs.getValue("forwardAt"), FORWARD_SEND))

            // The link goes out through the text send Forward as copy uses, with the date where that one has none.
            val text = context.resolveCopySends()!!.first
            val send = text.method.let { "${it.origDefiningClass}->${it.origName}${it.origDescriptor}" }
            val now = arguments(context.tgMutableClassDefBy(MESSAGE_MENU).methods.single { it.origName == "sendText" }, send)
            val later = arguments(stubs.getValue("linkAt"), send)
            val changed = later.indices.filter { later[it] != now[it] }
            assertEquals("$name: only the date differs from a send right now", listOf("p4"), changed.map { later[it] })
            assertEquals("$name: it's the first number after the notify flag", "1" to "0", later[changed.single() - 1] to later[changed.single() + 1])
            assertEquals("$name: and a send right now has none", "0", now[changed.single()])

            assertEquals(name, "Lorg/telegram/messenger/R\$drawable;->msg_notifications:I", stubs.getValue("icon").controlBody().first().controlRef())
            assertEquals(name, "Lorg/telegram/messenger/ChatObject;->isChannel(Lorg/telegram/tgnet/TLRPC\$Chat;)Z",
                stubs.getValue("channel").controlBody().mapNotNull { it.controlRef() }.last())
            assertEquals("$name: the build flag", 1L, flag(context.tgMutableClassDefBy(SETTINGS_STATUS), "remindMe"))
        }
    }

    @Test fun `a build without the picker or with another answer leaves Remind me out and the menu goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            // Making a context picks this build's names, which reading the picker needs.
            PatchContexts.of(hosts(build))
            val picker = hosts(build).flatMap { it.methods }.single { it.isReminderPicker() }
            val answer = picker.parameterTypes[5].toString()
            val broken = mapOf(
                "the picker" to hosts(build).map { cls -> if (cls.type == picker.definingClass) cls.with { methods -> methods.filter { !it.isReminderPicker() } } else cls },
                "the picker's answer" to hosts(build).map { cls -> if (cls.type == answer) cls.with { emptyList() } else cls },
            )
            for ((what, classes) in broken) {
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
                assertEquals("$name without $what: $warnings", 1, warnings.size)
                assertTrue(warnings.single(), "goes on without Remind me" in warnings.single())
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS)
                assertTrue("$name: the build flag stays off", flag(status, "remindMe") != 1L)
                assertEquals("$name: the menu's own goes on", 1L, flag(status, "messageMenuRepeat"))
            }
        }
    }

    private fun flag(status: ClassDef, name: String) =
        (status.methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    /** This class with other methods, still read through its build's name table. */
    private fun ClassDef.with(change: (List<Method>) -> List<Method>): ClassDef {
        val copy = ImmutableClassDef(type, accessFlags, superclass, interfaces, sourceFile, annotations, fields, change(methods.toList()))
        return if (this is FixtureDex.FixtureClassDef) FixtureDex.FixtureClassDef(versionCode, copy) else copy
    }
}
