package app.template.patches.shared.cert

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest
import java.util.Base64

class CertificateStateTest {

    private fun hex(algorithm: String, bytes: ByteArray) =
        MessageDigest.getInstance(algorithm).digest(bytes)
            .joinToString("") { "%02X".format(it) }

    @Test
    fun `reset clears certificate state populated by a previous run`() {
        seedCert(Base64.getEncoder().encodeToString("synthetic-certificate".toByteArray()))
        assertNotNull(autoSha1)
        assertNotNull(autoSha256)
        assertNotNull(autoBase64Der)

        resetCertificateState()

        assertNull(autoSha1)
        assertNull(autoSha256)
        assertNull(autoBase64Der)
    }

    @Test
    fun `manual Base64 certificate overrides auto extraction and derives both digests`() {
        try {
            resetCertificateState()
            populateFromEncoded("auto-cert".toByteArray(), "input-apk-signing-block")
            val manual = "manual-cert".toByteArray()
            val expectedSha1 = hex("SHA-1", manual)
            val expectedSha256 = hex("SHA-256", manual)
            val base64 = Base64.getEncoder().encodeToString(manual)

            assertTrue(applyManualCertificate(expectedSha1.lowercase(), expectedSha256.lowercase(), base64))
            assertEquals(expectedSha1, autoSha1)
            assertEquals(expectedSha256, autoSha256)
            assertEquals(base64, autoBase64Der)
        } finally {
            resetCertificateState()
        }
    }

    @Test
    fun `manual values are applied before and do not depend on auto extraction`() {
        try {
            resetCertificateState()
            assertTrue(applyManualCertificate("a".repeat(40), null, null))
            assertEquals("A".repeat(40), autoSha1)
            assertNull(autoSha256)
            assertNull(autoBase64Der)
        } finally {
            resetCertificateState()
        }
    }

    @Test
    fun `blank manual options leave state intact and return false`() {
        try {
            resetCertificateState()
            populateFromEncoded("auto-cert".toByteArray(), "input-apk-signing-block")
            val original = autoSha1
            assertFalse(applyManualCertificate("   ", "", null))
            assertEquals(original, autoSha1)
            assertNotNull(autoBase64Der)
        } finally {
            resetCertificateState()
        }
    }

    @Test
    fun `manual hash mismatch and invalid Base64 fail closed without changing state`() {
        try {
            resetCertificateState()
            populateFromEncoded("auto-cert".toByteArray(), "input-apk-signing-block")
            val original = autoSha1
            val base64 = Base64.getEncoder().encodeToString("manual-cert".toByteArray())

            assertThrows(PatchException::class.java) {
                applyManualCertificate("b".repeat(40), null, base64)
            }
            assertThrows(PatchException::class.java) {
                applyManualCertificate(null, null, "not base64!")
            }
            assertThrows(PatchException::class.java) {
                applyManualCertificate(null, "c".repeat(64), null)
            }
            assertEquals(original, autoSha1)
        } finally {
            resetCertificateState()
        }
    }
}
