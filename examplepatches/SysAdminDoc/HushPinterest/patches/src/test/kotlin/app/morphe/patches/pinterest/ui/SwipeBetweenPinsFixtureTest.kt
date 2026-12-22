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
import app.morphe.execute
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

private const val KEEP_HOOK = "$SWIPE_PINS->keep(I)Z"

/** #67: a pin opens with its neighbors, through Pinterest's own check for opening one alone. */
@Category(FixtureTests::class)
class SwipeBetweenPinsFixtureTest {
    /** The experiment lookup and the pull-down's reader, which the rest of the patch needs. */
    private fun experiments(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        EXPERIMENT_ACTIVATED in method.strings() || PULL_TO_DISMISS_EXPERIMENT in method.strings()
    }

    /** The class with Pinterest's check, the one that names the no-swipe groups itself. */
    private fun owner(build: File): ClassDef = FixtureDex.classesWhere(build, { true }) { isCheck(it) }.single()

    private fun isCheck(method: Method) = method.returnType == "Z" && !AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.parameters().size == 1 && "_no_swipe" in method.strings() &&
        "android_sba_pin_swipe_fragment" in method.strings()

    /** Where the branch at [at] lands, as an index, read from code offsets alone. */
    private fun landing(body: List<Instruction>, at: Int): Int {
        val starts = body.runningFold(0) { address, instruction -> address + instruction.codeUnits }
        return starts.indexOf(starts[at] + (body[at] as OffsetInstruction).codeOffset)
    }

    private fun register(instruction: Instruction) = (instruction as OneRegisterInstruction).registerA

    @Test
    fun `each declared APK asks the extension about both reasons to open a pin alone`() {
        for (build in Fixtures.declaredBuilds()) {
            val owner = owner(build)
            val clean = owner.methods.single(::isCheck)
            val context = PatchContexts.of((ExtensionDex.classes() + experiments(build) + owner).distinctBy { it.type })

            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            for (flag in listOf("swipeToClosePins", "swipeBetweenPins")) {
                assertEquals("${build.name}: $flag", 1, PinPageKit.flag(context, flag))
            }

            val body = PinPageKit.patched(context, clean)
            val first = body.indexOfFirst { PinPageKit.target(it) == KEEP_HOOK }
            assertEquals("${build.name}: it asks twice", listOf(first, first + 2),
                body.indices.filter { PinPageKit.target(body[it]) == KEEP_HOOK })

            // The new or returning account's branch comes next and leads to the answer that opens a pin alone.
            val gate = body[first + 4]
            assertEquals("${build.name}: the account's branch follows", Opcode.IF_NEZ, gate.opcode)
            val alone = body[landing(body, first + 4)]
            assertEquals("${build.name}: and answers", Opcode.RETURN, alone.opcode)
            // Every other answer the method gives is the test group's.
            val group = body.filter { it.opcode == Opcode.RETURN && it !== alone }.map(::register).distinct().single()
            assertTrue("${build.name}: two different answers", register(alone) != group)

            for ((at, reason) in listOf(first to register(gate), first + 2 to group)) {
                val ask = body[at] as RegisterRangeInstruction
                assertEquals("${build.name}: it hands over v$reason", listOf(reason, 1), listOf(ask.startRegister, ask.registerCount))
                assertEquals("${build.name}: and takes the answer", Opcode.MOVE_RESULT, body[at + 1].opcode)
                assertEquals("${build.name}: into v$reason", reason, register(body[at + 1]))
            }
            assertFalse("${build.name}: no branch lands past the first question",
                body.indices.any { body[it] is OffsetInstruction && landing(body, it) in first + 1..first + 4 })
            assertEquals("${build.name}: Pinterest's own code stays", PinPageKit.kinds(clean.instructions()),
                PinPageKit.kinds(body.take(first) + body.drop(first + 4)))
        }
    }

    @Test
    fun `without Pinterest's check nothing changes how pins open and the rest stays`() {
        val build = Fixtures.declaredBuilds().last()
        val owner = owner(build)
        val silent = ImmutableClassDef(
            owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
            owner.annotations, owner.fields, owner.methods.filterNot(::isCheck),
        )
        for ((reason, extra) in listOf("no such class" to emptyList<ClassDef>(), "a class without the check" to listOf<ClassDef>(silent))) {
            val context = PatchContexts.of((ExtensionDex.classes() + extra + experiments(build)
                .filterNot { it.type == owner.type }).distinctBy { it.type })
            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            assertEquals("$reason: swipeToClosePins", 1, PinPageKit.flag(context, "swipeToClosePins"))
            assertEquals("$reason: swipeBetweenPins", 0, PinPageKit.flag(context, "swipeBetweenPins"))
        }
    }

    @Test
    fun `an extension without swipe between pins refuses the patch`() {
        val build = Fixtures.declaredBuilds().last()
        val app = experiments(build) + owner(build)
        val withoutKeep = ExtensionDex.classes().map { owner ->
            if (owner.type != SWIPE_PINS) owner else ImmutableClassDef(
                owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.name == "keep" },
            )
        }
        val cases = linkedMapOf(
            "no swipeBetweenPins stub" to Pair(PinPageKit.extensionWithout("swipeBetweenPins"), "swipeBetweenPins"),
            "no keep hook" to Pair(withoutKeep, "keep"),
        )
        for ((reason, case) in cases) {
            val context = PatchContexts.of((case.first + app).distinctBy { it.type })
            experimentHookPatch.execute(context)
            val thrown = assertThrows(reason, PatchException::class.java) { swipeToClosePinsPatch.execute(context) }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(case.second))
            for (flag in listOf("swipeToClosePins", "swipeBetweenPins")) {
                assertEquals("$reason: $flag", 0, PinPageKit.flagOrZero(context, flag))
            }
        }
    }
}
