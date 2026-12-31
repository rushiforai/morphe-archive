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
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/**
 * Square avatars: the avatar builder's shape setter, the accessory layer's and the backing frame's
 * shape method each hand their shape to the extension first thing and keep its answer, cast back to
 * Tumblr's shape enum. Tumblr's own steps are otherwise unchanged.
 */
@Category(FixtureTests::class)
class SquareAvatarsFixtureTest {
    /** The backing frame, the shape enum it takes, and every class with a method taking that shape. */
    private fun classes(build: File): List<ClassDef> {
        val frame = FixtureDex.classes(build, setOf(AVATAR_BACKING)).values.single()
        val shape = frame.methods.single { it.parameterTypes.size == 2 && it.parameterTypes[1].toString() == "I" }
            .parameterTypes[0].toString()
        val takers = FixtureDex.classesWhere(build, { true }) { method -> method.parameterTypes.any { it.toString() == shape } }
        return ExtensionDex.classes() + takers + FixtureDex.classes(build, setOf(shape)).values
    }

    @Test fun `each declared build hands the three avatar shapes to the extension first thing`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(classes(build))
            val found = context.resolveAvatarShapes()
            assertEquals("${build.name}: the builder, the layer and the backing", 3, found.methods.size)
            assertEquals("${build.name}: the backing is the frame's", AVATAR_BACKING, found.methods[2].definingClass)
            val before = found.methods.map { method -> method.instructionList().map { it.opcode } }

            squareAvatarsPatch.execute(context)

            found.methods.forEachIndexed { n, method ->
                val name = "${build.name}: ${method.definingClass}->${method.name}"
                val body = context.mutableClassDefBy(method.definingClass).methods.single { it.sameAs(method) }.instructionList()
                // The first parameter's register: every parameter here takes one.
                val shape = method.implementation!!.registerCount - method.parameterTypes.size
                assertEquals("$name: the extension is asked first", AVATAR_SHAPE_HOOK, body[0].methodRef()?.toString())
                assertEquals("$name: with the shape", listOf(shape), body[0].namedRegisters())
                assertEquals(name, Opcode.MOVE_RESULT_OBJECT, body[1].opcode)
                assertEquals("$name: its answer goes back where the shape was", listOf(shape), body[1].namedRegisters())
                assertEquals(name, Opcode.CHECK_CAST, body[2].opcode)
                assertEquals(name, listOf(shape), body[2].namedRegisters())
                assertEquals("$name: cast back to the shape", found.shape, ((body[2] as ReferenceInstruction).reference as TypeReference).type)
                assertEquals("$name keeps every step of its own", before[n], body.drop(3).map { it.opcode })
            }
            for (flag in listOf("squareAvatars", "avatarShapes")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }.implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }
}
