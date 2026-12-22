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
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

private const val PAGER_HOOK = "$PIN_PAGE_ARROWS->pager(Landroid/view/View;)V"

/** #48: arrows on a pin page, handed the view of each screen Pinterest's pin pager uses. */
@Category(FixtureTests::class)
class PinPageArrowsFixtureTest {
    private fun Method.names(text: String) = instructions().any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    }

    /** The experiment lookup and the pull-down's reader, which the rest of the patch needs. */
    private fun experiments(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.names(EXPERIMENT_ACTIVATED) || method.names(PULL_TO_DISMISS_EXPERIMENT)
    }

    private fun location(build: File): ClassDef =
        FixtureDex.classes(build, setOf(PIN_PAGER_LOCATION)).getValue(PIN_PAGER_LOCATION)

    /** The screens the pin pager's location names, from the stock dex, in the order it names them. */
    private fun screenTypes(location: ClassDef): List<String> = location.methods.filter { it.name == "<init>" }
        .flatMap { it.instructions() }
        .filter { it.opcode == Opcode.CONST_CLASS }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }
        .distinct()

    private fun created(screen: ClassDef): Method = screen.methods.single {
        it.name == "onViewCreated" && it.parameters() == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
    }

    @Test
    fun `each declared APK hands each pin pager screen's view to the arrows first`() {
        for (build in Fixtures.declaredBuilds()) {
            val location = location(build)
            val types = screenTypes(location)
            assertTrue("${build.name}: the pin pager names its screens", types.isNotEmpty())
            val screens = FixtureDex.classes(build, types.toSet())
            assertEquals("${build.name}: every named screen is in the app", types.toSet(), screens.keys)
            val context = PatchContexts.of((ExtensionDex.classes() + experiments(build) + location + screens.values).distinctBy { it.type })

            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            for (flag in listOf("swipeToClosePins", "pullToDismiss", "pinPageArrows")) {
                assertEquals("${build.name}: $flag", 1, PinPageKit.flag(context, flag))
            }

            for (screen in screens.values) {
                val clean = created(screen)
                val body = PinPageKit.patched(context, clean)
                assertEquals("${build.name}: ${screen.type} asks once", 1, body.count { PinPageKit.target(it) == PAGER_HOOK })
                val ask = body[0] as RegisterRangeInstruction
                assertEquals("${build.name}: ${screen.type} asks first", PAGER_HOOK, PinPageKit.target(ask))
                // this, the view and the bundle are the last three registers: the view is p1.
                val view = clean.implementation!!.registerCount - 2
                assertEquals("${build.name}: ${screen.type} hands over its view", listOf(view, 1), listOf(ask.startRegister, ask.registerCount))
                assertEquals("${build.name}: ${screen.type}'s own code follows", PinPageKit.kinds(clean.instructions()), PinPageKit.kinds(body.drop(1)))
            }
        }
    }

    @Test
    fun `a build without the pin pager or one of its screens still gets the pull-down and no arrows`() {
        val build = Fixtures.declaredBuilds().last()
        val location = location(build)
        val screens = FixtureDex.classes(build, screenTypes(location).toSet()).values.toList()
        val cases = linkedMapOf(
            "no pin pager" to emptyList<ClassDef>(),
            "no screens" to listOf(location),
            "one screen missing" to listOf(location) + screens.drop(1),
        )
        for ((reason, extra) in cases) {
            val context = PatchContexts.of((ExtensionDex.classes() + experiments(build) + extra).distinctBy { it.type })
            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            assertEquals("$reason: swipeToClosePins", 1, PinPageKit.flag(context, "swipeToClosePins"))
            assertEquals("$reason: pullToDismiss", 1, PinPageKit.flag(context, "pullToDismiss"))
            assertEquals("$reason: pinPageArrows", 0, PinPageKit.flag(context, "pinPageArrows"))
            for (screen in extra.filter { it.type != PIN_PAGER_LOCATION }) {
                val clean = created(screen)
                assertFalse("$reason: ${screen.type} kept as it was",
                    PinPageKit.patched(context, clean).any { PinPageKit.target(it) == PAGER_HOOK })
            }
        }
    }

    @Test
    fun `an extension without the arrows refuses the patch`() {
        val build = Fixtures.declaredBuilds().last()
        val location = location(build)
        val app = experiments(build) + location + FixtureDex.classes(build, screenTypes(location).toSet()).values
        val withoutPager = ExtensionDex.classes().map { owner ->
            if (owner.type != PIN_PAGE_ARROWS) owner else ImmutableClassDef(
                owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.name == "pager" },
            )
        }
        val cases = linkedMapOf(
            "no pinPageArrows stub" to Pair(PinPageKit.extensionWithout("pinPageArrows"), "pinPageArrows"),
            "no pager hook" to Pair(withoutPager, "pager"),
        )
        for ((reason, case) in cases) {
            val context = PatchContexts.of((case.first + app).distinctBy { it.type })
            experimentHookPatch.execute(context)
            val thrown = assertThrows(reason, PatchException::class.java) { swipeToClosePinsPatch.execute(context) }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(case.second))
            for (flag in listOf("swipeToClosePins", "pullToDismiss", "pinPageArrows")) {
                assertEquals("$reason: $flag", 0, PinPageKit.flagOrZero(context, flag))
            }
        }
    }
}
