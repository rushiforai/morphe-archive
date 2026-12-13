/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/** #28: the comment button opened a post's replies with the keyboard already over them. */
@Category(FixtureTests::class)
class OpenRepliesWithoutKeyboardFixtureTest {
    private val flags = listOf("noReplyKeyboard", "replyKeyboard")

    /** The notes screens, kept names, and the builder of their arguments, the one class that makes the flag's name. */
    private fun classes(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.definingClass.startsWith(NOTES_SCREENS) || REPLY_FOCUS_KEY in method.strings()
    }

    private fun opcodes(steps: List<Instruction>): List<Opcode> = steps.map { it.opcode }.filter { it != Opcode.NOP }

    private fun patched(context: BytecodePatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single { it.sameAs(method) }

    private fun hookCalls(context: BytecodePatchContext): Int {
        var calls = 0
        context.classDefForEach { owner ->
            if (owner.type.startsWith("Lapp/hushtumblr/")) return@classDefForEach
            owner.methods.forEach { method ->
                calls += method.instructionList().count { it.methodRef()?.toString() == REPLY_FOCUS_HOOK }
            }
        }
        return calls
    }

    @Test fun `each declared build hands the reply box flag to the extension right before the notes screen's arguments take it`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = classes(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val found = context.resolveReplyFocus()
            val name = "${build.name}: ${found.method.definingClass}->${found.method.name}"
            val stock = patched(context, found.method).instructionList()

            assertEquals("$name reads the flag's name", Opcode.SGET_OBJECT, stock[found.put - 2].opcode)
            val key = stock[found.put - 2].fieldRef()!!
            assertEquals("$name reads its own flag next", Opcode.IGET_BOOLEAN, stock[found.put - 1].opcode)
            assertEquals(name, found.flag, (stock[found.put - 1] as OneRegisterInstruction).registerA)
            assertEquals("$name puts the two together", listOf("Ljava/lang/String;", "Z"),
                stock[found.put].methodRef()!!.parameterTypes.map { it.toString() })
            val readers = classes.filter { owner ->
                owner.methods.any { method ->
                    method.instructionList().any { step ->
                        step.opcode == Opcode.SGET_OBJECT && step.fieldRef()?.let { it.definingClass == key.definingClass && it.name == key.name } == true
                    }
                }
            }.map { it.type }
            assertTrue("${build.name}: a post's notes read the flag under that name", NOTES_SCREEN in readers)
            assertTrue("${build.name}: a community post's notes read it too", readers.any { it.startsWith(COMMUNITY_NOTES) })
            val before = opcodes(stock)

            openRepliesWithoutKeyboardPatch.execute(context)

            val after = patched(context, found.method).instructionList()
            val at = found.put
            assertEquals("$name: the extension gets the flag", REPLY_FOCUS_HOOK, after[at].methodRef().toString())
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, after[at].opcode)
            assertEquals(name, listOf(found.flag), after[at].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, after[at + 1].opcode)
            assertEquals("$name: its answer goes where the flag was", found.flag, (after[at + 1] as OneRegisterInstruction).registerA)
            assertEquals("$name: and is what the arguments take", found.flag, after[at + 2].namedRegisters()[2])
            assertEquals("$name keeps every step of its own", before, opcodes(after.filterIndexed { i, _ -> i != at && i != at + 1 }))
            assertEquals("${build.name}: the flag is asked about once", 1, hookCalls(context))
            assertFlags(context, 1)
        }
    }

    @Test fun `a builder that stops passing its own flag refuses before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
            val found = context.resolveReplyFocus()
            val method = patched(context, found.method)
            method.addInstructions(found.put, "const/16 v${found.flag}, 0x1")
            val before = opcodes(method.instructionList())
            assertThrows(PatchException::class.java) { openRepliesWithoutKeyboardPatch.execute(context) }
            assertEquals(build.name, before, opcodes(patched(context, found.method).instructionList()))
            assertEquals(build.name, 0, hookCalls(context))
            assertFlags(context, 0)
        }
    }

    private fun assertFlags(context: BytecodePatchContext, expected: Int) {
        for (flag in flags) assertEquals(flag, expected, (context.mutableClassDefBy(SETTINGS_STATUS).methods.single {
            it.name == flag }.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
    }

    private companion object {
        const val NOTES_SCREENS = "Lcom/tumblr/notes/view/"
        const val NOTES_SCREEN = "Lcom/tumblr/notes/view/PostNotesFragment;"
        const val COMMUNITY_NOTES = "Lcom/tumblr/notes/view/communities/"
    }
}
