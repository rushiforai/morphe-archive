package me.toidicakhia.patches.pairip

import app.morphe.patcher.patch.Patch
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PairIpUniversalPatchTest {

    @Test
    fun `universal patch has no app compatibility and is opt-in`() {
        val patch: Patch = pairIpUniversalPatch
        assertNull(patch.compatibility)
        assertFalse(patch.default == true)
        assertNotNull(patch.name)
        assertTrue(patch.name!!.contains("PairIP"))
    }

    @Test
    fun `embedded dex extraction reads a dex from an IAP program asset`() {
        val dex = javaClass.getResourceAsStream("/pairip/vm-bridge.dex")
            ?.use { it.readBytes() }
            ?: error("Missing /pairip/vm-bridge.dex test fixture")

        val asset = ByteArray(5 + 100 + dex.size + 32)
        writeIapHeader(asset, 0)
        dex.copyInto(asset, 5 + 100)

        val extracted = extractPairIpEmbeddedDexes(asset)
        assertEquals(1, extracted.size)
        assertContentEquals(dex, extracted.single())

        val bridgeClasses = extractPairIpBridgeClasses(asset)
        assertEquals(20, bridgeClasses.size)
        assertTrue(bridgeClasses.all { it.type.contains("\$c20200603") })
    }

    @Test
    fun `assets without IAP header or embedded dex yield no bridge classes`() {
        val notIap = ByteArray(512) { 0x41 }
        assertTrue(extractPairIpEmbeddedDexes(notIap).isEmpty())
        assertTrue(extractPairIpBridgeClasses(notIap).isEmpty())

        val iapWithoutDex = ByteArray(512)
        writeIapHeader(iapWithoutDex, 0)
        assertTrue(extractPairIpEmbeddedDexes(iapWithoutDex).isEmpty())
        assertTrue(extractPairIpBridgeClasses(iapWithoutDex).isEmpty())
    }

    private fun writeIapHeader(asset: ByteArray, offset: Int) {
        asset[offset] = 0
        asset[offset + 1] = 'I'.code.toByte()
        asset[offset + 2] = 'A'.code.toByte()
        asset[offset + 3] = 'P'.code.toByte()
        asset[offset + 4] = 2
    }

    @Test
    fun `bridge class names map back to the original class descriptor`() {
        assertEquals("Lcom/foo/Bar;", pairIpBridgeTargetType("Lcom/foo/Bar\$c2020060317;"))
        assertNull(pairIpBridgeTargetType("Lcom/foo/Bar;"))
        assertNull(pairIpBridgeTargetType("Lcom/foo/Bar\$c;"))
        assertNull(pairIpBridgeTargetType("Lcom/foo/Bar\$c2020060317"))
    }

    @Test
    fun `bundled vm strings exist and parse for supported packages`() {
        val tv360 = loadBundledPairIpVmStrings("com.viettel.tv360")
        assertNotNull(tv360)
        assertEquals(1553, tv360.size)
        assertTrue(
            tv360.any {
                it.type == "Lkotlinx/coroutines/QgmV/niDSjiCyfit;" &&
                    it.name == "NQSd" &&
                    it.value == " -> "
            },
            "Expected a known TV360 VM string value",
        )

        val calc991 = loadBundledPairIpVmStrings("advanced.scientific.calculator.calc991.plus")
        assertNotNull(calc991)
        assertEquals(1475, calc991.size)

        assertNull(loadBundledPairIpVmStrings("com.example.not.a.package"))
    }

    @Test
    fun `vm string parser validates rows and decodes base64`() {
        val value = "hello\ttab\nline"
        val encoded = Base64.getEncoder().encodeToString(value.toByteArray(Charsets.UTF_8))
        val parsed = parsePairIpVmStrings(
            sequenceOf("Lcom/foo/Bar;\tFIELD\t$encoded", "", "  "),
        )
        assertEquals(1, parsed.size)
        assertEquals("Lcom/foo/Bar;", parsed.single().type)
        assertEquals("FIELD", parsed.single().name)
        assertEquals(value, parsed.single().value)

        assertFailsWith<IllegalArgumentException> {
            parsePairIpVmStrings(sequenceOf("not a valid row"))
        }
    }
}
