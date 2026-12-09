/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.gesture

import app.morphe.Fixtures
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Swipe-left controls rests on, held to each declared PineDrama build. The feed-to-profile
 * pager has one base class, the only one that declares setPagingMainValve. It declares a private
 * getIsPageEnabled and the three touch methods that ask it, and every return of the check hands
 * back v0 with no branch landing on it, so a call placed before each return hears PineDrama's
 * own answer on every path. No class below the base overrides the check or its onTouchEvent, and
 * one that overrides the dispatch or the intercept calls the base's, so the hooks reach every
 * pager built on it. The intercept override (`LX/0Xe4` on 48.0.4) can take a gesture for its own
 * listeners without asking the base, but its dispatch always does, so the gesture is still read.
 */
class SwipeLeftAnchorsTest {
    @Test
    fun `each declared build pages feed to profile through one base, asked in one place`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val valves = classes.values.filter { classDef -> classDef.methods.any { it.name == "setPagingMainValve" } }
            assertEquals("classes declaring setPagingMainValve", 1, valves.size)
            val base = valves.single()

            for ((name, fingerprint) in listOf(
                "dispatchTouchEvent" to MainPagerDispatchFingerprint,
                "onInterceptTouchEvent" to MainPagerInterceptFingerprint,
                "onTouchEvent" to MainPagerTouchFingerprint,
            )) {
                // The name first: the fingerprint's custom check walks the class's methods.
                val taken = classes.values.flatMap { classDef ->
                    classDef.methods.filter { it.name == name && fingerprint.takes(it, classDef) }
                }
                assertEquals("$name matches: ${taken.map { it.definingClass }}", 1, taken.size)
                assertEquals(base.type, taken.single().definingClass)
            }

            val gate = base.methods.filter { MainPagerPageEnabledFingerprint.takes(it, base) }
            assertEquals("getIsPageEnabled", 1, gate.size)
            val check = gate.single()
            // The hook names p0 in a four-bit invoke.
            assertTrue("getIsPageEnabled has ${check.implementation!!.registerCount} registers",
                check.implementation!!.registerCount <= 16)
            val returns = check.pageEnabledReturns()
            assertTrue("the check returns", returns.isNotEmpty())
            val instructions = check.implementation!!.instructions.toList()
            val addresses = instructions.runningFold(0) { address, instruction -> address + instruction.codeUnits }
            val targets = instructions.withIndex()
                .filter { it.value is OffsetInstruction }
                .map { addresses[it.index] + (it.value as OffsetInstruction).codeOffset }
                .toSet()
            for (index in returns) {
                assertTrue("a branch lands on the return at $index", addresses[index] !in targets)
                assertEquals(Opcode.RETURN, instructions[index].opcode)
            }

            val below = generateSequence(setOf(base.type)) { types ->
                classes.values.filter { it.superclass in types }.map { it.type }.toSet().takeIf { it.isNotEmpty() }
            }.drop(1).flatten().toSet()
            assertTrue("nothing is built on the pager base", below.isNotEmpty())
            for (type in below) {
                for (method in classes.getValue(type).methods) {
                    val parameters = method.parameterTypes.map { it.toString() }
                    when {
                        method.name in OWN_ONLY && parameters.size <= 1 ->
                            throw AssertionError("$type overrides ${method.name}, which only the base may hold")
                        // The home pager's own class (`LX/0Xe4` on 48.0.4) runs its listeners first
                        // and then hands the event on, so the base's hooks still see it.
                        method.name in PASSED_ON && parameters == listOf(MOTION_EVENT) ->
                            assertTrue("$type->${method.name} never calls the base's", method.callsSuper())
                    }
                }
            }
        }
    }

    private fun Method.callsSuper(): Boolean = implementation?.instructions?.any { instruction ->
        (instruction.opcode == Opcode.INVOKE_SUPER || instruction.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((instruction as ReferenceInstruction).reference as MethodReference).name == name
    } ?: false

    @Test
    fun `the patch hooks every touch method and needs Double-tap controls`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/gesture/SwipeLeftPatch.kt").readText()
        for (call in listOf("pagingEnabled(", "onMainPagerDispatch", "onMainPagerTouch", "onMainPagerOwnTouch",
            "enableSwipeLeft", "doubleTapPatch")) {
            assertTrue("the patch never names $call", source.contains(call))
        }
    }

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }

    private companion object {
        const val MOTION_EVENT = "Landroid/view/MotionEvent;"
        /** Hooked methods no class below the base may override. */
        val OWN_ONLY = setOf("getIsPageEnabled", "onTouchEvent")
        /** Hooked methods a class below may override, as long as it calls the base's. */
        val PASSED_ON = setOf("dispatchTouchEvent", "onInterceptTouchEvent")
    }
}
