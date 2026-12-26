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
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.patches.tumblr.misc.extension.parameterRegisterNumber
import app.morphe.util.namedRegisters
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

/** Select post text: a post's paragraph couldn't be selected, since Tumblr's gesture code takes every touch. */
@Category(FixtureTests::class)
class SelectPostTextFixtureTest {
    private val flags = listOf("selectPostText", "postTextSelection")

    /** Every class with a long press or a method taking a gesture detector and an event: the post text's listener and its look-alikes. */
    private fun classes(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        val types = method.parameterTypes.map { it.toString() }
        method.name == "onLongPress" || ("Landroid/view/GestureDetector;" in types && "Landroid/view/MotionEvent;" in types)
    }

    private fun opcodes(steps: List<Instruction>): List<Opcode> = steps.map { it.opcode }.filter { it != Opcode.NOP }

    private fun patched(context: BytecodePatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single { it.sameAs(method) }

    private fun hookCalls(context: BytecodePatchContext, hook: String): Int {
        var calls = 0
        context.classDefForEach { owner ->
            if (owner.type.startsWith("Lapp/hushtumblr/")) return@classDefForEach
            owner.methods.forEach { method -> calls += method.instructionList().count { it.methodRef()?.toString() == hook } }
        }
        return calls
    }

    @Test fun `each declared build asks the extension first about a post text's touches and its long press`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
            val found = context.resolvePostTextGestures()
            val listener = context.classDefBy(found.longPress.definingClass)
            assertEquals(build.name, GESTURE_LISTENER, listener.superclass)
            assertEquals("${build.name}: the touch handling takes that listener", listener.type, found.touch.parameterTypes.first().toString())
            val touchBefore = opcodes(patched(context, found.touch).instructionList())
            val pressBefore = opcodes(patched(context, found.longPress).instructionList())
            // Tumblr's touch handling hands every event to the detector, which the hook gets too.
            assertTrue(build.name, patched(context, found.touch).instructionList().any {
                it.methodRef()?.let { call -> call.definingClass == "Landroid/view/GestureDetector;" && call.name == "onTouchEvent" } == true })

            selectPostTextPatch.execute(context)

            val touch = patched(context, found.touch)
            val touched = touch.instructionList()
            val name = "${build.name}: ${found.touch.definingClass}->${found.touch.name}"
            assertEquals("$name asks the extension first", TEXT_TOUCH_HOOK, touched[0].methodRef().toString())
            assertEquals("$name: with the detector, the view and the event",
                (1..3).map { touch.parameterRegisterNumber(it) }, touched[0].namedRegisters())
            assertAnswered(name, touched, Opcode.RETURN)
            assertEquals("$name: and returns that answer", 0, (touched[3] as OneRegisterInstruction).registerA)
            assertEquals("$name keeps every step of its own", touchBefore, opcodes(touched.drop(4)))

            val press = patched(context, found.longPress)
            val pressed = press.instructionList()
            val pressName = "${build.name}: ${found.longPress.definingClass}->onLongPress"
            assertEquals("$pressName asks the extension first", TEXT_LONG_PRESS_HOOK, pressed[0].methodRef().toString())
            assertEquals("$pressName: with the touch down", listOf(press.parameterRegisterNumber(0)), pressed[0].namedRegisters())
            assertAnswered(pressName, pressed, Opcode.RETURN_VOID)
            assertEquals("$pressName keeps every step of its own", pressBefore, opcodes(pressed.drop(4)))

            assertEquals(build.name, 1, hookCalls(context, TEXT_TOUCH_HOOK))
            assertEquals(build.name, 1, hookCalls(context, TEXT_LONG_PRESS_HOOK))
            assertFlags(context, 1)
        }
    }

    @Test fun `touch handling that jumps back to its start refuses before either hook goes in`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
            val found = context.resolvePostTextGestures()
            val touch = patched(context, found.touch)
            val last = touch.instructionList().size - 1
            touch.addInstructions(last, "goto :hush_back", ExternalLabel("hush_back", touch.getInstruction(0)))
            val touchBefore = opcodes(touch.instructionList())
            val pressBefore = opcodes(patched(context, found.longPress).instructionList())

            assertThrows(PatchException::class.java) { selectPostTextPatch.execute(context) }

            assertEquals(build.name, touchBefore, opcodes(patched(context, found.touch).instructionList()))
            assertEquals(build.name, pressBefore, opcodes(patched(context, found.longPress).instructionList()))
            assertEquals(build.name, 0, hookCalls(context, TEXT_TOUCH_HOOK) + hookCalls(context, TEXT_LONG_PRESS_HOOK))
            assertFlags(context, 0)
        }
    }

    /** The hook's answer goes into v0, true returns with [exit] and false goes on to Tumblr's own first step. */
    private fun assertAnswered(name: String, body: List<Instruction>, exit: Opcode) {
        assertEquals(name, Opcode.INVOKE_STATIC, body[0].opcode)
        assertEquals(name, Opcode.MOVE_RESULT, body[1].opcode)
        assertEquals(name, 0, (body[1] as OneRegisterInstruction).registerA)
        assertEquals(name, Opcode.IF_EQZ, body[2].opcode)
        assertEquals("$name: the answer is what's tested", 0, (body[2] as OneRegisterInstruction).registerA)
        assertEquals(name, exit, body[3].opcode)
        assertEquals("$name: false goes on to Tumblr's own first step", 4, (body[2] as BuilderOffsetInstruction).target.location.index)
    }

    private fun assertFlags(context: BytecodePatchContext, expected: Int) {
        for (flag in flags) assertEquals(flag, expected, (context.mutableClassDefBy(SETTINGS_STATUS).methods.single {
            it.name == flag }.instructionList().first() as NarrowLiteralInstruction).narrowLiteral)
    }
}
