package app.template.patches.hutch

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Re-anchor and fail-closed tests for the Hutch 5.0.0 App Check kill-switch
 * patch. The two anchors target the JS `constants.DISABLE_APP_CHECK` reads:
 *
 *  1. API-client module initializer (Hermes function #1195, file offset
 *     0x2dd52a, `GetById` at bytecode 0x141, file offset 0x2dd66b).
 *  2. App startup `useEffect` closure (Hermes function #16009, file offset
 *     0x515968, `GetById` at bytecode 0x1b, file offset 0x515983).
 *
 * Both reads are 6-byte `GetById` instructions; the replacement is three
 * `LoadConstTrue` instructions (2 bytes each), which preserves every offset
 * and length in the Hermes bundle.
 */
class HutchAppCheckPatchTest {

    private fun wildcardSamples(anchor: HutchHermesAnchor): ByteArray {
        val bytes = ByteArray(anchor.pattern.size)
        for (i in anchor.pattern.indices) {
            val p = anchor.pattern[i]
            bytes[i] = if (p == HUTCH_HERMES_WILDCARD) 0x7A.toByte() else p.toByte()
        }
        return bytes
    }

    @Test
    fun `app check anchors pin the two DISABLE_APP_CHECK reads`() {
        val api = HUTCH_HERMES_ANCHORS.single { it.label == "API client DISABLE_APP_CHECK constant" }
        assertEquals(
            listOf(
                0x5e, 0x0a, 0x08, 0x0b,
                0x6e, 0x0a, 0x09, 0x00, 0x0a,
                0x44, 0x0a, 0x0a, 0x04, HUTCH_HERMES_WILDCARD,
                0x45, 0x0a, 0x0a, 0x07, HUTCH_HERMES_WILDCARD, HUTCH_HERMES_WILDCARD,
                0x37, 0x04, 0x0c, 0x0a,
            ),
            api.pattern,
        )
        assertEquals(14, api.targetOffset)
        assertEquals(listOf(0x95, 0x0a, 0x95, 0x0a, 0x95, 0x0a), api.replacement)

        val startup = HUTCH_HERMES_ANCHORS.single { it.label == "App startup verifyAppCheck gate" }
        assertEquals(
            listOf(
                0x93, 0x00,
                0x6e, 0x01, 0x03, 0x00, 0x01,
                0x44, 0x01, 0x01, 0x00, HUTCH_HERMES_WILDCARD,
                0x45, 0x01, 0x01, 0x01, HUTCH_HERMES_WILDCARD, HUTCH_HERMES_WILDCARD,
                0xb0, 0x3d, 0x01,
            ),
            startup.pattern,
        )
        assertEquals(12, startup.targetOffset)
        assertEquals(listOf(0x95, 0x01, 0x95, 0x01, 0x95, 0x01), startup.replacement)
    }

    @Test
    fun `replacement is three LoadConstTrue instructions for the anchor register`() {
        // Opcode 0x95 is LoadConstTrue in Hermes bytecode v98; each instruction
        // is 2 bytes (opcode + Reg8). The two anchors read into r10 and r1.
        for (anchor in HUTCH_HERMES_ANCHORS) {
            assertEquals("replacement must fill the 6-byte GetById", 6, anchor.replacement.size)
            for (i in 0 until 3) {
                assertEquals(0x95, anchor.replacement[i * 2])
            }
            val reg = anchor.replacement[1]
            assertEquals(reg, anchor.replacement[3])
            assertEquals(reg, anchor.replacement[5])
        }
    }

    @Test
    fun `anchor matches a synthetic bundle with wildcarded string ids and patches in place`() {
        for (anchor in HUTCH_HERMES_ANCHORS) {
            val pattern = wildcardSamples(anchor)
            val bundle = ByteArray(4) + pattern + ByteArray(4) { 0x55.toByte() }
            val offset = applyHutchHermesAnchor(bundle, anchor)
            assertEquals(4 + anchor.targetOffset, offset)
            assertArrayEquals(
                anchor.replacement.map { it.toByte() }.toByteArray(),
                bundle.copyOfRange(offset, offset + anchor.replacement.size),
            )
            // Surrounding bytes must be untouched.
            assertArrayEquals(pattern.copyOfRange(0, anchor.targetOffset), bundle.copyOfRange(4, 4 + anchor.targetOffset))
            val after = 4 + anchor.targetOffset + anchor.replacement.size
            assertArrayEquals(
                pattern.copyOfRange(anchor.targetOffset + anchor.replacement.size, pattern.size),
                bundle.copyOfRange(after, after + pattern.size - anchor.targetOffset - anchor.replacement.size),
            )
        }
    }

    @Test
    fun `missing anchor fails closed`() {
        for (anchor in HUTCH_HERMES_ANCHORS) {
            val bundle = ByteArray(128) { 0x11.toByte() }
            val error = assertThrows(PatchException::class.java) {
                applyHutchHermesAnchor(bundle, anchor)
            }
            assertTrue(error.message!!.contains("Hermes bytecode anchor not found"))
            assertTrue(error.message!!.contains(anchor.label))
        }
    }

    @Test
    fun `ambiguous anchor fails closed without editing`() {
        for (anchor in HUTCH_HERMES_ANCHORS) {
            val pattern = wildcardSamples(anchor)
            val bundle = pattern + ByteArray(5) { 0x55.toByte() } + pattern
            val before = bundle.copyOf()
            val error = assertThrows(PatchException::class.java) {
                applyHutchHermesAnchor(bundle, anchor)
            }
            assertTrue(error.message!!.contains("matched 2 times"))
            assertArrayEquals(before, bundle)
        }
    }

    @Test
    fun `already patched bundle no longer matches and fails closed`() {
        for (anchor in HUTCH_HERMES_ANCHORS) {
            val bundle = wildcardSamples(anchor)
            applyHutchHermesAnchor(bundle, anchor)
            val error = assertThrows(PatchException::class.java) {
                applyHutchHermesAnchor(bundle, anchor)
            }
            assertTrue(error.message!!.contains("not found"))
        }
    }
}
