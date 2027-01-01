package app.voidhack.patches.applemusic.audio

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsbDacOutputPatchTest {
    private fun fadeControl() = ImmutableClassDef(
        "Lcom/apple/android/music/playback/player/PlayerAudioFadeControl;", 1, "Ljava/lang/Object;",
        emptyList(), null, emptyList(), emptyList(), emptyList(),
    ).toMutable().apply {
        addSuppressedFadeHelpers("invoke-interface", "${EXO_RENDERER}->handleMessage(ILjava/lang/Object;)V")
    }

    @Test
    fun disabledCrossFadeOnlyProbesTheRouteForPendingTransitions() {
        val control = fadeControl()
        fun calls(method: MutableMethod) = method.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name
        }
        val check = control.methods.single { it.name == "voidhackCheckPlaybackFade" }
        assertEquals(listOf("isCrossFadeEnabled", "voidhackCancelPendingPreFade"), calls(check))
        val cancel = control.methods.single { it.name == "voidhackCancelPendingPreFade" }
        assertEquals(listOf("shouldSuppressCrossFade", "reset", "voidhackRestoreRendererVolumes"), calls(cancel))
        val code = cancel.instructions
        fun target(index: Int) = code[index].location.codeAddress + (code[index] as OffsetInstruction).codeOffset
        assertEquals("transitionDataAvailable", ((code[3] as ReferenceInstruction).reference as FieldReference).name)
        assertEquals(Opcode.IF_NEZ, code[4].opcode)
        assertEquals("isComputeTransitionJobExecuted", ((code[5] as ReferenceInstruction).reference as FieldReference).name)
        assertEquals(Opcode.IF_EQZ, code[6].opcode)
        assertEquals(code.last().location.codeAddress, target(6))
        assertEquals(code[7].location.codeAddress, target(4))
        assertEquals("shouldSuppressCrossFade", ((code[7] as ReferenceInstruction).reference as MethodReference).name)
        assertEquals(Opcode.IF_EQZ, code[9].opcode)
        assertEquals(code.last().location.codeAddress, target(9))
    }

    @Test
    fun onlyIdlePreFadesResetAndActiveFadesCompleteForExoRelease() {
        val control = fadeControl()
        val cancel = control.methods.single { it.name == "voidhackCancelPendingPreFade" }
        val complete = control.methods.single { it.name == "voidhackCompleteSuppressedCrossFade" }
        for (helper in control.methods) {
            if (helper.name == "voidhackCheckPlaybackFade") continue
            val code = helper.instructions
            assertEquals(AccessFlags.PRIVATE.value, helper.accessFlags)
            val handlers = helper.implementation!!.tryBlocks
            assertEquals(if (helper == complete) 2 else 1, handlers.size)
            for (handler in handlers) {
                val target = handler.exceptionHandlers.single()
                assertEquals("Ljava/lang/Exception;", target.exceptionType)
                assertEquals(Opcode.MOVE_EXCEPTION, code.single {
                    it.location.codeAddress == target.handlerCodeAddress
                }.opcode)
            }
            if (helper != cancel && helper != complete) continue
            fun fieldAt(index: Int) = ((code[index] as ReferenceInstruction).reference as FieldReference).name
            assertEquals("fadePhase", fieldAt(0))
            assertEquals("IDLE", fieldAt(1))
            assertEquals(if (helper == cancel) Opcode.IF_NE else Opcode.IF_EQ, code[2].opcode)
            assertEquals(code.subList(2, code.lastIndex).sumOf { it.codeUnits },
                (code[2] as OffsetInstruction).codeOffset)
            assertEquals(Opcode.RETURN_VOID, code.last().opcode)
        }
        fun callsReset(method: MutableMethod) =
            method.instructions.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "reset" }
        assertTrue(callsReset(cancel))
        assertFalse(callsReset(complete))
        val end = complete.instructions.takeLast(7)
        assertEquals(1f.toRawBits().toLong(), (end[0] as WideLiteralInstruction).wideLiteral)
        assertEquals(0L, (end[2] as WideLiteralInstruction).wideLiteral)
        assertEquals(listOf("fadeInLevel", "fadeOutLevel", "COMPLETED", "fadePhase"),
            end.mapNotNull { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name })
    }
}
