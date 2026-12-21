package app.template.patches.shared

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class HermesPatchTest {

    private fun syntheticBundle(
        version: Int = 96,
        content: String = "prefix UNIQUE target suffix",
        footerOverride: ByteArray? = null,
    ): Pair<ByteArray, () -> ByteArray> {
        val header = HERMES_MAGIC + le32(version)
        val body = header + content.toByteArray(Charsets.UTF_8)
        val footer = footerOverride ?: body.sha1Digest()
        val bundle = if (version >= HERMES_SHA1_MIN_VERSION) body + footer else body
        return bundle to { body.sha1Digest() }
    }

    private fun le32(value: Int): ByteArray =
        byteArrayOf(
            (value and 0xFF).toByte(),
            ((value ushr 8) and 0xFF).toByte(),
            ((value ushr 16) and 0xFF).toByte(),
            ((value ushr 24) and 0xFF).toByte(),
        )

    private fun pair(from: String, to: String) =
        setOf(from.toByteArray() to to.toByteArray())

    @Test
    fun `unique same-length replacement rewrites content and recomputes footer`() {
        val (bundle, _) = syntheticBundle(content = "prefix OLD suffix")
        val result = transformHermesBytes(bundle, pair("OLD", "NEW"), "test")

        assertArrayEquals("prefix NEW suffix".toByteArray(), result.copyOfRange(12, result.size - 20))
        assertArrayEquals(
            result.copyOfRange(0, result.size - 20).sha1Digest(),
            result.copyOfRange(result.size - 20, result.size),
        )
        assertTrue(result.size == bundle.size)
    }

    @Test
    fun `ambiguous pattern is rejected`() {
        val (bundle, _) = syntheticBundle(content = "OLD and OLD")
        val error = assertThrows(PatchException::class.java) {
            transformHermesBytes(bundle, pair("OLD", "NEW"), "test")
        }
        assertTrue(error.message!!.contains("not unique"))
    }

    @Test
    fun `missing pattern is rejected`() {
        val (bundle, _) = syntheticBundle(content = "nothing here")
        val error = assertThrows(PatchException::class.java) {
            transformHermesBytes(bundle, pair("OLD", "NEW"), "test")
        }
        assertTrue(error.message!!.contains("not found"))
    }

    @Test
    fun `replacement size mismatch is rejected`() {
        val (bundle, _) = syntheticBundle(content = "OLD")
        val error = assertThrows(PatchException::class.java) {
            transformHermesBytes(bundle, pair("OLD", "LONGER"), "test")
        }
        assertTrue(error.message!!.contains("size mismatch"))
    }

    @Test
    fun `already patched bundle is refused`() {
        val (bundle, _) = syntheticBundle(content = "prefix NEW suffix")
        val error = assertThrows(PatchException::class.java) {
            transformHermesBytes(bundle, pair("OLD", "NEW"), "test")
        }
        assertTrue(error.message!!.contains("already contains"))
    }

    @Test
    fun `corrupt footer is rejected before editing`() {
        val (bundle, _) = syntheticBundle(footerOverride = ByteArray(20) { 0x5A })
        val error = assertThrows(PatchException::class.java) {
            transformHermesBytes(bundle, pair("OLD", "NEW"), "test")
        }
        assertTrue(error.message!!.contains("footer SHA-1 mismatch"))
    }

    @Test
    fun `unsupported Hermes version is rejected`() {
        val (bundle, _) = syntheticBundle(version = 99, content = "OLD")
        val error = assertThrows(PatchException::class.java) {
            transformHermesBytes(bundle, pair("OLD", "NEW"), "test")
        }
        assertTrue(error.message!!.contains("Unsupported Hermes bytecode version 99"))
        assertTrue(error.message!!.contains("96"))
        assertTrue(error.message!!.contains("98"))
    }

    @Test
    fun `bad magic and truncated input are rejected`() {
        val (bundle, _) = syntheticBundle(content = "OLD")
        val badMagic = bundle.copyOf().also { it[0] = 0 }
        assertThrows(PatchException::class.java) {
            transformHermesBytes(badMagic, pair("OLD", "NEW"), "test")
        }
        assertThrows(PatchException::class.java) {
            transformHermesBytes(ByteArray(4), pair("OLD", "NEW"), "test")
        }
    }

    @Test
    fun `structural mutate must actually change bytes`() {
        val (bundle, _) = syntheticBundle(content = "OLD")
        val error = assertThrows(PatchException::class.java) {
            transformHermesBytes(bundle, emptySet(), "test", mutate = { /* no-op */ })
        }
        assertTrue(error.message!!.contains("changed no bytes"))
    }

    @Test
    fun `validator receives final bytes and its failure blocks the result`() {
        val (bundle, _) = syntheticBundle(content = "OLD")
        val seen = mutableListOf<ByteArray>()
        val result = transformHermesBytes(bundle, pair("OLD", "NEW"), "test") { finalBytes ->
            seen += finalBytes.copyOf()
        }
        assertEquals(1, seen.size)
        assertArrayEquals(result, seen.single())

        val error = assertThrows(PatchException::class.java) {
            transformHermesBytes(bundle, pair("OLD", "NEW"), "test") {
                throw PatchException("embedded JS parse failed")
            }
        }
        assertTrue(error.message!!.contains("embedded JS parse failed"))
    }

    @Test
    fun `same-length replacement preserves header layout and total bundle length`() {
        // Hermes HBC also stores a precomputed 32-bit hash per identifier in its
        // identifierHashes array (see HermesPatch.kt KDoc): identifier-name edits
        // need the matching hash entry updated. Literal string-table replacement
        // preserves all offsets, lengths and the header, which this fixture asserts.
        val (bundle, _) = syntheticBundle(content = "prefix OLD suffix")
        val result = transformHermesBytes(bundle, pair("OLD", "NEW"), "test")

        assertEquals(bundle.size, result.size)
        assertArrayEquals(HERMES_MAGIC, result.copyOfRange(0, HERMES_MAGIC.size))
        assertArrayEquals(bundle.copyOfRange(8, 12), result.copyOfRange(8, 12))
        assertArrayEquals(
            "prefix NEW suffix".toByteArray(),
            result.copyOfRange(12, result.size - 20),
        )
    }
}
