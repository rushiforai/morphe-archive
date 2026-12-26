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
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * #24: a related tag's fixed height and the box's tint on both blog search screens each go through
 * the extension on their way to where Tumblr stores them, each count under a post is handed to the
 * extension before it's drawn and Material's `Text` asks the extension for its auto size, and nothing
 * else moves.
 */
@Category(FixtureTests::class)
class FixHardToReadTextFixtureTest {
    private val flags = listOf("fixHardToReadText", "readableText", "readableCounts", "readableTabs")

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + slice(build))

    /** The method's own steps, leaving out the ones at [added]. A goto an insert widened is still a goto. */
    private fun opcodes(method: Method, added: Set<Int> = emptySet()): List<Opcode> =
        method.instructionList().filterIndexed { at, _ -> at !in added }.map { it.opcode }.filter { it != Opcode.NOP }
            .map { if (it == Opcode.GOTO_16 || it == Opcode.GOTO_32) Opcode.GOTO else it }

    private fun Instruction.hands(hook: String, registers: List<Int>): Boolean {
        if (opcode != Opcode.INVOKE_STATIC) return false
        val called = methodRef() ?: return false
        if ("${called.definingClass}->${called.name}(${called.parameterTypes.joinToString("")})${called.returnType}" != hook) return false
        val call = this as FiveRegisterInstruction
        return listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG).take(call.registerCount) == registers
    }

    private fun Instruction.takesTheAnswer(register: Int): Boolean =
        opcode == Opcode.MOVE_RESULT && (this as OneRegisterInstruction).registerA == register

    @Test fun `a tag's height and both search boxes' tints go through the extension, and nothing else moves`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val tag = context.resolveRelatedTagHeight()
            val boxes = context.resolveBlogSearchBoxes()
            assertEquals(TAG_CAROUSEL, tag.method.definingClass)
            assertEquals("${build.name}: the typing screen and the results screen",
                listOf(BLOG_SEARCH_TYPING, BLOG_SEARCH), boxes.map { it.method.definingClass })
            val tagSteps = opcodes(tag.method)
            val boxSteps = boxes.map { opcodes(it.method) }

            fixHardToReadTextPatch.execute(context)

            val built = tag.method.instructionList()
            assertTrue("${build.name}: the hook takes the tag and its fixed height",
                built[tag.at].hands(RELATED_TAG_HEIGHT_HOOK, listOf(tag.tag, tag.height)))
            assertTrue(built[tag.at + 1].takesTheAnswer(tag.height))
            val store = built[tag.at + 2]
            assertEquals("${build.name}: the answer goes into the params' height", Opcode.IPUT, store.opcode)
            assertEquals("height", store.fieldRef()?.name)
            assertEquals(tag.height, (store as TwoRegisterInstruction).registerA)
            val handed = built.drop(tag.at + 3).first { it.methodRef()?.name == "setLayoutParams" } as FiveRegisterInstruction
            assertEquals("${build.name}: the tag is the view that gets those params", tag.tag, handed.registerC)
            assertEquals(store.registerB, handed.registerD)
            assertEquals("${build.name}: the tag row keeps every step of its own",
                tagSteps, opcodes(tag.method, setOf(tag.at, tag.at + 1)))

            for ((box, steps) in boxes.zip(boxSteps)) {
                val screen = "${build.name} ${box.method.definingClass}"
                val tinted = box.method.instructionList()
                assertTrue("$screen: the hook takes the box, the text color and Tumblr's tint",
                    tinted[box.at].hands(BLOG_SEARCH_BOX_HOOK, listOf(box.box, box.text, box.tint)))
                assertTrue(tinted[box.at + 1].takesTheAnswer(box.tint))
                val set = tinted[box.at + 2]
                assertEquals("$screen: the answer is the tint the box gets", "setTint", set.methodRef()?.name)
                assertEquals(box.box, (set as FiveRegisterInstruction).registerC)
                assertEquals(box.tint, set.registerD)
                assertEquals("$screen: the search screen keeps every step of its own",
                    steps, opcodes(box.method, setOf(box.at, box.at + 1)))
            }
            assertFlags(context, 1)
        }
    }

    @Test fun `a search box tinted at another strength refuses before any edit`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val tag = context.resolveRelatedTagHeight()
            val boxes = context.resolveBlogSearchBoxes()
            // The last one looked at, so everything before it has already passed its checks.
            val box = boxes.last()
            val strength = box.method.instructionList()[box.at - 3]
            assertEquals(SEARCH_BOX_TINT, (strength as NarrowLiteralInstruction).narrowLiteral)
            // Half strength where Tumblr's 20% was: the box is no longer the one the fix was made for.
            box.method.replaceInstruction(box.at - 3, "const v${(strength as OneRegisterInstruction).registerA}, 0x3f000000")
            val tagSteps = opcodes(tag.method)
            val boxSteps = boxes.map { opcodes(it.method) }
            assertThrows(PatchException::class.java) { fixHardToReadTextPatch.execute(context) }
            assertEquals("${build.name}: the tag row was edited before the refusal", tagSteps, opcodes(tag.method))
            assertEquals("${build.name}: a search screen was edited before the refusal",
                boxSteps, boxes.map { opcodes(it.method) })
            assertFlags(context, 0)
        }
    }

    @Test fun `the row of tabs goes to the extension as its host gets it, and nothing else moves`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val setter = context.resolveTabRowSetter()
            assertEquals(TAB_HOST, setter.definingClass)
            val steps = opcodes(setter)
            fixHardToReadTextPatch.execute(context)
            val built = setter.instructionList()
            val called = built[0].methodRef()!!
            assertEquals(Opcode.INVOKE_STATIC_RANGE, built[0].opcode)
            assertEquals(TAB_ROW_HOOK, "${called.definingClass}->${called.name}(${called.parameterTypes.joinToString("")})${called.returnType}")
            assertEquals("${build.name}: the hook takes the row, the setter's one parameter",
                setter.implementation!!.registerCount - 1, (built[0] as RegisterRangeInstruction).startRegister)
            assertEquals("${build.name}: the setter keeps every step of its own", steps, opcodes(setter, setOf(0)))
            assertFlags(context, 1)
        }
    }

    @Test fun `a host that keeps its row of tabs another way loses only that part`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val setter = context.resolveTabRowSetter()
            val store = setter.instructionList().indexOfFirst { it.opcode == Opcode.IPUT_OBJECT }
            setter.replaceInstruction(store, "nop")
            fixHardToReadTextPatch.execute(context)
            assertTrue("${build.name}: the setter was edited", setter.instructionList().none { it.opcode == Opcode.INVOKE_STATIC_RANGE })
            assertFlags(context, mapOf("fixHardToReadText" to 1, "readableText" to 1, "readableCounts" to 1, "readableTabs" to 0))
        }
    }

    @Test fun `a count under a post goes to the extension and Text asks it for an auto size, and nothing else moves`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolveReadableCounts()
            val count = plan.count
            val text = plan.text
            val drawn = count.method.instructionList()[count.at].methodRef()
            val sized = text.method.instructionList()[text.at].methodRef()
            val countSteps = opcodes(count.method)
            val textSteps = opcodes(text.method)

            fixHardToReadTextPatch.execute(context)

            val counted = count.method.instructionList()
            assertTrue("${build.name}: the count's text goes to the extension",
                counted[count.at].hands(ENGAGEMENT_COUNT_HOOK, listOf(count.count)))
            assertEquals("${build.name}: then Material's Text draws it", drawn, counted[count.at + 1].methodRef())
            assertEquals("${build.name}: the count's text is what that Text draws first",
                count.count, (counted[count.at + 1] as RegisterRangeInstruction).startRegister)
            assertEquals("${build.name}: the count keeps every step of its own", countSteps, opcodes(count.method, setOf(count.at)))

            val asked = text.method.instructionList()
            val companion = asked[text.at]
            assertEquals(Opcode.SGET_OBJECT, companion.opcode)
            assertEquals("${build.name}: the auto size maker is the interface's companion",
                "${text.companion}->${text.companionField}", companion.fieldRef()?.let { "${it.definingClass}->${it.name}" })
            assertEquals(text.sizes, (companion as OneRegisterInstruction).registerA)
            val fontSize = asked[text.at + 1] as RegisterRangeInstruction
            assertEquals(Opcode.INVOKE_VIRTUAL_RANGE, fontSize.opcode)
            assertEquals("${build.name}: the font size comes from the style Text hands on",
                listOf(text.fontSize, "v${text.style}"),
                listOf(asked[text.at + 1].methodRef()!!.let { "${it.definingClass}->${it.name}()${it.returnType}" }, "v${fontSize.startRegister}"))
            assertEquals(1, fontSize.registerCount)
            assertEquals(Opcode.MOVE_RESULT_WIDE, asked[text.at + 2].opcode)
            assertEquals(text.size, (asked[text.at + 2] as OneRegisterInstruction).registerA)
            val words = asked[text.at + 3] as TwoRegisterInstruction
            assertEquals(Opcode.MOVE_OBJECT_FROM16, words.opcode)
            assertEquals("${build.name}: the text asked about is the one drawn", listOf(text.words, text.text), listOf(words.registerA, words.registerB))
            assertTrue("${build.name}: the hook takes the text, the maker and the font size",
                asked[text.at + 4].hands(COUNT_AUTO_SIZE_HOOK, listOf(text.words, text.sizes, text.size, text.size + 1)))
            assertEquals(Opcode.MOVE_RESULT_OBJECT, asked[text.at + 5].opcode)
            assertEquals(text.sizes, (asked[text.at + 5] as OneRegisterInstruction).registerA)
            val skip = asked[text.at + 6]
            assertEquals(Opcode.IF_EQZ, skip.opcode)
            assertEquals(text.sizes, (skip as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: no answer goes straight to Tumblr's call",
                text.at + 10, (skip as BuilderOffsetInstruction).target.location.index)
            assertEquals(Opcode.CHECK_CAST, asked[text.at + 7].opcode)
            assertEquals(text.autoSizeType, ((asked[text.at + 7] as ReferenceInstruction).reference as TypeReference).type)
            val handed = asked[text.at + 8] as TwoRegisterInstruction
            assertEquals(Opcode.MOVE_OBJECT_FROM16, handed.opcode)
            assertEquals("${build.name}: the answer is the auto size", listOf(text.autoSize, text.sizes), listOf(handed.registerA, handed.registerB))
            val wrap = asked[text.at + 9]
            assertEquals(Opcode.CONST_16, wrap.opcode)
            assertEquals("${build.name}: a count goes on one line", listOf(text.softWrap, 0),
                listOf((wrap as OneRegisterInstruction).registerA, (wrap as NarrowLiteralInstruction).narrowLiteral))
            val call = asked[text.at + 10]
            assertEquals("${build.name}: Tumblr's call follows", sized, call.methodRef())
            val range = (call as RegisterRangeInstruction).let { it.startRegister until it.startRegister + it.registerCount }
            assertEquals("${build.name}: the text starts the call", text.text, range.first)
            assertTrue("${build.name}: the call takes the style, soft wrap and auto size it was handed",
                listOf(text.style, text.softWrap, text.autoSize).all { it in range })
            assertEquals("${build.name}: Text keeps every step of its own",
                textSteps, opcodes(text.method, (text.at until text.at + 10).toSet()))
            assertFlags(context, 1)
        }
    }

    @Test fun `a Text that leaves soft wrap to BasicText keeps counts wrapping and still fixes the rest`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolveReadableCounts()
            val text = plan.text
            val stock = text.method.instructionList()[text.mask]
            // Soft wrap's own bit in the defaults mask: BasicText would wrap whatever it's handed, so the counts stay as Tumblr has them.
            text.method.replaceInstruction(text.mask, "const v${(stock as OneRegisterInstruction).registerA}, " +
                "${(stock as NarrowLiteralInstruction).narrowLiteral or (1 shl (text.softWrap - text.text))}")
            val countSteps = opcodes(plan.count.method)
            val textSteps = opcodes(text.method)

            fixHardToReadTextPatch.execute(context)

            assertEquals("${build.name}: the count was edited", countSteps, opcodes(plan.count.method))
            assertEquals("${build.name}: Text was edited", textSteps, opcodes(text.method))
            assertFlags(context, mapOf("fixHardToReadText" to 1, "readableText" to 1, "readableCounts" to 0, "readableTabs" to 1))
        }
    }

    private fun assertFlags(context: BytecodePatchContext, expected: Int) = assertFlags(context, flags.associateWith { expected })

    private fun assertFlags(context: BytecodePatchContext, expected: Map<String, Int>) {
        for ((flag, value) in expected) assertEquals(flag, value, (context.mutableClassDefBy(SETTINGS_STATUS).methods.single {
            it.name == flag }.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
    }

    private companion object {
        private val slices = HashMap<String, List<ClassDef>>()

        private val notes = listOf(
            "$FOOTER_CONTROLS$ENGAGEMENT_COUNT (", MATERIAL_TEXT_NOTE, BASIC_TEXT_NOTE, STEP_BASED_NOTE, AUTO_SIZE_FONT_NOTE,
        )

        /**
         * The classes the patch reads: the tag row and both search screens by name, the functions
         * carrying the count's, `Text`'s, `BasicText`'s and the auto size's notes, and the auto size
         * interface and its companion, which carry no text. The step-based auto size names the
         * interface, and the interface's initializer names the companion. Read once per build.
         */
        fun slice(build: File): List<ClassDef> = slices.getOrPut(build.path) {
            val noted = FixtureDex.classesWhere(build, { true }) { method ->
                method.strings().any { text -> notes.any { text.startsWith(it) } }
            }
            val interfaces = FixtureDex.classes(build, noted
                .filter { owner -> owner.methods.any { method -> method.strings().any { it.startsWith(STEP_BASED_NOTE) } } }
                .flatMap { it.interfaces }.toSet())
            val companions = FixtureDex.classes(build, interfaces.values
                .flatMap { it.methods }.filter { it.name == "<clinit>" }
                .flatMap { it.instructionList() }.mapNotNull { it.fieldRef()?.type }.toSet())
            val views = FixtureDex.classes(build, setOf(TAG_CAROUSEL, BLOG_SEARCH, BLOG_SEARCH_TYPING, TAB_HOST))
            (noted + interfaces.values + companions.values + views.values).distinctBy { it.type }
        }
    }
}
