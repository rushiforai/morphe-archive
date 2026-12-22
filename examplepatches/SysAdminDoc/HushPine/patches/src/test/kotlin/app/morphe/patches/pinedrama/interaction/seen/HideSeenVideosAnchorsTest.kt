/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.seen

import app.morphe.Fixtures
import app.morphe.patches.pinedrama.interaction.blockauthor.PlayerProgressAidFingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Hide already seen videos records a video from the player's progress callback, handing the
 * extension `p1 .. p5` as the id, the position and the duration. Held to each declared build.
 */
class HideSeenVideosAnchorsTest {
    @Test
    fun `the progress callback is one instance method taking the id, position and duration`() {
        Fixtures.forEachDeclared { apk ->
            val owner = "Lcom/ss/android/ugc/aweme/feed/controller/PlayerController;"
            val classDef = classesOf(apk)[owner] ?: throw AssertionError("${apk.name}: no $owner")
            val taken = classDef.methods.filter { PlayerProgressAidFingerprint.takes(it, classDef) }
            assertEquals("${apk.name}: progress callbacks", 1, taken.size)
            assertEquals("${apk.name}: parameters", listOf("Ljava/lang/String;", "J", "J"),
                taken.single().parameterTypes.map { it.toString() })
            assertNull(apk.name, seenHookProblem(taken.single()))
        }
    }

    @Test
    fun `a static progress callback stops the patch`() {
        val instance = ImmutableMethod(
            "Lcom/ss/android/ugc/aweme/feed/controller/PlayerController;", "onPlayProgressChange",
            null, "V", AccessFlags.PUBLIC.value, null, null, null,
        )
        assertNull(seenHookProblem(instance))
        val static = ImmutableMethod(
            instance.definingClass, instance.name, null, "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, null,
        )
        assertEquals("the progress callback is static, so p1 is no longer the video id", seenHookProblem(static))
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
