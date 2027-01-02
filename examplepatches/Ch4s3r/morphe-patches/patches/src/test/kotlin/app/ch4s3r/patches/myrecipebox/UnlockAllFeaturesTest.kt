package app.ch4s3r.patches.myrecipebox

import com.android.tools.smali.dexlib2.Opcode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UnlockAllFeaturesTest {
    @Test
    fun `selects the static void (String, boolean) premium state setter`() {
        assertTrue(isPremiumStateSetter(listOf("Ljava/lang/String;", "Z")))
    }

    @Test
    fun `ignores other holder methods`() {
        assertFalse(isPremiumStateSetter(emptyList()))
        assertFalse(isPremiumStateSetter(listOf("Z")))
        assertFalse(isPremiumStateSetter(listOf("Ljava/lang/String;", "Ljava/lang/String;")))
        assertFalse(isPremiumStateSetter(listOf("Ljava/lang/String;", "I")))
        assertFalse(isPremiumStateSetter(listOf("Ljava/lang/String;", "Z", "J")))
    }

    @Test
    fun `parses the type out of a field reference`() {
        assertEquals(
            "Lkotlinx/coroutines/flow/StateFlowImpl;",
            fieldTypeOf("Lfr/recettetek/MyApplication;->s:Lkotlinx/coroutines/flow/StateFlowImpl;"),
        )
    }

    @Test
    fun `finds the const feeding the first literal-seeded StateFlow in clinit`() {
        val instructions = listOf(
            ScannedInstruction(Opcode.NEW_INSTANCE, 0, "Lfr/recettetek/MyApplication\$a;"),
            ScannedInstruction(Opcode.INVOKE_DIRECT_RANGE, 0, null),
            ScannedInstruction(Opcode.MOVE_RESULT_OBJECT, 0, null),
            ScannedInstruction(Opcode.SPUT_OBJECT, 0, "Lfr/recettetek/MyApplication;->p:Lfr/recettetek/MyApplication\$a;"),
            ScannedInstruction(Opcode.CONST_4, 1, null),
            ScannedInstruction(Opcode.INVOKE_STATIC_RANGE, 1, null),
            ScannedInstruction(Opcode.MOVE_RESULT_OBJECT, 1, null),
            ScannedInstruction(Opcode.SPUT_OBJECT, 1, "Lfr/recettetek/MyApplication;->s:Lkotlinx/coroutines/flow/StateFlowImpl;"),
            ScannedInstruction(Opcode.SGET_OBJECT, 1, "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"),
            ScannedInstruction(Opcode.INVOKE_STATIC_RANGE, 1, null),
            ScannedInstruction(Opcode.MOVE_RESULT_OBJECT, 1, null),
            ScannedInstruction(Opcode.SPUT_OBJECT, 1, "Lfr/recettetek/MyApplication;->u:Lkotlinx/coroutines/flow/StateFlowImpl;"),
        )
        assertEquals(4, findPremiumInitialStateConstIndex(instructions))
    }

    @Test
    fun `skips a StateFlow seeded from an object instead of a literal`() {
        val instructions = listOf(
            ScannedInstruction(Opcode.SGET_OBJECT, 1, "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"),
            ScannedInstruction(Opcode.INVOKE_STATIC_RANGE, 1, null),
            ScannedInstruction(Opcode.MOVE_RESULT_OBJECT, 1, null),
            ScannedInstruction(Opcode.SPUT_OBJECT, 1, "Lfr/recettetek/MyApplication;->s:Lkotlinx/coroutines/flow/StateFlowImpl;"),
        )
        assertNull(findPremiumInitialStateConstIndex(instructions))
    }

    @Test
    fun `ignores StateFlow fields of other classes`() {
        val instructions = listOf(
            ScannedInstruction(Opcode.CONST_4, 1, null),
            ScannedInstruction(Opcode.INVOKE_STATIC_RANGE, 1, null),
            ScannedInstruction(Opcode.MOVE_RESULT_OBJECT, 1, null),
            ScannedInstruction(
                Opcode.SPUT_OBJECT,
                1,
                "Lfr/recettetek/Other;->flag:Lkotlinx/coroutines/flow/StateFlowImpl;",
            ),
        )
        assertNull(findPremiumInitialStateConstIndex(instructions))
    }

    @Test
    fun `ignores a broken shape before the StateFlow store`() {
        val instructions = listOf(
            ScannedInstruction(Opcode.CONST_4, 1, null),
            ScannedInstruction(Opcode.MOVE_OBJECT, 1, null),
            ScannedInstruction(Opcode.MOVE_RESULT_OBJECT, 1, null),
            ScannedInstruction(Opcode.SPUT_OBJECT, 1, "Lfr/recettetek/MyApplication;->s:Lkotlinx/coroutines/flow/StateFlowImpl;"),
        )
        assertNull(findPremiumInitialStateConstIndex(instructions))
    }
}