package app.ffejhog.patches.bluesky

import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Tests the byte-level transform of [withAdultContentLabelsIgnored] without needing the real
 * app bundle.
 */
class BypassAdultContentPatchTest {

    private val matchAt = 64

    private fun bundle(
        adultContentSid: Int = 0xe544,
        hideSid: Int = 0x82f8,
        jumpOffset: Int = 0x71,
        ignoreLoad: ByteArray = byteArrayOf(0x90.toByte(), 0x0d, 0x46, 0x83.toByte()),
    ): ByteArray {
        val body = ByteArray(0x200) { 0x01 }
        val pattern = byteArrayOf(
            0x45, 0x0d, 0x0d, 0x0e,
            (adultContentSid and 0xff).toByte(), (adultContentSid ushr 8).toByte(),
            0x90.toByte(), 0x0e,
            (hideSid and 0xff).toByte(), (hideSid ushr 8).toByte(),
            0xb3.toByte(), jumpOffset.toByte(), 0x0d,
            0x94.toByte(), 0x02, 0x16, 0x04, 0x07,
        )
        pattern.copyInto(body, matchAt)
        ignoreLoad.copyInto(body, matchAt + 0x7b)
        return body + MessageDigest.getInstance("SHA-1").digest(body)
    }

    @Test
    fun `forces adult labels through the ignore path and nothing else`() {
        for (fixture in listOf(
            bundle(adultContentSid = 0xe544, hideSid = 0x82f8),
            bundle(adultContentSid = 0xe9bc.toInt() and 0xffff, hideSid = 0x84e9),
        )) {
            val patched = fixture.withAdultContentLabelsIgnored()

            assertEquals(fixture.size, patched.size, "The file size must not change.")
            val expected = byteArrayOf(
                0x96.toByte(), 0x0d,
                0x96.toByte(), 0x0d,
                0x96.toByte(), 0x0d,
                0x90.toByte(), 0x0e,
                0x46, 0x83.toByte(),
            )
            assertTrue(expected.contentEquals(patched.copyOfRange(matchAt, matchAt + expected.size)))
            // The JmpFalse and everything after it stay untouched so it jumps to 'ignore'.
            assertTrue(
                fixture.copyOfRange(matchAt + 10, fixture.size - 20)
                    .contentEquals(patched.copyOfRange(matchAt + 10, patched.size - 20)),
            )

            val changed = fixture.indices.filter { fixture[it] != patched[it] }
            assertTrue(
                changed.all {
                    (it in matchAt until matchAt + 10) || it >= fixture.size - 20
                },
                "Only the lookup/hide instructions and footer may change, but got $changed",
            )
        }
    }

    @Test
    fun `recomputes the sha1 footer`() {
        val patched = bundle().withAdultContentLabelsIgnored()
        val sha1 = MessageDigest.getInstance("SHA-1")
        sha1.update(patched, 0, patched.size - 20)
        val expected: ByteArray = sha1.digest()
        val actual: ByteArray = patched.takeLast(20).toByteArray()
        assertTrue(expected.contentEquals(actual), "The footer must be a valid SHA-1.")
    }

    @Test
    fun `fails when applied to already patched bytes instead of corrupting them`() {
        val patched = bundle().withAdultContentLabelsIgnored()
        assertFailsWith<IllegalStateException> { patched.withAdultContentLabelsIgnored() }
    }

    @Test
    fun `fails when the pattern is missing`() {
        val noGate = ByteArray(0x200) { 0x01 } + ByteArray(20)
        val error = assertFailsWith<IllegalStateException> { noGate.withAdultContentLabelsIgnored() }
        assertTrue(error.message!!.contains("found 0 matches"))
    }

    @Test
    fun `fails when the pattern is ambiguous`() {
        val first = bundle()
        val body = ByteArray(0x400) { 0x01 }
        // Copy two copies of the body pattern (without their footers).
        first.copyOfRange(0, 0x180).copyInto(body, 0)
        first.copyOfRange(0, 0x180).copyInto(body, 0x180)
        val ambiguous = body + MessageDigest.getInstance("SHA-1").digest(body)
        val error = assertFailsWith<IllegalStateException> { ambiguous.withAdultContentLabelsIgnored() }
        assertTrue(error.message!!.contains("found 2 matches"))
    }

    @Test
    fun `fails when the branch does not land on the ignore comparison`() {
        val error = assertFailsWith<IllegalStateException> {
            bundle(jumpOffset = 0x70).withAdultContentLabelsIgnored()
        }
        assertTrue(error.message!!.contains("Unexpected JmpFalse offset"))
    }

    @Test
    fun `fails on a file too small to hold a footer`() {
        assertFailsWith<IllegalStateException> { ByteArray(10).withAdultContentLabelsIgnored() }
    }
}
