// patches/src/test/kotlin/app/zaxor/patches/locket/LocketAudit126RegressionTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Regression suite for Deep 126-Patch Audit fixes

package app.zaxor.patches.locket

import app.zaxor.patches.locket.shared.hermes.HbcDecoder
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HbcRelocator
import app.zaxor.patches.locket.shared.HbcTestFixtures
import app.zaxor.patches.locket.shared.SyntheticFunction
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocketAudit126RegressionTest {

    @Test
    fun `HbcDecoder treats Throw 0x5f as terminating, DirectEval 0x5e as fallthrough, and SwitchImm 0x85 conservatively`() {
        // DirectEval (0x5e, len=4: op, dst, src, isStrict) falls through to Ret r3 -> r3 IS read!
        val directEvalCode = byteArrayOf(
            0x5e, 0x01, 0x02, 0x00, // DirectEval r1, r2, 0
            HbcOpcodes.OP_RET, 0x03, // Ret r3
        )
        assertTrue(
            HbcDecoder.canReadBeforeWrite(directEvalCode, listOf(0), targetReg = 3),
            "DirectEval (0x5e) does not terminate control flow; subsequent read of r3 must be live.",
        )

        // Throw (0x5f, len=2: op, r2) terminates control flow -> dead Ret r3 after Throw is unreachable!
        val throwCode = byteArrayOf(
            0x5f, 0x02, // Throw r2
            HbcOpcodes.OP_RET, 0x03, // Dead Ret r3
        )
        assertFalse(
            HbcDecoder.canReadBeforeWrite(throwCode, listOf(0), targetReg = 3),
            "Throw (0x5f) terminates control flow; dead read after Throw must not be live.",
        )
        assertTrue(
            HbcDecoder.canReadBeforeWrite(throwCode, listOf(0), targetReg = 2),
            "Throw (0x5f) reads its exception register r2.",
        )

        // SwitchImm (0x85, len=10) jump table is not decoded -> conservatively mark arbitrary reg live.
        val switchCode = byteArrayOf(
            0x85.toByte(), 0x00, 0, 0, 0, 0, 0, 0, 0, 0,
            HbcOpcodes.OP_RET, 0x00,
        )
        assertTrue(
            HbcDecoder.canReadBeforeWrite(switchCode, listOf(0), targetReg = 7),
            "SwitchImm (0x85) must stay conservative in liveness analysis.",
        )
    }

    @Test
    fun `HbcRelocator rejects SwitchImm 0x85 and composePcMap chains multi-insertion maps with prologue delta`() {
        val switchCode = byteArrayOf(
            0x85.toByte(), 0x00, 0, 0, 0, 0, 0, 0, 0, 0,
            HbcOpcodes.OP_RET, 0x00,
        )
        assertFailsWith<IllegalArgumentException> {
            HbcRelocator.insertAndAdjustJumpsWithMap(
                origCode = switchCode,
                insertOff = 0,
                insertedBlock = byteArrayOf(HbcOpcodes.OP_MOV, 0, 0),
                label = "testSwitch",
            )
        }

        val m1 = mapOf(0 to 0, 4 to 9, 10 to 15)
        val m2 = mapOf(0 to 5, 9 to 14, 15 to 23)
        val composed = HbcRelocator.composePcMap(m1, m2, delta = 3)
        assertEquals(mapOf(0 to 8, 4 to 17, 10 to 26), composed)
    }

    @Test
    fun `HermesPatcher fails fast when two Guard mutations collide on the same function index`() {
        val strings = listOf(
            "androidQrCodeDiscoveryTooltipsEnabled",
            "android_qr_code_config",
            "android_qr_code_discovery_tooltips_enabled",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())
        val getterBody = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, *u16(sid("android_qr_code_discovery_tooltips_enabled")),
            HbcOpcodes.OP_RET, 0,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(sid("androidQrCodeDiscoveryTooltipsEnabled"), getterBody)),
        )

        val ex = assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(
                bundle,
                listOf(
                    HermesMutation.GuardWithRNFBConfig(
                        functionName = "androidQrCodeDiscoveryTooltipsEnabled",
                        configKey = "android_qr_code_config",
                        stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                    ),
                    HermesMutation.GuardWithRNFBConfig(
                        functionName = "androidQrCodeDiscoveryTooltipsEnabled",
                        configKey = "android_qr_code_discovery_tooltips_enabled",
                        stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                    ),
                ),
            )
        }
        assertTrue(
            ex.message?.contains("Hermes Guard collision") == true,
            "Expected collision error message, got: ${ex.message}",
        )
    }
}
