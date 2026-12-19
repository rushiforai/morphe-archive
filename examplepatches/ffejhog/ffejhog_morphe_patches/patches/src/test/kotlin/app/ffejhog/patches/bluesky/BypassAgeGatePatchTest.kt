package app.ffejhog.patches.bluesky

import java.io.ByteArrayInputStream
import java.security.MessageDigest
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests the byte-level transform of [withAgeGateBypassed] without needing the real app bundle.
 *
 * The two real gate sequences known from Bluesky 1.137.0 and 1.139.1 are reproduced as fixtures:
 * the two `GetById` operand tails plus the `JStrictEqual` that jumps to the age gate screen,
 * surrounded by unrelated bytes.
 */
class BypassAgeGatePatchTest {

    // 1.137.0: GetById operand tails + JStrictEqual 0x3b r18 r12.
    private val gatePattern1137 = byteArrayOf(
        0x78, 0x8d.toByte(), 0x45, 0x0c,
        0x0c, 0x1a, 0x7b, 0xd0.toByte(),
        0xd4.toByte(), 0x3b, 0x12, 0x0c,
    )

    // 1.139.1: different string ids and compared register, same branch shape.
    private val gatePattern1139 = byteArrayOf(
        0xa3.toByte(), 0x8b.toByte(), 0x45, 0x0c,
        0x0c, 0x1b, 0xae.toByte(), 0xcf.toByte(),
        0xd4.toByte(), 0x3b, 0x11, 0x0c,
    )

    /**
     * A fake bytecode file: filler, the gate sequence, more filler, then a valid SHA-1 footer.
     */
    private fun bundle(
        gatePattern: ByteArray = gatePattern1137,
        fillerBefore: Int = 64,
        fillerAfter: Int = 64,
    ): ByteArray {
        val body = ByteArray(fillerBefore).map { (it % 251).toByte() }.toByteArray() +
            gatePattern +
            ByteArray(fillerAfter).map { ((it + 7) % 251).toByte() }.toByteArray()
        return body + MessageDigest.getInstance("SHA-1").digest(body)
    }

    @Test
    fun `redirects the branch to the next instruction and nothing else`() {
        for (pattern in listOf(gatePattern1137, gatePattern1139)) {
            val original = bundle(pattern)
            val patched = original.withAgeGateBypassed()

            val instructionStart = 64 + 8
            val jumpOffset = instructionStart + 1

            assertEquals(original.size, patched.size, "The file size must not change.")
            assertEquals(0x04.toByte(), patched[jumpOffset], "The branch must fall through.")
            assertFalse(contains(patched, pattern.copyOfRange(8, 12)), "The original jump must be gone.")

            val changed = original.indices.filter { original[it] != patched[it] }
            // Only the jump offset byte changes; the 20-byte footer is recomputed too.
            assertTrue(
                changed.all { it == jumpOffset || it >= original.size - 20 },
                "Only the branch offset and the footer may change, but got $changed",
            )
        }
    }

    @Test
    fun `recomputes the sha1 footer`() {
        val patched = original().withAgeGateBypassed()
        val sha1 = MessageDigest.getInstance("SHA-1")
        sha1.update(patched, 0, patched.size - 20)
        val expected: ByteArray = sha1.digest()
        val actual: ByteArray = patched.takeLast(20).toByteArray()
        assertTrue(expected.contentEquals(actual), "The footer must be a valid SHA-1.")
    }

    @Test
    fun `fails when applied to already patched bytes instead of corrupting them`() {
        val patched = original().withAgeGateBypassed()
        // The gate pattern is gone, so a second run must fail rather than corrupt the file.
        assertFailsWith<IllegalStateException> { patched.withAgeGateBypassed() }
    }

    @Test
    fun `fails when the pattern is missing`() {
        val noGate = ByteArray(200) { it.toByte() } + ByteArray(20)
        val error = assertFailsWith<IllegalStateException> { noGate.withAgeGateBypassed() }
        assertTrue(error.message!!.contains("found 0 matches"))
    }

    @Test
    fun `fails when the pattern is ambiguous`() {
        val body = ByteArray(32) + gatePattern1137 + ByteArray(32) + gatePattern1137 + ByteArray(32)
        val ambiguous = body + MessageDigest.getInstance("SHA-1").digest(body)
        val error = assertFailsWith<IllegalStateException> { ambiguous.withAgeGateBypassed() }
        assertTrue(error.message!!.contains("found 2 matches"))
    }

    @Test
    fun `fails on a file too small to hold a footer`() {
        assertFailsWith<IllegalStateException> { ByteArray(10).withAgeGateBypassed() }
    }

    @Test
    fun `disables expo updates in the manifest`() {
        val document = parse(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <meta-data android:name="expo.modules.updates.ENABLED" android:value="true"/>
                    <meta-data android:name="expo.modules.updates.EXPO_UPDATE_URL" android:value="https://updates.bsky.app/manifest"/>
                </application>
            </manifest>
            """.trimIndent(),
        )

        document.disableExpoUpdates()

        val metaData = document.getElementsByTagName("meta-data")
        assertEquals("false", (metaData.item(0) as org.w3c.dom.Element).getAttribute("android:value"))
        assertEquals(
            "https://updates.bsky.app/manifest",
            (metaData.item(1) as org.w3c.dom.Element).getAttribute("android:value"),
        )
    }

    @Test
    fun `fails when the expo updates flag is missing`() {
        val document = parse("<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\"/>")
        assertFailsWith<IllegalStateException> { document.disableExpoUpdates() }
    }

    private fun original() = bundle()

    private fun parse(xml: String) =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray()))

    private fun contains(haystack: ByteArray, needle: ByteArray): Boolean =
        (0..haystack.size - needle.size).any { start ->
            needle.indices.all { haystack[start + it] == needle[it] }
        }
}
