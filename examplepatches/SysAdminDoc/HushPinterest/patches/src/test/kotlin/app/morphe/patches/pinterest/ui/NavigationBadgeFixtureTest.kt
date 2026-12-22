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
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** Hide Notifications dot (#48): GestaltIndicator's state update in each declared APK. */
@Category(FixtureTests::class)
class NavigationBadgeFixtureTest {
    @Test
    fun `each declared APK hands the indicator and its state's visibility over right before the update returns`() {
        for (build in Fixtures.declaredBuilds()) {
            val indicator = read(build)
            val update = update(indicator)
            val state = update.parameterTypes[0].toString()
            val getter = indicator.methods.single { !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == state }
            val clean = update.implementation!!.instructions.toList()
            val reads = clean.indices.filter { at ->
                at > 0 && clean[at].opcode == Opcode.INVOKE_VIRTUAL && clean[at - 1].opcode == Opcode.IGET_OBJECT &&
                    (clean[at] as ReferenceInstruction).reference.toString().contains("->getVisibility()I") &&
                    (clean[at - 1] as ReferenceInstruction).reference.toString().startsWith("$state->")
            }.map { (clean[it - 1] as ReferenceInstruction).reference.toString() to (clean[it] as ReferenceInstruction).reference.toString() }.distinct()
            assertEquals("${build.name}: one visibility a state asks for", 1, reads.size)
            val cleanReturn = clean.indices.single { clean[it].opcode == Opcode.RETURN_VOID }
            // Which of the clean branches land on the return, by their place among the branches.
            val addresses = clean.runningFold(0) { address, instruction -> address + instruction.codeUnits }
            val cleanBranches = clean.indices.filter { clean[it] is OffsetInstruction }
            val toReturn = cleanBranches.indices.filter { n ->
                val at = cleanBranches[n]
                addresses[at] + (clean[at] as OffsetInstruction).codeOffset == addresses[cleanReturn]
            }
            assertTrue("${build.name}: the update skips to its return when nothing else changed", toReturn.isNotEmpty())

            val context = PatchContexts.of(ExtensionDex.classes() + indicator)
            context.asCurrent { navigationBadge() }
            assertEquals("${build.name}: navBadge", 1, flag(context, "navBadge"))

            val body = patched(context, update)
            val hooks = body.indices.filter { (body[it] as? ReferenceInstruction)?.reference?.toString() == NAV_BADGE_HOOK }
            val at = hooks.singleOrNull() ?: error("${build.name}: ${hooks.size} dot hooks")
            val start = at - 5
            val self = update.implementation!!.registerCount - 3
            val ask = body[start] as FiveRegisterInstruction
            assertEquals(build.name, Opcode.INVOKE_VIRTUAL, body[start].opcode)
            assertEquals(build.name, "$GESTALT_INDICATOR->${getter.name}()$state", (ask as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the getter is asked about this", listOf(1, self), listOf(ask.registerCount, ask.registerC))
            assertEquals(build.name, Opcode.MOVE_RESULT_OBJECT, body[start + 1].opcode)
            val scratch = (body[start + 1] as OneRegisterInstruction).registerA
            assertTrue("${build.name}: the scratch is a local", scratch < self)
            assertEquals(build.name, Opcode.IGET_OBJECT, body[start + 2].opcode)
            assertEquals(build.name, listOf(scratch, scratch),
                (body[start + 2] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
            assertEquals(build.name, reads.single().first, (body[start + 2] as ReferenceInstruction).reference.toString())
            assertEquals(build.name, Opcode.INVOKE_VIRTUAL, body[start + 3].opcode)
            assertEquals(build.name, reads.single().second, (body[start + 3] as ReferenceInstruction).reference.toString())
            assertEquals(build.name, listOf(1, scratch), (body[start + 3] as FiveRegisterInstruction).let { listOf(it.registerCount, it.registerC) })
            assertEquals(build.name, Opcode.MOVE_RESULT, body[start + 4].opcode)
            assertEquals(build.name, scratch, (body[start + 4] as OneRegisterInstruction).registerA)
            val hook = body[at] as FiveRegisterInstruction
            assertEquals(build.name, Opcode.INVOKE_STATIC, body[at].opcode)
            assertEquals("${build.name}: the hook takes this and the visibility", listOf(2, self, scratch),
                listOf(hook.registerCount, hook.registerC, hook.registerD))
            assertEquals("${build.name}: right before the return", Opcode.RETURN_VOID, body[at + 1].opcode)
            assertEquals(build.name, 1, body.count { it.opcode == Opcode.RETURN_VOID })

            // Every jump that went to the return lands on the hand-over now, and nothing skips it.
            val branches = body.filterIsInstance<BuilderOffsetInstruction>()
            assertEquals("${build.name}: nothing jumps past the hand-over", emptyList<Instruction>(),
                branches.filter { it.target.location.instruction === body[at + 1] })
            assertEquals("${build.name}: no branch went missing", cleanBranches.size, branches.size)
            for (n in toReturn) {
                assertTrue("${build.name}: branch $n lands on the hand-over", branches[n].target.location.instruction === body[start])
            }
            assertTrue("${build.name}: nothing lands inside the hand-over", branches.none { branch ->
                (start + 1..at).any { branch.target.location.instruction === body[it] } })
            assertEquals("${build.name}: Pinterest's own code is unchanged", clean.map { kind(it.opcode) },
                (body.take(start) + body.drop(at + 1)).map { kind(it.opcode) })
            assertEquals(build.name, cleanReturn, start)
        }
    }

    @Test
    fun `a missing indicator, state getter or status stub refuses with the update untouched`() {
        val build = Fixtures.declaredBuilds().last()
        val indicator = read(build)
        val update = update(indicator)
        val state = update.parameterTypes[0].toString()
        val extension = ExtensionDex.classes()
        val noGetter = ImmutableClassDef(indicator.type, indicator.accessFlags, indicator.superclass, indicator.interfaces,
            indicator.sourceFile, indicator.annotations, indicator.fields,
            indicator.methods.filterNot { it.parameterTypes.isEmpty() && it.returnType == state })
        val noStub = extension.map { owner -> if (owner.type != SETTINGS_STATUS) owner else
            ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.name == "navBadge" }) }
        val cases = linkedMapOf(
            "missing indicator" to (extension to GESTALT_INDICATOR),
            "missing state getter" to (extension + noGetter to "state getter"),
            "missing navBadge stub" to (noStub + indicator to "navBadge"),
        )
        for ((reason, case) in cases) {
            val (input, message) = case
            val context = PatchContexts.of(input)
            val thrown = assertThrows(reason, PatchException::class.java) { context.asCurrent { navigationBadge() } }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(message))
            if (context.mutableClassDefBy(SETTINGS_STATUS).methods.any { it.name == "navBadge" }) {
                assertEquals("$reason left navBadge set", 0, flag(context, "navBadge"))
            }
            if (input.any { it.type == GESTALT_INDICATOR }) {
                assertEquals("$reason changed the update", update.implementation!!.instructions.map { it.opcode },
                    patched(context, update).map { it.opcode })
            }
        }
    }

    private fun update(indicator: ClassDef): Method = indicator.methods.single { method ->
        val types = method.parameterTypes.map(CharSequence::toString)
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && types.size == 2 && types[0] == types[1] &&
            method.implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference?.toString()?.endsWith("->setVisibility(I)V") == true } == true
    }

    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode

    private fun flag(context: TestPatchContext, name: String) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun patched(context: TestPatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single {
            it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
        }.implementation!!.instructions.toList()

    private fun read(build: java.io.File): ClassDef =
        FixtureDex.classes(build, setOf(GESTALT_INDICATOR))[GESTALT_INDICATOR] ?: error("${build.name}: no $GESTALT_INDICATOR")
}
