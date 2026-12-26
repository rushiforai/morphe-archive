/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/** Show tags on filtered posts: the cover's binder reads the post's tags and hands the extension its card first thing. */
@Category(FixtureTests::class)
class FilteredPostTagsFixtureTest {
    private val flags = listOf("showFilteredPostTags", "filteredCoverTags")

    /** The classes taking the cover's holder, the subclasses of those, and every type they cast to (the post among them). */
    private fun classes(build: File): List<ClassDef> {
        val binders = FixtureDex.classesWhere(build, { true }) { method ->
            method.parameterTypes.any { it.toString() == FILTERING_CARD_HOLDER }
        }
        val bases = binders.map { it.type }.toSet()
        val casts = binders.flatMap { owner ->
            owner.methods.flatMap { method ->
                method.instructionList().filter { it.opcode == Opcode.CHECK_CAST }
                    .map { ((it as ReferenceInstruction).reference as TypeReference).type }
            }
        }.toSet()
        val more = mutableListOf<ClassDef>()
        FixtureDex.forEach(build) { dex ->
            for (owner in dex.classes) if (owner.superclass in bases || owner.type in casts) more += ImmutableClassDef.of(owner)
        }
        return (binders + more).distinctBy { it.type }
    }

    private fun opcodes(steps: List<Instruction>): List<Opcode> = steps.map { it.opcode }.filter { it != Opcode.NOP }

    private fun patched(context: BytecodePatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single { it.sameAs(method) }

    private fun hookCalls(context: BytecodePatchContext): Int {
        var calls = 0
        context.classDefForEach { owner ->
            if (owner.type.startsWith("Lapp/hushtumblr/")) return@classDefForEach
            owner.methods.forEach { method ->
                calls += method.instructionList().count { it.methodRef()?.toString() in setOf(COVER_TAGS_LINE, COVER_TAGS_SHOW) }
            }
        }
        return calls
    }

    @Test fun `each declared build reads the post's tags and hands the card over before the cover is filled`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
            val found = context.resolveFilteredCover()
            val name = "${build.name}: ${found.bind.definingClass}->${found.bind.name}"
            assertEquals(name, found.postType, found.matched.definingClass)
            assertTrue("$name: the tags line is built from Tumblr's \" #\" line",
                context.classDefBy(found.postType).methods.single { it.sameAs(found.tags) }.strings().contains(" #"))
            val before = opcodes(patched(context, found.bind).instructionList())

            filteredPostTagsPatch.execute(context)

            val body = patched(context, found.bind).instructionList()
            val registers = patched(context, found.bind).implementation!!.registerCount
            val item = registers - found.bind.parameterTypes.size
            val holder = item + 1
            assertCall(name, body[0], found.post.toString(), item)
            assertMoved(name, body[1], 1)
            assertEquals(name, Opcode.CHECK_CAST, body[2].opcode)
            assertEquals(name, found.postType, ((body[2] as ReferenceInstruction).reference as TypeReference).type)
            assertCall(name, body[3], found.matched.toString(), 1)
            assertMoved(name, body[4], 0)
            assertCall(name, body[5], found.tags.toString(), 1)
            assertMoved(name, body[6], 1)
            assertCall(name, body[7], COVER_TAGS_LINE, 0, 1)
            assertMoved(name, body[8], 0)
            assertCall(name, body[9], found.card.toString(), holder)
            assertMoved(name, body[10], 1)
            assertCall(name, body[11], COVER_TAGS_SHOW, 1, 0)
            assertEquals("$name keeps every step of its own", before, opcodes(body.drop(12)))
            assertEquals(build.name, 2, hookCalls(context))
            assertFlags(context, 1)
        }
    }

    @Test fun `a second cover listing tags refuses before anything goes in`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
            val found = context.resolveFilteredCover()
            // The cover for filtered words now says it lists tags too, so the matched tags getter is no longer one.
            val question = context.classDefBy(found.bind.definingClass).methods.single {
                AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.isEmpty()
            }
            val words = mutableListOf<String>()
            context.classDefForEach { owner ->
                if (owner.superclass != found.bind.definingClass) return@classDefForEach
                val answer = owner.methods.singleOrNull { it.name == question.name && it.parameterTypes.isEmpty() }?.instructionList()
                if ((answer?.firstOrNull() as? NarrowLiteralInstruction)?.narrowLiteral == 0) words += owner.type
            }
            assertEquals(build.name, 1, words.size)
            val says = context.mutableClassDefBy(words.single()).methods.single { it.name == question.name && it.parameterTypes.isEmpty() }
            says.replaceInstruction(0, "const/4 v${(says.instructionList().first() as OneRegisterInstruction).registerA}, 0x1")
            val before = opcodes(patched(context, found.bind).instructionList())

            assertThrows(PatchException::class.java) { filteredPostTagsPatch.execute(context) }

            assertEquals(build.name, before, opcodes(patched(context, found.bind).instructionList()))
            assertEquals(build.name, 0, hookCalls(context))
            assertFlags(context, 0)
        }
    }

    private fun assertCall(name: String, step: Instruction, reference: String, vararg registers: Int) {
        assertEquals(name, reference, step.methodRef().toString())
        val call = step as FiveRegisterInstruction
        val passed = listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG).take(call.registerCount)
        assertEquals("$name: $reference takes what the hook means it to", registers.toList(), passed)
    }

    private fun assertMoved(name: String, step: Instruction, register: Int) {
        assertEquals(name, Opcode.MOVE_RESULT_OBJECT, step.opcode)
        assertEquals(name, register, (step as OneRegisterInstruction).registerA)
    }

    private fun assertFlags(context: BytecodePatchContext, expected: Int) {
        for (flag in flags) assertEquals(flag, expected, (context.mutableClassDefBy(SETTINGS_STATUS).methods.single {
            it.name == flag }.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
    }
}
