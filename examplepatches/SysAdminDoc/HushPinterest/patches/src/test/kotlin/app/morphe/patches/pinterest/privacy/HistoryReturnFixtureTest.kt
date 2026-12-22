/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.privacy

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.misc.extension.localRegisterCount
import app.morphe.patches.pinterest.ui.PinPageKit
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.strings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** Pinterest's keeper of the open screens, a screen and what it was opened for. */
internal fun openScreens(build: File): List<ClassDef> =
    FixtureDex.classesWhere(build, { true }) { SCREEN_MANAGER_LOG in it.strings() } +
        FixtureDex.classes(build, setOf(SCREEN_DESCRIPTION, NAVIGATION)).values

/** #48: Back from a pin opened out of a list on the phone runs through the two places Pinterest closes a screen. */
@Category(FixtureTests::class)
class HistoryReturnFixtureTest {
    private val flags = listOf("historyReturn", "downloadReturn")

    private fun stub(context: TestPatchContext, name: String) =
        context.mutableClassDefBy(HISTORY_RETURN).methods.single { it.name == name }

    private fun assertHooked(what: String, context: TestPatchContext, method: Method, at: Int) {
        val before = method.instructions()
        val after = PinPageKit.patched(context, method)
        val hooks = after.indices.filter { PinPageKit.target(after[it]) == SCREEN_CLOSING_HOOK }
        assertEquals("$what: one hook, right before the screen comes off", listOf(at), hooks)
        val hook = after[at] as RegisterRangeInstruction
        assertEquals("$what: the keeper goes over", listOf(method.localRegisterCount(), 1), listOf(hook.startRegister, hook.registerCount))
        assertEquals("$what: the screen comes off next", PinPageKit.target(before[at]), PinPageKit.target(after[at + 1]))
        assertEquals("$what: the rest is unchanged", PinPageKit.kinds(before), PinPageKit.kinds(after.filterIndexed { index, _ -> index != at }))
        val addresses = before.runningFold(0) { address, instruction -> address + instruction.codeUnits }
        var onto = 0
        before.forEachIndexed { from, instruction ->
            if (instruction !is OffsetInstruction) return@forEachIndexed
            val to = addresses.indexOf(addresses[from] + instruction.codeOffset)
            val branch = after[if (from >= at) from + 1 else from] as BuilderOffsetInstruction
            assertEquals("$what: the branch at $from", if (to > at) to + 1 else to, branch.target.location.index)
            if (to == at) onto++
        }
        if (method.returnType == "Z") assertTrue("$what: the Back button branches onto its close", onto > 0)
    }

    @Test
    fun `each declared APK tells the extension right before Back or a close takes a screen off`() {
        for (build in Fixtures.declaredBuilds()) {
            val app = openScreens(build)
            val clean = PatchContexts.of(app)
            val closing = clean.asCurrent { screenClosing("test") }
            val context = PatchContexts.of(ExtensionDex.classes() + app)
            context.asCurrent { installHistoryReturn("first", flags[0]) }
            assertEquals(build.name, listOf(1, 0), flags.map { PinPageKit.flag(context, it) })
            // The second patch with a list finds the hooks in place and adds nothing.
            context.asCurrent { installHistoryReturn("second", flags[1]) }
            assertEquals(build.name, listOf(1, 1), flags.map { PinPageKit.flag(context, it) })
            for ((method, at) in listOf(closing.back, closing.close)) assertHooked("${build.name}: ${method.name}", context, method, at)

            val manager = closing.screens.definingClass
            assertEquals("${build.name}: the open screens", listOf(manager, closing.screens.toString()),
                stub(context, "screens").instructions().mapNotNull { PinPageKit.target(it) })
            // 14.47.0 screens carry two Bundles, and either can hold what the screen was opened for.
            assertEquals("${build.name}: what a screen was opened with", 2, closing.arguments.size)
            val read = stub(context, "pinOf").instructions().mapNotNull { PinPageKit.target(it) }
            assertEquals("${build.name}: every Bundle is read", closing.arguments.map { it.toString() }, read.filter { it.startsWith("$SCREEN_DESCRIPTION->") })
            assertEquals("${build.name}: for the id", 2, read.count { it == "$NAVIGATION->getId()Ljava/lang/String;" })
            assertEquals("${build.name}: under Pinterest's key", 2, read.count { it == NAVIGATION_KEY })
        }
    }

    @Test
    fun `a keeper built another way is left alone`() {
        val build = Fixtures.declaredBuilds().last()
        val app = openScreens(build)
        val closing = PatchContexts.of(app).asCurrent { screenClosing("test") }
        val manager = closing.screens.definingClass
        fun without(method: Method) = app.map { owner ->
            if (owner.type != manager) owner else ImmutableClassDef(
                owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.toString() == method.toString() },
            )
        }
        val cases = mapOf(
            "no keeper" to app.filterNot { it.type == manager },
            "no Back button" to without(closing.back.first),
            "no close by place" to without(closing.close.first),
            "no list of screens" to without(closing.screens),
            "no screen" to app.filterNot { it.type == SCREEN_DESCRIPTION },
            "nothing it was opened for" to app.filterNot { it.type == NAVIGATION },
        )
        for ((reason, classes) in cases) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            assertThrows(reason, PatchException::class.java) { context.asCurrent { installHistoryReturn("test", flags[0]) } }
            assertEquals(reason, listOf(0, 0), flags.map { PinPageKit.flag(context, it) })
            assertEquals("$reason: the stub stays as it was", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT),
                stub(context, "screens").instructions().map { it.opcode })
            for (method in listOf(closing.back.first, closing.close.first)) {
                if (classes.none { owner -> owner.methods.any { it.toString() == method.toString() } }) continue
                assertEquals("$reason: ${method.name} is unchanged", method.instructions().map { it.opcode },
                    PinPageKit.patched(context, method).map { it.opcode })
            }
        }
    }
}
