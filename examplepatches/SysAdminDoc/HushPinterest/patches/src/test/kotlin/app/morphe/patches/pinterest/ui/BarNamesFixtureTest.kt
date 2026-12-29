/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** Hide bottom bar names (#67): every place each declared APK asks whether the bottom bar wears names. */
@Category(FixtureTests::class)
class BarNamesFixtureTest {
    @Test
    fun `each declared APK hands both of Pinterest's bar names answers to the extension and changes nothing else`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val asks = classes.flatMap { owner -> owner.methods.flatMap { method -> asks(method).map { method to it } } }
            // The main screen's setup and the lazy value behind each tab's size and style.
            assertEquals("${build.name}: places Pinterest asks", 2, asks.size)
            assertEquals("${build.name}: two methods", 2, asks.map { it.first }.distinct().size)
            assertTrue("${build.name}: the feature is also stored or listed elsewhere", classes.sumOf { owner ->
                owner.methods.count { method -> touches(method) && asks(method).isEmpty() } } > 0)

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            context.asCurrent { barNames() }
            assertEquals("${build.name}: barNames", 1, flag(context, "barNames"))

            for ((method, at) in asks) {
                val clean = method.implementation!!.instructions.toList()
                val answer = (clean[at] as OneRegisterInstruction).registerA
                val body = patched(context, method)
                val hook = body[at + 1]
                assertEquals("${build.name}: ${method.name} hook form", Opcode.INVOKE_STATIC_RANGE, hook.opcode)
                assertEquals("${build.name}: ${method.name}", BAR_NAMES_HOOK, (hook as ReferenceInstruction).reference.toString())
                assertEquals("${build.name}: ${method.name} hands over Pinterest's answer", listOf(answer, 1),
                    (hook as RegisterRangeInstruction).let { listOf(it.startRegister, it.registerCount) })
                assertEquals("${build.name}: ${method.name}", Opcode.MOVE_RESULT, body[at + 2].opcode)
                assertEquals("${build.name}: ${method.name} takes the extension's answer back", answer,
                    (body[at + 2] as OneRegisterInstruction).registerA)
                assertEquals("${build.name}: ${method.name} Pinterest's own code is unchanged", clean.map { kind(it.opcode) },
                    (body.take(at + 1) + body.drop(at + 3)).map { kind(it.opcode) })
                // A branch past the read keeps Pinterest's value: nothing lands on the hand-over itself.
                assertTrue("${build.name}: ${method.name} nothing lands inside the hand-over",
                    body.filterIsInstance<BuilderOffsetInstruction>().none { branch ->
                        branch.target.location.instruction === body[at + 1] || branch.target.location.instruction === body[at + 2] })
            }
            val changed = classes.flatMap { owner -> owner.methods.toList() }.filter { method -> asks(method).isEmpty() }
                .filter { method -> method.implementation != null &&
                    method.implementation!!.instructions.map { it.opcode } != patched(context, method).map { it.opcode } }
            assertEquals("${build.name}: methods changed without asking", emptyList<String>(), changed.map { "${it.definingClass}->${it.name}" })
        }
    }

    @Test
    fun `no place that asks, or a missing status stub, refuses with Pinterest untouched`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val extension = ExtensionDex.classes()
        val noStub = extension.map { owner -> if (owner.type != SETTINGS_STATUS) owner else
            ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.name == "barNames" }) }
        val listsOnly = classes.filter { owner -> owner.methods.none { asks(it).isNotEmpty() } }
        val cases = linkedMapOf(
            "nothing asks" to (extension + listsOnly to BAR_NAMES_FEATURE),
            "missing barNames stub" to (noStub + classes to "barNames"),
        )
        for ((reason, case) in cases) {
            val (input, message) = case
            val context = PatchContexts.of(input)
            val thrown = assertThrows(reason, PatchException::class.java) { context.asCurrent { barNames() } }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(message))
            if (context.mutableClassDefBy(SETTINGS_STATUS).methods.any { it.name == "barNames" }) {
                assertEquals("$reason left barNames set", 0, flag(context, "barNames"))
            }
            for (owner in input.filter { it in classes }) {
                for (method in owner.methods.filter { it.implementation != null }) {
                    assertEquals("$reason changed ${owner.type}->${method.name}", method.implementation!!.instructions.map { it.opcode },
                        patched(context, method).map { it.opcode })
                }
            }
        }
    }

    /** Move-result indexes where [method] loads the feature, hands only it to a boolean check, and keeps the answer. */
    private fun asks(method: Method): List<Int> {
        val body = method.implementation?.instructions?.toList() ?: return emptyList()
        return (2 until body.size).filter { at ->
            val field = feature(body[at - 2])
            val check = (body[at - 1] as? ReferenceInstruction)?.reference as? MethodReference
            field != null && check != null && body[at].opcode == Opcode.MOVE_RESULT && check.returnType == "Z" &&
                check.parameterTypes.map(CharSequence::toString) == listOf(field.type)
        }
    }

    private fun touches(method: Method) = method.implementation?.instructions?.any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.name == BAR_NAMES_FEATURE } == true

    private fun feature(instruction: Instruction): FieldReference? {
        if (instruction.opcode != Opcode.SGET_OBJECT) return null
        val field = (instruction as ReferenceInstruction).reference as FieldReference
        return field.takeIf { it.name == BAR_NAMES_FEATURE && it.type == it.definingClass }
    }

    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode

    private fun flag(context: TestPatchContext, name: String) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun patched(context: TestPatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single {
            it.name == method.name && it.returnType == method.returnType &&
                it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
        }.implementation!!.instructions.toList()

    /** Every class with a method that names the feature: the ones that ask, store it, or list it. */
    private fun read(build: java.io.File): List<ClassDef> = FixtureDex.classesWhere(build, { true }, ::touches)
}
