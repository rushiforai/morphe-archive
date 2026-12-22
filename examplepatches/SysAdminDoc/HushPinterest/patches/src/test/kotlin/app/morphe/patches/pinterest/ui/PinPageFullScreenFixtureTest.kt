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
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * #48: the full screen button reads the pin page in front by two names Pinterest keeps, the pin
 * pager screens' getActiveFragment and a pin page's getPin, so it's on only where both are there.
 */
@Category(FixtureTests::class)
class PinPageFullScreenFixtureTest {
    private fun Method.names(text: String) = instructions().any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    }

    /**
     * The experiment lookup and the pull-down's readers, which the rest of the patch needs. The pin
     * page is one of those readers, so it's left out here for each case to add as it wants it.
     */
    private fun experiments(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.names(EXPERIMENT_ACTIVATED) || method.names(PULL_TO_DISMISS_EXPERIMENT)
    }.filterNot { it.type == PIN_PAGE }

    /** [types] and every class above them the app carries. */
    private fun withParents(build: File, types: Set<String>): List<ClassDef> {
        val found = linkedMapOf<String, ClassDef>()
        var wanted = types
        while (wanted.isNotEmpty()) {
            val read = FixtureDex.classes(build, wanted)
            found += read
            wanted = read.values.mapNotNull { it.superclass }.filterNot { it in found }.toSet()
        }
        return found.values.toList()
    }

    /** The pin pager's location and every screen it names, with the classes above them. */
    private fun pinPages(build: File): List<ClassDef> {
        val location = FixtureDex.classes(build, setOf(PIN_PAGER_LOCATION)).getValue(PIN_PAGER_LOCATION)
        val screens = location.methods.filter { it.name == "<init>" }
            .flatMap { it.instructions() }
            .filter { it.opcode == Opcode.CONST_CLASS }
            .map { ((it as ReferenceInstruction).reference as TypeReference).type }
            .toSet()
        return listOf(location) + withParents(build, screens)
    }

    private fun List<ClassDef>.without(name: String) = map { owner ->
        if (owner.methods.none { it.name == name && it.parameterTypes.isEmpty() }) owner else ImmutableClassDef(
            owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
            owner.annotations, owner.fields, owner.methods.filterNot { it.name == name && it.parameterTypes.isEmpty() },
        )
    }

    @Test
    fun `each declared APK keeps the names the full screen button reads`() {
        for (build in Fixtures.declaredBuilds()) {
            val app = experiments(build) + pinPages(build) + withParents(build, setOf(PIN_PAGE))
            val context = PatchContexts.of((ExtensionDex.classes() + app).distinctBy { it.type })
            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            for (flag in listOf("swipeToClosePins", "pinPageArrows", "pinPageFullScreen")) {
                assertEquals("${build.name}: $flag", 1, PinPageKit.flag(context, flag))
            }
        }
    }

    @Test
    fun `without either name or the pin pages' hook there's no button and the rest stays`() {
        val build = Fixtures.declaredBuilds().last()
        val pages = pinPages(build)
        val page = withParents(build, setOf(PIN_PAGE))
        val cases = linkedMapOf(
            "no page in front" to Pair(pages.without("getActiveFragment") + page, 1),
            "no pin on its page" to Pair(pages + page.without("getPin"), 1),
            "no pin page" to Pair(pages, 1),
            "no pin pager" to Pair(page, 0),
        )
        for ((reason, case) in cases) {
            val context = PatchContexts.of((ExtensionDex.classes() + experiments(build) + case.first).distinctBy { it.type })
            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            assertEquals("$reason: swipeToClosePins", 1, PinPageKit.flag(context, "swipeToClosePins"))
            assertEquals("$reason: pinPageArrows", case.second, PinPageKit.flag(context, "pinPageArrows"))
            assertEquals("$reason: pinPageFullScreen", 0, PinPageKit.flag(context, "pinPageFullScreen"))
        }
    }

    @Test
    fun `an extension without the full screen button refuses the patch`() {
        val build = Fixtures.declaredBuilds().last()
        val app = experiments(build) + pinPages(build) + withParents(build, setOf(PIN_PAGE))
        val context = PatchContexts.of((PinPageKit.extensionWithout("pinPageFullScreen") + app).distinctBy { it.type })
        experimentHookPatch.execute(context)
        val thrown = assertThrows(PatchException::class.java) { swipeToClosePinsPatch.execute(context) }
        assertTrue(thrown.message, thrown.message.orEmpty().contains("pinPageFullScreen"))
        assertEquals(0, PinPageKit.flagOrZero(context, "swipeToClosePins"))
    }
}
