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
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

private val KEYS = listOf("onKeyDown" to "down", "onKeyUp" to "up")

/** #48: the volume buttons, asked first in the onKeyDown and onKeyUp Pinterest's main activity runs. */
@Category(FixtureTests::class)
class VolumeKeysFixtureTest {
    private fun Method.names(text: String) = instructions().any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    }

    private fun experiments(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.names(EXPERIMENT_ACTIVATED) || method.names(PULL_TO_DISMISS_EXPERIMENT)
    }

    private fun declares(owner: ClassDef, name: String) = owner.methods.any {
        it.name == name && it.returnType == "Z" && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameters() == listOf("I", "Landroid/view/KeyEvent;")
    }

    /** The main activity and the app's classes above it, up to the first that has both key methods. */
    private fun chain(build: File): List<ClassDef> {
        val found = mutableListOf<ClassDef>()
        var type: String? = MAIN_ACTIVITY
        while (type != null) {
            val owner = FixtureDex.classes(build, setOf(type))[type] ?: break
            found += owner
            if (KEYS.all { (name, _) -> declares(owner, name) }) break
            type = owner.superclass
        }
        return found
    }

    private fun keyMethod(chain: List<ClassDef>, name: String): Method = chain.first { declares(it, name) }.methods.single {
        it.name == name && it.parameters() == listOf("I", "Landroid/view/KeyEvent;")
    }

    @Test
    fun `each declared APK asks the volume buttons first in the main activity's key methods`() {
        for (build in Fixtures.declaredBuilds()) {
            val chain = chain(build)
            assertTrue("${build.name}: the main activity's key methods are in the app", KEYS.all { (name, _) -> chain.any { declares(it, name) } })
            val context = PatchContexts.of((ExtensionDex.classes() + experiments(build) + chain).distinctBy { it.type })

            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            assertEquals("${build.name}: volumeKeys", 1, PinPageKit.flag(context, "volumeKeys"))
            assertEquals("${build.name}: the pull-down still goes in", 1, PinPageKit.flag(context, "pullToDismiss"))

            for ((name, hook) in KEYS) {
                val clean = keyMethod(chain, name)
                val body = PinPageKit.patched(context, clean)
                val where = "${build.name}: ${clean.definingClass}->$name"
                val target = "$VOLUME_KEYS->$hook(Landroid/app/Activity;ILandroid/view/KeyEvent;)I"
                assertEquals("$where asks once", 1, body.count { PinPageKit.target(it) == target })
                // this, the key code and the event are the last three registers.
                val self = clean.implementation!!.registerCount - 3
                val code = self + 1
                val ask = body[0] as RegisterRangeInstruction
                assertEquals("$where asks first", target, PinPageKit.target(ask))
                assertEquals("$where hands over this, the code and the event", listOf(self, 3), listOf(ask.startRegister, ask.registerCount))
                assertEquals(Opcode.MOVE_RESULT, body[1].opcode)
                assertEquals("$where keeps the answer as the key code", code, (body[1] as OneRegisterInstruction).registerA)
                assertEquals(Opcode.IF_GEZ, body[2].opcode)
                assertEquals(code, (body[2] as OneRegisterInstruction).registerA)
                assertEquals("$where goes on to its own first instruction for a key it keeps",
                    5, (body[2] as BuilderOffsetInstruction).target.location.index)
                assertEquals("$where answers true for a key a pin page took", 1, (body[3] as NarrowLiteralInstruction).narrowLiteral)
                assertEquals(code, (body[3] as OneRegisterInstruction).registerA)
                assertEquals(Opcode.RETURN, body[4].opcode)
                assertEquals(code, (body[4] as OneRegisterInstruction).registerA)
                assertEquals("$where's own code follows", PinPageKit.kinds(clean.instructions()), PinPageKit.kinds(body.drop(5)))
            }
        }
    }

    @Test
    fun `a build without the main activity still gets the rest of the patch and no volume buttons`() {
        val build = Fixtures.declaredBuilds().last()
        val chain = chain(build)
        val cases = linkedMapOf(
            "no main activity" to emptyList<ClassDef>(),
            "nothing above it" to chain.take(1),
        )
        for ((reason, extra) in cases) {
            val context = PatchContexts.of((ExtensionDex.classes() + experiments(build) + extra).distinctBy { it.type })
            experimentHookPatch.execute(context)
            swipeToClosePinsPatch.execute(context)
            assertEquals("$reason: swipeToClosePins", 1, PinPageKit.flag(context, "swipeToClosePins"))
            assertEquals("$reason: pullToDismiss", 1, PinPageKit.flag(context, "pullToDismiss"))
            assertEquals("$reason: volumeKeys", 0, PinPageKit.flag(context, "volumeKeys"))
            for (owner in extra) for (method in owner.methods.filter { it.implementation != null }) {
                assertFalse("$reason: ${owner.type}->${method.name} kept as it was",
                    PinPageKit.patched(context, method).any { PinPageKit.target(it)?.startsWith(VOLUME_KEYS) == true })
            }
        }
    }

    @Test
    fun `an extension without the volume buttons refuses the patch`() {
        val build = Fixtures.declaredBuilds().last()
        val app = experiments(build) + chain(build)
        fun without(method: String) = ExtensionDex.classes().map { owner ->
            if (owner.type != VOLUME_KEYS) owner else ImmutableClassDef(
                owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.name == method },
            )
        }
        val cases = linkedMapOf(
            "no volumeKeys stub" to Pair(PinPageKit.extensionWithout("volumeKeys"), "volumeKeys"),
            "no down hook" to Pair(without("down"), "stub named down"),
            "no up hook" to Pair(without("up"), "stub named up"),
        )
        for ((reason, case) in cases) {
            val context = PatchContexts.of((case.first + app).distinctBy { it.type })
            experimentHookPatch.execute(context)
            val thrown = assertThrows(reason, PatchException::class.java) { swipeToClosePinsPatch.execute(context) }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(case.second))
            for (flag in listOf("swipeToClosePins", "pullToDismiss", "volumeKeys")) {
                assertEquals("$reason: $flag", 0, PinPageKit.flagOrZero(context, flag))
            }
        }
    }
}
