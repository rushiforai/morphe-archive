/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.gesture

import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.patches.pinedrama.interaction.blockauthor.PlayerProgressAidFingerprint
import app.morphe.takes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Double-tap controls hooks, held to each declared PineDrama build: the three panels and the
 * landscape cell a double tap likes through, the feed's tap timer and its double tap timeout reads, the comment and heart
 * assems the actions press, and the player's progress report. Each is one method, and each frame
 * has the local the hook answers in.
 */
class DoubleTapAnchorsTest {
    @Test
    fun `every place a double tap likes through is one method with a local to answer in`() {
        Fixtures.forEachDeclared { apk ->
            val build = Build(apk)
            doubleTapRouteMethods.forEach { (owner, name) ->
                val method = build.single(doubleTapRoute(owner, name), owner)
                assertFalse("$owner->$name is static", AccessFlags.STATIC.isSet(method.accessFlags))
                val locals = method.implementation!!.registerCount - 2
                assertTrue("$owner->$name has $locals locals", locals >= 1)
            }
            // The newer landscape cell's like answers in a boolean, which the hook hands back.
            val landscape = build.single(LandscapeDiggDoubleTapFingerprint, LANDSCAPE_DIGG_COMPONENT)
            assertFalse("the landscape cell's onDoubleTap is static", AccessFlags.STATIC.isSet(landscape.accessFlags))
            assertEquals("Z", landscape.returnType)
            assertTrue("the landscape cell's onDoubleTap has no local", landscape.implementation!!.registerCount - 2 >= 1)
        }
    }

    @Test
    fun `the feed's tap timer reads the double tap timeout`() {
        Fixtures.forEachDeclared { apk ->
            val build = Build(apk)
            val taken = build.methods.filter { (classDef, method) -> FeedTapTimerFingerprint.takes(method, classDef) }.toList()
            assertEquals("${taken.map { "${it.first.type}->${it.second.name}" }}", 1, taken.size)
            val reads = taken.single().second.doubleTapTimeoutReads()
            assertTrue("the tap timer never keeps getDoubleTapTimeout's answer", reads.isNotEmpty())
        }
    }

    @Test
    fun `the comment button, its bind, the heart and the progress report are one method each`() {
        Fixtures.forEachDeclared { apk ->
            val build = Build(apk)
            for ((fingerprint, owner) in listOf(
                CommentViewFingerprint to VIDEO_COMMENT_ASSEM,
                CommentBindFingerprint to VIDEO_COMMENT_ASSEM,
                LikeViewFingerprint to VIDEO_DIGG_ASSEM,
                PlayerProgressAidFingerprint to "Lcom/ss/android/ugc/aweme/feed/controller/PlayerController;",
            )) {
                val method = build.single(fingerprint, owner)
                assertFalse("$owner->${method.name} is static", AccessFlags.STATIC.isSet(method.accessFlags))
            }
        }
    }

    @Test
    fun `the patch hooks every anchor and registers last`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/gesture/DoubleTapPatch.kt").readText()
        for (call in listOf("onDoubleTap(Landroid/view/MotionEvent;)Z", "LandscapeDiggDoubleTapFingerprint.method",
            "feedDoubleTapTimeout(I)I",
            "registerCommentView(", "bindCommentView(", "registerLikeView(", "recordProgress(")) {
            assertTrue("the patch never calls $call", source.contains(call))
        }
        assertTrue(source.indexOf("enableDoubleTap()V") > source.indexOf("recordProgress("))
    }

    /** One fixture's classes by type; methods are walked on each ask, never held. */
    private class Build(apk: File) {
        val byType = HashMap<String, ClassDef>()

        init {
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
            }
        }

        val methods: Sequence<Pair<ClassDef, Method>>
            get() = byType.values.asSequence().flatMap { classDef -> classDef.methods.asSequence().map { classDef to it } }

        /** The one method of [owner] the fingerprint takes. */
        fun single(fingerprint: Fingerprint, owner: String): Method {
            val classDef = byType[owner] ?: throw AssertionError("no $owner")
            val taken = classDef.methods.filter { fingerprint.takes(it, classDef) }
            assertEquals("$owner: ${taken.map { it.name }}", 1, taken.size)
            return taken.single()
        }
    }
}
