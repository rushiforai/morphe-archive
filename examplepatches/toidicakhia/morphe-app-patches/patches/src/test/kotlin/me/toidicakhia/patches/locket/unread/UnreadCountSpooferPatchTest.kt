package me.toidicakhia.patches.locket.unread

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class UnreadCountSpooferPatchTest {
    @Test fun `fingerprint requires the unread plural literal`() {
        val fingerprint = LocketUnreadBottomPillFingerprint
        val otherPlural = bottomPill(resourceId = 0x7f0f0004)
        val unreadPlural = bottomPill()
        try {
            assertNull(fingerprint.matchOrNull(otherPlural.methods.single(), otherPlural))
            val match = assertNotNull(fingerprint.matchOrNull(unreadPlural.methods.single(), unreadPlural))
            assertEquals(3, match.instructionMatches.single().index)
        } finally {
            fingerprint.clearMatch()
        }
    }

    @Test fun `hook changes only the high count parameter before stock rendering`() {
        val fixture = bottomPill().toMutable()
        val method = fixture.methods.single()
        val stock = method.instructions.toList()
        hookUnreadCount(method)
        assertEquals(stock, method.instructions.drop(3))

        val opcodes = Opcodes.forApi(27)
        val store = MemoryDataStore().apply {
            DexPool(opcodes).apply { internClass(fixture) }.writeTo(this)
        }
        val implementation = DexBackedDexFile.fromInputStream(opcodes, store.readAt(0))
            .classes.single().methods.single().implementation!!
        assertEquals(38, implementation.registerCount)
        val code = implementation.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC, code[0].opcode)
        assertEquals("Lme/toidicakhia/extension/locket/unread/LocketUnreadSettings;->markApplied()V",
            (code[0] as ReferenceInstruction).reference.toString())
        assertEquals(Opcode.INVOKE_STATIC_RANGE, code[1].opcode)
        val call = code[1] as RegisterRangeInstruction
        assertEquals(1, call.registerCount)
        assertEquals(34, call.startRegister)
        assertEquals("Lme/toidicakhia/extension/locket/unread/LocketUnreadSettings;->spoofCount(I)I",
            (code[1] as ReferenceInstruction).reference.toString())
        assertEquals(Opcode.MOVE_RESULT, code[2].opcode)
        assertEquals(call.startRegister, (code[2] as OneRegisterInstruction).registerA)
        assertEquals(call.startRegister, (code[3] as TwoRegisterInstruction).registerB)
    }

    @Test fun `unread patch is opt in for Locket 2_6_2`() {
        assertFalse(locketUnreadCountSpoofPatch.default)
        assertEquals(setOf("2.6.2"), locketUnreadCountSpoofPatch.compatibility.orEmpty()
            .flatMap { it.targets.orEmpty() }.mapNotNull { it.version }.toSet())
    }

    private fun bottomPill(resourceId: Int = 0x7f0f0003): ImmutableClassDef {
        val plural = ImmutableMethodReference("Lpf7;", "O",
            listOf("I", "I", "[Ljava/lang/Object;", "Lso6;"), "Ljava/lang/String;")
        val method = ImmutableMethod("Ldu7;", "b",
            listOf("I", "I", "Lso6;", "La5a;").map { ImmutableMethodParameter(it, emptySet(), null) },
            "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
            null, null, ImmutableMethodImplementation(38, listOf(
                // The native count is p0 = v34, beyond a non-range invoke's register field.
                ImmutableInstruction22x(Opcode.MOVE_FROM16, 0, 34),
                ImmutableInstruction21t(Opcode.IF_GTZ, 0, 3),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
                ImmutableInstruction31i(Opcode.CONST, 1, resourceId),
                ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
                ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 3, 36),
                ImmutableInstruction35c(Opcode.INVOKE_STATIC, 4, 1, 0, 2, 3, 0, plural),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ), emptyList(), emptyList()))
        return ImmutableClassDef("Ldu7;", AccessFlags.PUBLIC.value, "Ljava/lang/Object;", emptyList(),
            null, emptySet(), emptyList(), listOf(method))
    }
}
