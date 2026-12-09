/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.looping

import app.morphe.Fixtures
import app.morphe.patches.pinedrama.interaction.resume.FeedPlayCompletedFingerprint
import app.morphe.patches.pinedrama.interaction.resume.FeedPlayProgressFingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Stop video looping rests on, held to each declared PineDrama build. The engine's
 * setLooping is renamed, so the patch finds the implementation by the line it logs. That has to be
 * one instance method, TTVideoEngine has to hand its own boolean setter to it, and every class
 * built on the implementation that declares the same setter has to reach it through super, or a
 * loop request could go around the hook.
 */
class StopVideoLoopingAnchorsTest {
    @Test
    fun `the engine's loop setter is one method the engine and its subclasses reach`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val taken = classes.values.flatMap { classDef ->
                classDef.methods.filter {
                    it.parameters() == listOf("Z") && it.returnType == "V" &&
                        VideoEngineSetLoopingFingerprint.takes(it, classDef)
                }.map { classDef to it }
            }
            assertEquals("${apk.name}: ${taken.map { "${it.first.type}->${it.second.name}" }}", 1, taken.size)
            val (implementation, setter) = taken.single()
            assertFalse("${apk.name}: the loop setter is static", AccessFlags.STATIC.isSet(setter.accessFlags))

            val engine = classes[TT_VIDEO_ENGINE] ?: throw AssertionError("${apk.name}: no $TT_VIDEO_ENGINE")
            assertTrue("${apk.name}: TTVideoEngine never hands a boolean setter to ${implementation.type}->${setter.name}",
                engine.methods.any { method ->
                    method.parameters() == listOf("Z") && method.returnType == "V" &&
                        method.calls { it.definingClass == implementation.type && it.name == setter.name }
                })

            val below = generateSequence(setOf(implementation.type)) { types ->
                classes.values.filter { it.superclass in types }.map { it.type }.toSet().takeIf { it.isNotEmpty() }
            }.drop(1).flatten()
            for (type in below) {
                val subclass = classes.getValue(type)
                if (subclass.methods.none { it.name == setter.name && it.parameters() == listOf("Z") }) continue
                assertTrue("${apk.name}: $type declares ${setter.name}(Z) and never reaches the hooked one",
                    subclass.methods.any { method ->
                        method.calls(viaSuper = true) { it.name == setter.name && it.parameterTypes.map(CharSequence::toString) == listOf("Z") }
                    })
            }
        }
    }

    @Test
    fun `the player's completion and progress reports are one method each`() {
        Fixtures.forEachDeclared { apk ->
            val controller = classesOf(apk)[PLAYER_CONTROLLER] ?: throw AssertionError("${apk.name}: no $PLAYER_CONTROLLER")
            for (fingerprint in listOf(FeedPlayCompletedFingerprint, FeedPlayProgressFingerprint)) {
                val taken = controller.methods.filter { fingerprint.takes(it, controller) }
                assertEquals("${apk.name}: ${fingerprint.javaClass.simpleName}", 1, taken.size)
                assertFalse(AccessFlags.STATIC.isSet(taken.single().accessFlags))
            }
        }
    }

    @Test
    fun `the patch overrides the loop request and registers last`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/looping/StopVideoLoopingPatch.kt").readText()
        for (call in listOf("overrideLooping(Z)Z", "move-result p1", "onPlayCompleted(Ljava/lang/String;)V",
            "onPlayProgress(Ljava/lang/String;JJ)V", "enableStopVideoLooping()V")) {
            assertTrue("the patch never names $call", source.contains(call))
        }
        assertTrue(source.indexOf("enableStopVideoLooping()V") > source.indexOf("onPlayProgress("))
    }

    private fun Method.parameters() = parameterTypes.map { it.toString() }

    private fun Method.calls(viaSuper: Boolean = false, test: (MethodReference) -> Boolean): Boolean =
        implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
            (!viaSuper || instruction.opcode == Opcode.INVOKE_SUPER || instruction.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                test(reference)
        } ?: false

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }

    private companion object {
        const val TT_VIDEO_ENGINE = "Lcom/ss/ttvideoengine/TTVideoEngine;"
        const val PLAYER_CONTROLLER = "Lcom/ss/android/ugc/aweme/feed/controller/PlayerController;"
    }
}
