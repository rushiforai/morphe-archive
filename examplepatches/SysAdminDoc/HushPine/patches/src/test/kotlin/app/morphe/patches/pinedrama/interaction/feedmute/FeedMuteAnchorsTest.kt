package app.morphe.patches.pinedrama.interaction.feedmute

import app.morphe.Fixtures
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * What Mute feed videos hooks, held to each declared build: each fingerprint takes exactly one
 * method, the members the extension's bridges call resolve and are public (the same resolution
 * the patch runs), the engine's play() opens with TTVideoEngine's own, every guarded method has a
 * local for the answer, and one page focus helper answers the shape.
 */
class FeedMuteAnchorsTest {
    @Test
    fun `the feed engine, its mute and both focus requests resolve on each build`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val version = Fixtures.versionOf(apk)
            fun single(fingerprint: Fingerprint, label: String): Method {
                val taken = classes.values.flatMap { classDef ->
                    classDef.methods.filter { fingerprint.takes(it, classDef) }
                }
                assertEquals("$version: $label takes ${taken.map { "${it.definingClass}->${it.name}" }}", 1, taken.size)
                return taken.single()
            }

            val play = single(FeedEnginePlayFingerprint, "FeedEnginePlayFingerprint")
            val setIsMute = single(EngineSetIsMuteFingerprint, "EngineSetIsMuteFingerprint")
            val abandon = single(SimAudioSessionAbandonFingerprint, "SimAudioSessionAbandonFingerprint")
            val request = single(SimAudioFocusRequestFingerprint, "SimAudioFocusRequestFingerprint")
            val controllerPlay = single(PlayerPlayFingerprint, "PlayerPlayFingerprint")
            assertEquals("$version: the controller play's Aweme register", 1, controllerPlay.awemeParameterRegister())

            val first = play.implementation!!.instructions.first()
            assertEquals("$version: play() doesn't open with the super call", Opcode.INVOKE_SUPER, first.opcode)
            assertEquals("$TT_VIDEO_ENGINE->play()V", (first as ReferenceInstruction).reference.toString())

            val members = resolveFeedMuteMembers(play, setIsMute, abandon, request) { classes[it] }
            assertEquals("$version: the engine's play() is on the engine the members name", play.definingClass, members.engine)
            assertEquals("$version: the give-up is the session's own", abandon.definingClass, members.session)
            assertEquals("$version: the bridge's give-up name", abandon.name, members.sessionAbandon)
            val session = classes.getValue(members.session)
            val sessionRequest = session.methods.single { it.name == members.sessionRequest && it.parameterTypes.isEmpty() }
            assertTrue("$version: ${members.session}->${members.sessionRequest}() has no local for the guard",
                sessionRequest.implementation!!.registerCount - 1 >= 1)

            val candidates = classes.values.filter { classDef ->
                classDef.methods.any { AbandonAudioFocusFingerprint.takes(it, classDef) }
            }
            val page = resolvePageFocus(candidates) { classes[it] }
            assertTrue("$version: ${page.helper}->${page.request.name}(Context) has no local for the guard",
                page.request.implementation!!.registerCount - 2 >= 1)

            if (version == "48.2.3") {
                // Read off 48.2.3 with a dex dump: TTVideoEngine.LJII(Z)V calls LX/0WDR.LJII(Z)V,
                // the session LX/0Ulr asks in LIZ() and gives up in LIZJ(), and the page helper
                // LX/0eR1 asks in LIZIZ(Context) and gives up in LIZ(Context).
                assertEquals("$TT_VIDEO_ENGINE->LJII(Z)V",
                    "${members.setMute.definingClass}->${members.setMute.name}(${members.setMute.parameterTypes.joinToString("")})${members.setMute.returnType}")
                assertEquals("LX/0UYs;", members.engine)
                assertEquals("LX/0Ulr;", members.session)
                assertEquals("LIZ", members.sessionRequest)
                assertEquals("LIZJ", members.sessionAbandon)
                assertEquals("LX/0eR1;", page.helper)
                assertEquals("LIZIZ", page.request.name)
                assertEquals("LIZ", page.abandon.name)
            }
        }
    }

    /** A helper that lost its focus listener field is no helper, and the patch stops. */
    @Test
    fun `a page helper of another shape is refused`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val helper = classes.getValue(resolvePageFocus(classes.values.filter { classDef ->
                classDef.methods.any { AbandonAudioFocusFingerprint.takes(it, classDef) }
            }) { classes[it] }.helper)
            val withoutListener = helper.copy(fields = helper.fields.filter { it.type == AUDIO_MANAGER })
            try {
                resolvePageFocus(listOf(withoutListener)) { if (it == helper.type) withoutListener else classes[it] }
                fail("${Fixtures.versionOf(apk)}: a helper with no focus listener was taken")
            } catch (refused: PatchException) {
                assertTrue(refused.message!!, refused.message!!.contains("found 0"))
            }
        }
    }

    private fun ClassDef.copy(fields: Iterable<Field>): ClassDef =
        ImmutableClassDef(type, accessFlags, superclass, interfaces, sourceFile, annotations, fields, methods)

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val classes = HashMap<String, ClassDef>()
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) classes.putIfAbsent(classDef.type, classDef)
        }
        return classes
    }
}
