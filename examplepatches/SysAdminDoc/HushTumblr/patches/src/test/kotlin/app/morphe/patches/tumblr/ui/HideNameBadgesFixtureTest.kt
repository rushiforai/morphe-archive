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
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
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

/** Hide badges beside names: Tumblr's badge helper is asked first, so a name can be drawn without its badges. */
@Category(FixtureTests::class)
class HideNameBadgesFixtureTest {
    private val flags = listOf("hideNameBadges", "nameBadges")

    /** Every class with a method taking a blog's badges (the helper, a conversation), and a post's header. */
    private fun classes(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.definingClass == POST_HEADER || method.parameterTypes.any { it.toString() == BADGE_ACCESSORIES }
    }

    private fun opcodes(steps: List<Instruction>): List<Opcode> = steps.map { it.opcode }.filter { it != Opcode.NOP }

    private fun patched(context: BytecodePatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single { it.sameAs(method) }

    private fun hookCalls(context: BytecodePatchContext): Int {
        var calls = 0
        context.classDefForEach { owner ->
            if (owner.type.startsWith("Lapp/hushtumblr/")) return@classDefForEach
            owner.methods.forEach { method -> calls += method.instructionList().count { it.methodRef()?.toString() == NAME_BADGES_HOOK } }
        }
        return calls
    }

    /** The classes among [classes] that call a method [picked] accepts. */
    private fun callers(classes: List<ClassDef>, picked: (com.android.tools.smali.dexlib2.iface.reference.MethodReference) -> Boolean): Set<String> =
        classes.filter { owner ->
            owner.methods.any { m -> m.instructionList().any { step -> step.methodRef()?.let(picked) == true } }
        }.map { it.type }.toSet()

    @Test fun `each declared build asks the extension first in the badge list and the header check`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = classes(build)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val found = context.resolveNameBadges()
            assertEquals(build.name, found.icons.definingClass, found.header.definingClass)
            // A post's header asks the check, and a conversation's title goes through the helper.
            assertTrue("${build.name}: a post's header asks the check", POST_HEADER in callers(classes) { it.sameAs(found.header) })
            assertTrue("${build.name}: a conversation's title goes through the helper",
                CONVERSATION in callers(classes) { it.definingClass == found.icons.definingClass })
            val iconsBefore = opcodes(patched(context, found.icons).instructionList())
            val headerBefore = opcodes(patched(context, found.header).instructionList())

            hideNameBadgesPatch.execute(context)

            val icons = patched(context, found.icons).instructionList()
            val name = "${build.name}: ${found.icons.definingClass}->${found.icons.name}"
            assertAsked(name, icons, 3)
            assertEquals("$name: true gets an empty list", "Ljava/util/Collections;->emptyList()Ljava/util/List;", icons[3].methodRef().toString())
            assertEquals(name, Opcode.MOVE_RESULT_OBJECT, icons[4].opcode)
            assertEquals(name, Opcode.RETURN_OBJECT, icons[5].opcode)
            assertEquals("$name returns that list", (icons[4] as OneRegisterInstruction).registerA, (icons[5] as OneRegisterInstruction).registerA)
            assertEquals("$name keeps every step of its own", iconsBefore, opcodes(icons.drop(6)))

            val header = patched(context, found.header).instructionList()
            val headerName = "${build.name}: ${found.header.definingClass}->${found.header.name}"
            assertAsked(headerName, header, 2)
            assertEquals("$headerName: true answers no", 0, (header[3] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(headerName, Opcode.RETURN, header[4].opcode)
            assertEquals(headerName, (header[3] as OneRegisterInstruction).registerA, (header[4] as OneRegisterInstruction).registerA)
            assertEquals("$headerName keeps every step of its own", headerBefore, opcodes(header.drop(5)))

            assertEquals(build.name, 2, hookCalls(context))
            assertFlags(context, 1)
        }
    }

    @Test fun `a second header check refuses before either question goes in`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
            val found = context.resolveNameBadges()
            // The list's own check, which goes through the list, now reads the badges itself like the header check.
            val other = context.mutableClassDefBy(found.icons.definingClass).methods.single { method ->
                !method.sameAs(found.header) && method.returnType == "Z" &&
                    method.parameterTypes.map { it.toString() } == listOf(BADGE_ACCESSORIES)
            }
            val call = other.instructionList().indexOfFirst { it.methodRef()?.sameAs(found.icons) == true }
            assertEquals(build.name, Opcode.MOVE_RESULT_OBJECT, other.instructionList()[call + 1].opcode)
            other.removeInstruction(call + 1)
            other.removeInstruction(call)
            val iconsBefore = opcodes(patched(context, found.icons).instructionList())
            val headerBefore = opcodes(patched(context, found.header).instructionList())

            assertThrows(PatchException::class.java) { hideNameBadgesPatch.execute(context) }

            assertEquals(build.name, iconsBefore, opcodes(patched(context, found.icons).instructionList()))
            assertEquals(build.name, headerBefore, opcodes(patched(context, found.header).instructionList()))
            assertEquals(build.name, 0, hookCalls(context))
            assertFlags(context, 0)
        }
    }

    /** The hook asked with nothing, its answer in v0 and tested, true running [answer] steps, false going on to Tumblr's first. */
    private fun assertAsked(name: String, body: List<Instruction>, answer: Int) {
        assertEquals("$name asks the extension first", NAME_BADGES_HOOK, body[0].methodRef().toString())
        assertEquals(name, Opcode.INVOKE_STATIC, body[0].opcode)
        assertEquals(name, Opcode.MOVE_RESULT, body[1].opcode)
        assertEquals(name, 0, (body[1] as OneRegisterInstruction).registerA)
        assertEquals(name, Opcode.IF_EQZ, body[2].opcode)
        assertEquals("$name: the answer is what's tested", 0, (body[2] as OneRegisterInstruction).registerA)
        assertEquals("$name: false goes on to Tumblr's own first step", 3 + answer,
            (body[2] as BuilderOffsetInstruction).target.location.index)
    }

    private fun assertFlags(context: BytecodePatchContext, expected: Int) {
        for (flag in flags) assertEquals(flag, expected, (context.mutableClassDefBy(SETTINGS_STATUS).methods.single {
            it.name == flag }.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
    }

    private companion object {
        const val POST_HEADER = "Lcom/tumblr/ui/widget/PostCardHeader;"
        const val CONVERSATION = "Lcom/tumblr/messenger/fragments/ConversationFragment;"
    }
}
