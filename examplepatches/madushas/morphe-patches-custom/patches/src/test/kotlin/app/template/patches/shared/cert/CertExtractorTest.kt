package app.template.patches.shared.cert

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import app.template.patches.shared.gms.PHASE_AI_ORIGINAL_CERT_SHA1
import org.junit.Test

class CertExtractorTest {
    @Test
    fun `bundle with package-named base APK uses the current rotated signer`() {
        val fixture = System.getenv("DEEPSEEK_ORIGINAL_XAPK")
        assumeTrue("Set DEEPSEEK_ORIGINAL_XAPK to run fixture verification", !fixture.isNullOrBlank())

        assertTrue(extractFromFile(File(fixture)))

        assertEquals("CA2378D73740D0010D2C4BCE7EEF948B32FEF14B", autoSha1)
    }

    @Test
    fun `rotated Phase AI signers are the current API 33 keys`() {
        assertEquals(
            "CA2378D73740D0010D2C4BCE7EEF948B32FEF14B",
            PHASE_AI_ORIGINAL_CERT_SHA1["com.deepseek.chat"],
        )
        assertEquals(
            "719C4F188025E46059B9A24686B23AC3B7D91319",
            PHASE_AI_ORIGINAL_CERT_SHA1["com.moonshot.kimichat"],
        )
    }
}
