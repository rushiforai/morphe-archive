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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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

private const val LIMIT_HOOK = "$LOAD_AHEAD->limit(Landroid/view/View;I)I"

/** #67: a pin page keeps more pins ready, through the library pager's offscreen page limit setter. */
@Category(FixtureTests::class)
class LoadAheadFixtureTest {
    private fun Method.names(text: String) = instructions().any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    }

    /** The experiment lookup and the pull-down's reader, which the rest of the patch needs. */
    private fun experiments(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.names(EXPERIMENT_ACTIVATED) || method.names(PULL_TO_DISMISS_EXPERIMENT)
    }

    /** The pin pager's location and every screen it names, which the arrows' hook needs. */
    private fun pinPages(build: File): List<ClassDef> {
        val location = FixtureDex.classes(build, setOf(PIN_PAGER_LOCATION)).getValue(PIN_PAGER_LOCATION)
        val screens = location.methods.filter { it.name == "<init>" }
            .flatMap { it.instructions() }
            .filter { it.opcode == Opcode.CONST_CLASS }
            .map { ((it as ReferenceInstruction).reference as TypeReference).type }
            .toSet()
        return listOf(location) + FixtureDex.classes(build, screens).values
    }

    private fun pager(build: File): ClassDef = FixtureDex.classes(build, setOf(VIEW_PAGER)).getValue(VIEW_PAGER)

    /** The setter, read from the stock dex: the one instance (I)V of the pager that logs the too-small limit. */
    private fun setter(pager: ClassDef): Method = pager.methods.single {
        it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameters() == listOf("I") &&
            it.implementation != null && it.names(OFFSCREEN_LIMIT_LOG)
    }

    @Test
    fun `each declared APK asks the extension first for the pin pager's limit and sets its answer`() {
        for (build in Fixtures.declaredBuilds()) {
            val pager = pager(build)
            val clean = setter(pager)
            val context = PatchContexts.of((ExtensionDex.classes() + experiments(build) + pinPages(build) + pager).distinctBy { it.type })

            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            for (flag in listOf("swipeToClosePins", "pinPageArrows", "loadAhead")) {
                assertEquals("${build.name}: $flag", 1, PinPageKit.flag(context, flag))
            }

            val body = PinPageKit.patched(context, clean)
            assertEquals("${build.name}: the setter asks once", 1, body.count { PinPageKit.target(it) == LIMIT_HOOK })
            val ask = body[0] as RegisterRangeInstruction
            assertEquals("${build.name}: the setter asks first", LIMIT_HOOK, PinPageKit.target(ask))
            // this and the limit are the last two registers.
            val self = clean.implementation!!.registerCount - 2
            assertEquals("${build.name}: it hands over the pager and the limit", listOf(self, 2), listOf(ask.startRegister, ask.registerCount))
            assertEquals("${build.name}: the answer becomes the limit", Opcode.MOVE_RESULT, body[1].opcode)
            assertEquals("${build.name}: into the limit's own register", self + 1, (body[1] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: the setter's own code follows", PinPageKit.kinds(clean.instructions()), PinPageKit.kinds(body.drop(2)))
        }
    }

    @Test
    fun `without the pager's setter or the pin pages' hook nothing loads ahead and the rest stays`() {
        val build = Fixtures.declaredBuilds().last()
        val pager = pager(build)
        val clean = setter(pager)
        val silent = ImmutableClassDef(
            pager.type, pager.accessFlags, pager.superclass, pager.interfaces, pager.sourceFile,
            pager.annotations, pager.fields, pager.methods.filterNot { it == clean },
        )
        val cases = linkedMapOf(
            "no pager" to Pair(pinPages(build), 1),
            "a pager with no limit setter" to Pair(pinPages(build) + silent, 1),
            "no pin pager" to Pair(listOf(pager), 0),
        )
        for ((reason, case) in cases) {
            val context = PatchContexts.of((ExtensionDex.classes() + experiments(build) + case.first).distinctBy { it.type })
            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            assertEquals("$reason: swipeToClosePins", 1, PinPageKit.flag(context, "swipeToClosePins"))
            assertEquals("$reason: pinPageArrows", case.second, PinPageKit.flag(context, "pinPageArrows"))
            assertEquals("$reason: loadAhead", 0, PinPageKit.flag(context, "loadAhead"))
            if (case.first.any { it.type == VIEW_PAGER && it !== silent }) {
                assertFalse("$reason: the setter kept as it was",
                    PinPageKit.patched(context, clean).any { PinPageKit.target(it) == LIMIT_HOOK })
            }
        }
    }

    @Test
    fun `an extension without load ahead refuses the patch`() {
        val build = Fixtures.declaredBuilds().last()
        val app = experiments(build) + pinPages(build) + pager(build)
        val withoutLimit = ExtensionDex.classes().map { owner ->
            if (owner.type != LOAD_AHEAD) owner else ImmutableClassDef(
                owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.name == "limit" },
            )
        }
        val cases = linkedMapOf(
            "no loadAhead stub" to Pair(PinPageKit.extensionWithout("loadAhead"), "loadAhead"),
            "no limit hook" to Pair(withoutLimit, "limit"),
        )
        for ((reason, case) in cases) {
            val context = PatchContexts.of((case.first + app).distinctBy { it.type })
            experimentHookPatch.execute(context)
            val thrown = assertThrows(reason, PatchException::class.java) { swipeToClosePinsPatch.execute(context) }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(case.second))
            for (flag in listOf("swipeToClosePins", "pinPageArrows", "loadAhead")) {
                assertEquals("$reason: $flag", 0, PinPageKit.flagOrZero(context, flag))
            }
        }
    }
}
