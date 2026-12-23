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
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.patches.tumblr.misc.extension.parameterRegisterNumber
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** Tumblr's one tag screen setup hands its box, suggestions and tags to the extension first thing, and nothing else moves. */
@Category(FixtureTests::class)
class QuickTagsFixtureTest {
    @Test fun `the tag screen's views go to the extension before Tumblr uses them`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + FixtureDex.classesWhere(build, { true }) { it.setsUpTagScreen() })
            val setup = context.resolveTagScreen()
            val before = setup.instructionList().map { it.opcode }
            val views = setup.parameterRegisterNumber(0)

            quickTagsPatch.execute(context)

            val built = setup.instructionList()
            assertEquals("${build.name}: one step is added", before, built.drop(1).map { it.opcode })
            val hook = built.first().methodRef()!!
            assertEquals(QUICK_TAGS_HOOK, "${hook.definingClass}->${hook.name}(${hook.parameterTypes.joinToString("")})${hook.returnType}")
            val range = built.first() as RegisterRangeInstruction
            assertEquals("${build.name}: the box comes first", views, range.startRegister)
            assertEquals("${build.name}: then the suggestions and the tags", 3, range.registerCount)
            for (status in listOf("quickTags", "quickTagRow")) {
                val answer = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == status }.instructionList().first()
                assertTrue("${build.name}: $status is on", answer.opcode == Opcode.CONST_4 && (answer as NarrowLiteralInstruction).narrowLiteral == 1)
            }
        }
    }

    @Test fun `a build without that screen is refused`() {
        val refusal = assertThrows(PatchException::class.java) { PatchContexts.of(ExtensionDex.classes()).resolveTagScreen() }
        assertTrue(refusal.message, "tag screen has 0 matches" in refusal.message!!)
    }
}
