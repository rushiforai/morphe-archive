package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag

private const val VOICE_LISTENER = "LX/Dr5;"
private const val VOICE_BUBBLES = "LX/cNZ;"
internal const val SYNTHETIC_VOICE_AUTOPLAY = "$VOICE_BUBBLES->FTK()V"
private const val VOICE_PLAYER_STATES = "LX/Bpl;->FTN(Ljava/lang/Integer;)V"
private const val VOICE_RECORDER = "LX/bML;"

/** The player's state change, cut down to the three calls it sends a listener when a clip plays to its end. */
private val VOICE_END_BODY = """
    iget-object v4, p0, LX/Bpl;->A01:Ljava/lang/Object;
    check-cast v4, LX/96D;
    iget-object v3, v4, LX/96D;->A06:LX/Dr5;
    if-eqz v3, :progress
    iget-wide v1, v4, LX/96D;->A00:J
    const/high16 v0, 0x42c80000
    invoke-interface {v3, v1, v2, v0}, LX/Dr5;->FnV(JF)V
    :progress
    iget-object v2, v4, LX/96D;->A06:LX/Dr5;
    if-eqz v2, :start
    iget-wide v0, v4, LX/96D;->A00:J
    invoke-interface {v2, v0, v1}, LX/Dr5;->FS3(J)V
    :start
    iget-object v0, v4, LX/96D;->A06:LX/Dr5;
    if-eqz v0, :done
    invoke-interface {v0}, LX/Dr5;->FTK()V
    :done
    return-void
""".trimIndent()

/** The bubbles' listener as 591 writes it (five registers, so p0 is v4): the waveform bubble, then the plain one. */
private val VOICE_FINISHED_BODY = """
    iget v0, p0, LX/cNZ;->${'$'}t:I
    if-eqz v0, :plain
    iget-object v0, p0, LX/cNZ;->A00:Ljava/lang/Object;
    check-cast v0, LX/cNL;
    invoke-virtual {v0}, LX/cNL;->A0D()V
    return-void
    :plain
    iget-object v0, p0, LX/cNZ;->A00:Ljava/lang/Object;
    check-cast v0, LX/d5x;
    invoke-virtual {v0}, LX/d5x;->A03()V
    return-void
""".trimIndent()

/** The voice recorder's listener answers the same call, holding a dialog, not a bubble. */
private val RECORDER_FINISHED_BODY = """
    iget-object v0, p0, LX/bML;->A00:Ljava/lang/Object;
    check-cast v0, Lcom/facebook/xapp/messaging/composer/audio/recordcontrols/fragments/BaseRecordingControlsDialogFragment;
    return-void
""".trimIndent()

private fun listenerFields(owner: String) = listOf(
    ImmutableField(owner, "\$t", "I", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, null),
    ImmutableField(owner, "A00", "Ljava/lang/Object;", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, null),
)

private fun voiceFinished(body: String = VOICE_FINISHED_BODY) = fixtureMethod(SYNTHETIC_VOICE_AUTOPLAY, body, 5)

/** The player, both listeners, and the two bubble views over the views' shared ViewGroup. */
internal fun voiceAutoplayFixture(finished: MutableMethod = voiceFinished(), endBody: String = VOICE_END_BODY): List<MutableClass> = listOf(
    fixtureClass("LX/Bpl;", listOf(fixtureMethod(VOICE_PLAYER_STATES, endBody, 6))),
    fixtureClass(VOICE_BUBBLES, listOf(finished), interfaces = listOf(VOICE_LISTENER), extraFields = listenerFields(VOICE_BUBBLES)),
    fixtureClass(VOICE_RECORDER, listOf(fixtureMethod("$VOICE_RECORDER->FTK()V", RECORDER_FINISHED_BODY, 4)),
        interfaces = listOf(VOICE_LISTENER), extraFields = listenerFields(VOICE_RECORDER)),
    fixtureClass("LX/VlA;", superclass = "Landroid/view/ViewGroup;"),
    fixtureClass("LX/cNL;", superclass = "LX/VlA;"),
    fixtureClass("LX/d5x;", superclass = "LX/VlA;"),
)

private fun MutableMethod.voiceCode(): List<Instruction> = implementation!!.instructions.toList()

/** The hook went in first, passing the listener and nothing else, and every stock instruction follows it. */
private fun assertVoiceHook(method: MutableMethod, before: List<Instruction>, label: String) {
    val after = method.voiceCode()
    val hook = after.first()
    assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode, label)
    assertEquals(VOICE_FINISHED_HELPER, (hook as ReferenceInstruction).reference.toString(), label)
    assertEquals(1, (hook as RegisterRangeInstruction).registerCount, label)
    assertEquals(method.implementation!!.registerCount - 1, hook.startRegister, label)
    assertStockKept(before, after.drop(1), label)
}

class VoiceAutoplayTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theBubblesListenerHandsItselfOverAsItHearsAClipFinish() {
        assertEquals(setOf(SYNTHETIC_VOICE_AUTOPLAY), findControls(voiceAutoplayFixture()).getValue(VOICE_AUTOPLAY).map { it.hookId() }.toSet())
        val finished = voiceFinished()
        val before = finished.voiceCode()
        injectControl(VOICE_AUTOPLAY, mapOf(VOICE_AUTOPLAY to listOf(finished)))
        assertVoiceHook(finished, before, "fixture")
    }

    @Test fun aChangedPlayerOrListenerIsNotTakenAndABranchOntoTheStartIsRefusedBeforeAnyEdit() {
        fun changed(body: String, from: String, to: String): String {
            assertEquals(1, body.split(from).size - 1, from)
            return body.replace(from, to)
        }
        val cases = listOf(
            "no full progress bar before the finish" to voiceAutoplayFixture(endBody = changed(VOICE_END_BODY, "const/high16 v0, 0x42c80000", "const/high16 v0, 0x3f800000")),
            "no jump back to the start" to voiceAutoplayFixture(endBody = changed(VOICE_END_BODY, "LX/Dr5;->FS3(J)V", "LX/Dr5;->FS4(I)V")),
            "a listener holding no view" to voiceAutoplayFixture(voiceFinished(changed(changed(VOICE_FINISHED_BODY, "check-cast v0, LX/cNL;", "check-cast v0, LX/Other;"),
                "check-cast v0, LX/d5x;", "check-cast v0, LX/Other;"))),
        )
        for ((case, fixture) in cases) {
            assertEquals(emptyList(), findVoiceAutoplay(fixture).map { it.hookId() }, case)
            assertEquals(emptyList(), findControls(fixture).getValue(VOICE_AUTOPLAY), case)
        }
        // A loop back to the first instruction would run the hook again, so the patch stops first.
        val looping = voiceFinished(changed(VOICE_FINISHED_BODY, "iget v0, p0, LX/cNZ;->\$t:I\n", ":top\niget v0, p0, LX/cNZ;->\$t:I\nif-ltz v0, :top\n"))
        val before = looping.voiceCode()
        assertEquals(listOf(SYNTHETIC_VOICE_AUTOPLAY), findControls(voiceAutoplayFixture(looping)).getValue(VOICE_AUTOPLAY).map { it.hookId() })
        assertFailsWith<PatchException> { injectControl(VOICE_AUTOPLAY, mapOf(VOICE_AUTOPLAY to listOf(looping))) }
        assertEquals(before, looping.voiceCode())
    }

    @Tag("native") @Test fun everySupportedBuildGetsTheSwitchOnItsOneFinishedCall() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val hooks = findVoiceAutoplay(StockFixtureCache.classes(apk))
            assertEquals(1, hooks.size, code)
            assertEquals(activeProfile.hooks.getValue(VOICE_AUTOPLAY), hooks.map { it.hookId() }.toSet(), code)
            val finished = MutableMethod(hooks.single())
            val before = finished.voiceCode()
            injectControl(VOICE_AUTOPLAY, mapOf(VOICE_AUTOPLAY to listOf(finished)))
            assertVoiceHook(finished, before, code)
        }
    }
}
