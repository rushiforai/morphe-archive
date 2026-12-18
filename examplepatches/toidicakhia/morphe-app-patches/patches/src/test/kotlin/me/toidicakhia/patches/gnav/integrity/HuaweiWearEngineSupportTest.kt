package me.toidicakhia.patches.gnav.integrity

import me.toidicakhia.patches.gnav.*
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.junit.jupiter.api.Test
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class HuaweiWearEngineSupportTest {
    @Test
    fun `uppercase SHA-256 constant matches release digest in uppercase hex`() {
        assertEquals(64, GNAV_SIGNATURE_SHA256_UPPER.length)
        assertTrue(GNAV_SIGNATURE_SHA256_UPPER.matches(Regex("^[0-9A-F]{64}$")))
        assertEquals(
            GNAV_SIGNATURE_SHA256.uppercase(Locale.ROOT),
            GNAV_SIGNATURE_SHA256_UPPER,
        )
        assertEquals("com.huawei.health", HUAWEI_HEALTH_PACKAGE_NAME)
    }

    @Test
    fun `patchHuaweiWearEngineFingerprint guards GNav package null-safely and preserves original body`() {
        val method = buildFingerprintHelperMethod(registerCount = 7)

        assertTrue(patchHuaweiWearEngineFingerprint(method))

        val insns = method.implementation!!.instructions
        assertEquals(Opcode.CONST_STRING, insns[0].opcode)
        assertEquals(0, (insns[0] as OneRegisterInstruction).registerA)
        assertEquals(
            GNAV_PACKAGE_NAME,
            ((insns[0] as ReferenceInstruction).reference as StringReference).string,
        )

        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[1].opcode)
        val moveInsn = insns[1] as TwoRegisterInstruction
        assertEquals(1, moveInsn.registerA)
        assertEquals(6, moveInsn.registerB) // p1 in 7-register static 2-arg method

        assertEquals(Opcode.INVOKE_VIRTUAL, insns[2].opcode)
        val equalsInsn = insns[2] as FiveRegisterInstruction
        assertEquals(0, equalsInsn.registerC)
        assertEquals(1, equalsInsn.registerD)
        val equalsRef = (insns[2] as ReferenceInstruction).reference as MethodReference
        assertEquals("Ljava/lang/String;", equalsRef.definingClass)
        assertEquals("equals", equalsRef.name)
        assertEquals(listOf("Ljava/lang/Object;"), equalsRef.parameterTypes.map { it.toString() })
        assertEquals("Z", equalsRef.returnType)

        assertEquals(Opcode.MOVE_RESULT, insns[3].opcode)
        assertEquals(0, (insns[3] as OneRegisterInstruction).registerA)

        assertEquals(Opcode.IF_EQZ, insns[4].opcode)
        assertEquals(0, (insns[4] as OneRegisterInstruction).registerA)
        val branchTargetOffset = codeOffsetAt(insns, 4) + (insns[4] as OffsetInstruction).codeOffset

        assertEquals(Opcode.CONST_STRING, insns[5].opcode)
        assertEquals(0, (insns[5] as OneRegisterInstruction).registerA)
        assertEquals(
            GNAV_SIGNATURE_SHA256_UPPER,
            ((insns[5] as ReferenceInstruction).reference as StringReference).string,
        )

        assertEquals(Opcode.RETURN_OBJECT, insns[6].opcode)
        assertEquals(0, (insns[6] as OneRegisterInstruction).registerA)

        assertEquals(Opcode.NOP, insns[7].opcode)
        assertEquals(branchTargetOffset, codeOffsetAt(insns, 7))

        // Original body must remain intact right after the fallthrough label.
        assertEquals(Opcode.CONST_STRING, insns[8].opcode)
        assertEquals(
            "ORIGINAL_FP",
            ((insns[8] as ReferenceInstruction).reference as StringReference).string,
        )
        assertEquals(Opcode.RETURN_OBJECT, insns[9].opcode)
    }

    @Test
    fun `patchHuaweiWearEngineFingerprint supports high parameter register index p1 ge 16`() {
        val method = buildFingerprintHelperMethod(registerCount = 20)

        assertTrue(patchHuaweiWearEngineFingerprint(method))

        val insns = method.implementation!!.instructions
        assertEquals(Opcode.MOVE_OBJECT_FROM16, insns[1].opcode)
        val moveInsn = insns[1] as TwoRegisterInstruction
        assertEquals(1, moveInsn.registerA)
        assertEquals(19, moveInsn.registerB) // p1 in 20-register static 2-arg method
    }

    @Test
    fun `patchHuaweiWearEngineFingerprint rejects non-static, wrong signature, and insufficient registers`() {
        assertFailsWith<PatchException> {
            patchHuaweiWearEngineFingerprint(
                buildFingerprintHelperMethod(
                    registerCount = 7,
                    accessFlags = AccessFlags.PUBLIC.value,
                ),
            )
        }
        assertFailsWith<PatchException> {
            patchHuaweiWearEngineFingerprint(
                buildFingerprintHelperMethod(
                    registerCount = 7,
                    parameterTypes = listOf("Landroid/content/Context;"),
                ),
            )
        }
        assertFailsWith<PatchException> {
            patchHuaweiWearEngineFingerprint(
                buildFingerprintHelperMethod(
                    registerCount = 7,
                    parameterTypes = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
                ),
            )
        }
        assertFailsWith<PatchException> {
            patchHuaweiWearEngineFingerprint(
                buildFingerprintHelperMethod(
                    registerCount = 7,
                    returnType = "V",
                ),
            )
        }
        assertFailsWith<PatchException> {
            patchHuaweiWearEngineFingerprint(
                buildFingerprintHelperMethod(registerCount = 3),
            )
        }
    }

    private fun buildFingerprintHelperMethod(
        registerCount: Int,
        accessFlags: Int = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        parameterTypes: List<String> = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
        returnType: String = "Ljava/lang/String;",
    ): MutableMethod = MutableMethod(
        ImmutableMethod(
            "Lcom/huawei/wearengine/utils/b;",
            "a",
            parameterTypes.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            accessFlags,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                registerCount,
                listOf(
                    ImmutableInstruction21c(
                        Opcode.CONST_STRING,
                        0,
                        ImmutableStringReference("ORIGINAL_FP"),
                    ),
                    ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
                emptyList(),
                emptyList(),
            ),
        ),
    )

    private fun codeOffsetAt(insns: List<Instruction>, targetIdx: Int): Int {
        var offset = 0
        for (i in 0 until targetIdx) {
            offset += insns[i].codeUnits
        }
        return offset
    }
}
