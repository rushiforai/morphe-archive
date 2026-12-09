/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.gesture

import app.morphe.Fixtures
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Long-press controls hooks, held to each declared PineDrama build: the edge speed-up's one
 * eligibility check, the feed's two coordinate listeners and the interface they share, and the
 * feed gesture listener's long press. Each hook answers in v0 and names p1 in a four-bit invoke,
 * so each frame needs a local and no more than sixteen registers.
 */
class LongPressAnchorsTest {
    @Test
    fun `the edge speed-up has one eligibility check that fits the hook`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val edge = classes.getValue(EDGE_SPEEDUP)
            val taken = edge.methods.filter { EdgeSpeedupEligibilityFingerprint.takes(it, edge) }
            assertEquals("${taken.map { it.name }}", 1, taken.size)
            assertFits(taken.single().implementation!!.registerCount, "the eligibility check")
        }
    }

    @Test
    fun `the feed has two coordinate listeners sharing one callback interface`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val listeners = classes.values.filter { classDef ->
                classDef.holdsFeedPageParams() && classDef.methods.any { method ->
                    CoordinateLongPressCallbackFingerprint.takes(method, classDef)
                }
            }
            assertEquals("${listeners.map { it.type }}", 2, listeners.size)
            val shared = listeners[0].interfaces.toSet() intersect listeners[1].interfaces.toSet()
            assertEquals("shared interfaces $shared", 1, shared.size)
            val callbacks = classes.getValue(shared.single()).methods.filter { method ->
                method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf("F", "F")
            }
            assertEquals(1, callbacks.size)
            for (listener in listeners) {
                val callback = listener.methods.single { CoordinateLongPressCallbackFingerprint.takes(it, listener) }
                assertTrue(callback.isCoordinateCallback())
                assertFits(callback.implementation!!.registerCount, "${listener.type}->${callback.name}")
            }
        }
    }

    @Test
    fun `one feed gesture listener takes the long press, and not the landscape one`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val taken = classes.values.flatMap { classDef ->
                // The name first: the class fingerprint walks every method of the class on each ask.
                classDef.methods.filter { it.name == "onLongPress" && FeedLongPressFingerprint.takes(it, classDef) }
                    .map { classDef to it }
            }
            assertEquals("${taken.map { "${it.first.type}->${it.second.name}" }}", 1, taken.size)
            val (listener, method) = taken.single()
            assertTrue("the listener holds the landscape cell", listener.fields.none { it.type == LANDSCAPE_CELL })
            val registers = method.implementation!!.registerCount
            assertTrue("${listener.type}->onLongPress has no local", registers - 2 >= 1)
        }
    }

    @Test
    fun `the patch hooks every anchor and needs Double-tap controls`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/gesture/LongPressPatch.kt").readText()
        for (call in listOf("allowNativeEdgeSpeedup(F)Z", "onLongPress(F)Z", "onLongPress(\$MOTION_EVENT)Z", "doubleTapPatch")) {
            assertTrue("the patch never names $call", source.contains(call))
        }
    }

    private fun assertFits(registers: Int, what: String) {
        assertTrue("$what has $registers registers, more than a four-bit p1 reaches", registers <= 16)
        // Two float parameters and this take three, so a local needs four.
        assertTrue("$what has no local to answer in", registers >= 4)
    }

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }
}
