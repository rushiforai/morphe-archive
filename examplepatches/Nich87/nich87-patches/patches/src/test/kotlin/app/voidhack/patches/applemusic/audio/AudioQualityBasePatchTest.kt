package app.voidhack.patches.applemusic.audio

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioQualityBasePatchTest {
    @Test
    fun gaplessPeriodReachesBothRenderersIncludingUnprotectedStreams() {
        val stream = "Lcom/google/android/exoplayer2/source/SampleStream;"
        val base = "Lcom/google/android/exoplayer2/BaseRenderer;"
        fun mutable(type: String) = ImmutableClassDef(
            type, 1, "Ljava/lang/Object;", emptyList(), null, emptyList(), emptyList(), emptyList(),
        ).toMutable()
        fun renderer(type: String, method: String, parameter: String) = mutable(type).apply {
            addQualityHelperMethod("invalidatePeriodId", listOf(stream, "J"), "V", 4, 1, "return-void")
            addQualityHelperMethod(method, listOf(parameter), "V", 4, 1, "const-wide/16 v0, 0\nreturn-void")
        }
        val audio = renderer(SV_RENDERER, "setAudioFormat", EXO_FORMAT)
        val codec = renderer("Lcom/apple/android/music/playback/renderer/SVMediaCodecAudioRenderer;",
            "onInputFormatChanged", "Lcom/google/android/exoplayer2/FormatHolder;")
        val player = mutable(EXO_INTERNAL)
        player.addReadingPeriodHooks(audio, codec)

        val code = player.methods.single { it.name == "voidhackSetReadingPeriod" }.instructions
        assertEquals(Opcode.IF_EQZ, code.first().opcode)
        assertEquals(4, (code.first() as OneRegisterInstruction).registerA) // p1 (SampleStream)
        assertEquals(code.last().location.codeAddress, (code.first() as OffsetInstruction).codeOffset)
        assertEquals(base, (code[1] as ReferenceInstruction).reference.toString())
        assertEquals(base, (code[3] as ReferenceInstruction).reference.toString())
        val call = code[code.lastIndex - 1]
        assertEquals(Opcode.INVOKE_VIRTUAL, call.opcode)
        assertEquals("$base->invalidatePeriodId(${stream}J)V", (call as ReferenceInstruction).reference.toString())
        for (target in listOf(audio, codec)) {
            val store = target.methods.single { it.name == "invalidatePeriodId" }.instructions.first()
            val load = target.methods.single { it.name != "invalidatePeriodId" }.instructions.first()
            assertEquals(Opcode.IPUT_WIDE, store.opcode)
            assertEquals(Opcode.IGET_WIDE, load.opcode)
            val period = target.instanceFields.single { it.name == "voidhackPeriodId" }
            assertEquals(period, (store as ReferenceInstruction).reference)
            assertEquals(period, (load as ReferenceInstruction).reference)
        }
    }
}
