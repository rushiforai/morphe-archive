package me.toidicakhia.patches.azota

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AllowScreenshotsPatchTest {
    @Test
    fun `patch metadata targets Azota Student 9_7_3 and 9_7_2`() {
        assertEquals("Allow screenshots", allowScreenshotsPatch.name)
        assertFalse(allowScreenshotsPatch.default)

        val compat = assertNotNull(allowScreenshotsPatch.compatibility)
            .single { it.packageName == AzotaConstants.PACKAGE_NAME }
        assertTrue(compat.targets.any { it.version == "9.7.3" })
        assertTrue(compat.targets.any { it.version == "9.7.2" })
        assertTrue(azotaSettingsInitPatch in allowScreenshotsPatch.dependencies)
        assertTrue(azotaPairIpBypassPatch in allowScreenshotsPatch.dependencies)
        assertTrue(allowScreenshotsPatch.dependencies.none { it.name == "Patches settings" })
    }

    @Test
    fun `injectScreenshotOffHook records onSecureRequested true before check and restores it after screenshotOn delegation`() {
        val method = ImmutableMethod(
            "LTestPlugin;",
            "disableSecure",
            emptyList(),
            "Z",
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(
                2,
                listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                null,
                null,
            ),
        ).toMutable()

        injectScreenshotOffHook(method, "LTestPlugin;", "enableSecure")

        val insns = method.implementation!!.instructions
        assertEquals(Opcode.CONST_4, insns[0].opcode)
        assertEquals(1, (insns[0] as NarrowLiteralInstruction).narrowLiteral)
        val firstSecureRef = (insns[1] as ReferenceInstruction).reference as MethodReference
        assertEquals("Lme/toidicakhia/extension/azota/AzotaScreenshotController;", firstSecureRef.definingClass)
        assertEquals("onSecureRequested", firstSecureRef.name)
        assertEquals(listOf("Z"), firstSecureRef.parameterTypes.map { it.toString() })

        val bypassRef = (insns[2] as ReferenceInstruction).reference as MethodReference
        assertEquals("Lme/toidicakhia/extension/azota/AzotaSettings;", bypassRef.definingClass)
        assertEquals("isBypassFlagSecureActive", bypassRef.name)
        assertEquals(Opcode.MOVE_RESULT, insns[3].opcode)
        assertEquals(Opcode.IF_EQZ, insns[4].opcode)

        val delegateRef = (insns[5] as ReferenceInstruction).reference as MethodReference
        assertEquals("LTestPlugin;", delegateRef.definingClass)
        assertEquals("enableSecure", delegateRef.name)
        assertEquals("Z", delegateRef.returnType)

        assertEquals(Opcode.CONST_4, insns[6].opcode)
        assertEquals(1, (insns[6] as NarrowLiteralInstruction).narrowLiteral)
        val secondSecureRef = (insns[7] as ReferenceInstruction).reference as MethodReference
        assertEquals("Lme/toidicakhia/extension/azota/AzotaScreenshotController;", secondSecureRef.definingClass)
        assertEquals("onSecureRequested", secondSecureRef.name)
        assertEquals(listOf("Z"), secondSecureRef.parameterTypes.map { it.toString() })

        assertEquals(Opcode.RETURN, insns[8].opcode)
        assertEquals(Opcode.NOP, insns[9].opcode)

        var address = 0
        val addressOf = insns.associateWith { insn ->
            val current = address
            address += insn.codeUnits
            current
        }
        val insnByAddress = addressOf.entries.associate { (insn, addr) -> addr to insn }
        val branchTarget = insnByAddress[addressOf.getValue(insns[4]) + (insns[4] as OffsetInstruction).codeOffset]
        assertTrue(branchTarget === insns[9], "disabled branch must jump to nop before original body")
    }

    @Test
    fun `injectRegisterCallbacksHook gates early return with isSuppressCaptureCallbacksActive`() {
        val method = ImmutableMethod(
            "LTestPlugin;",
            "registerCallbacks",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(
                2,
                listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                null,
                null,
            ),
        ).toMutable()

        injectRegisterCallbacksHook(method)

        val insns = method.implementation!!.instructions
        assertEquals(6, insns.size)
        val gateRef = (insns[0] as ReferenceInstruction).reference as MethodReference
        assertEquals("Lme/toidicakhia/extension/azota/AzotaSettings;", gateRef.definingClass)
        assertEquals("isSuppressCaptureCallbacksActive", gateRef.name)
        assertEquals(Opcode.MOVE_RESULT, insns[1].opcode)
        assertEquals(Opcode.IF_EQZ, insns[2].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[3].opcode)
        assertEquals(Opcode.NOP, insns[4].opcode)
        assertEquals(Opcode.RETURN_VOID, insns[5].opcode)

        var address = 0
        val addressOf = insns.associateWith { insn ->
            val current = address
            address += insn.codeUnits
            current
        }
        val insnByAddress = addressOf.entries.associate { (insn, addr) -> addr to insn }
        val branchTarget = insnByAddress[addressOf.getValue(insns[2]) + (insns[2] as OffsetInstruction).codeOffset]
        assertTrue(branchTarget === insns[4], "disabled branch must fall through to nop before original body")
    }
}
