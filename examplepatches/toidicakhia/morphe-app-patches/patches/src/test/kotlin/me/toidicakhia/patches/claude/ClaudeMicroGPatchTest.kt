package me.toidicakhia.patches.claude

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import kotlin.test.*
import me.toidicakhia.patches.claude.network.claudeSpoofFirebaseCertPatch
import me.toidicakhia.patches.claude.system.CLAUDE_ORIGINAL_CERT_SHA1
import me.toidicakhia.patches.claude.system.claudeMicroGSupportPatch
import me.toidicakhia.patches.locket.network.locketSpoofFirebaseCertPatch
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.gms.microGResourcePatch

class ClaudeMicroGPatchTest {

    @Test
    fun `patch metadata targets Claude and is opt-in`() {
        assertEquals("MicroG-RE support", claudeMicroGSupportPatch.name)
        assertFalse(claudeMicroGSupportPatch.default)
        assertNotNull(claudeMicroGSupportPatch.description)
        val compat = claudeMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.anthropic.claude" })
    }

    @Test
    fun `patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = claudeMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
        assertEquals("app.revanced", vendorOpt.default)
        try {
            vendorOpt.value = "org.microg"
            assertEquals("org.microg", vendorOpt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "not valid package!"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "com.google"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "com.google.fork"
            }
        } finally {
            vendorOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val sha1Opt = claudeMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(CLAUDE_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        // Default is the lowercase form of the SHA-1 the Spoof Firebase
        // signing certificate patch reports (verified with apksigner
        // against the 1.261218.19 base APK).
        assertEquals("A2FC9DB5A6A9FE2E3694A33CF32AAA9941FD5A1D", sha1Opt.default!!.uppercase())
        try {
            sha1Opt.value = "A2FC9DB5A6A9FE2E3694A33CF32AAA9941FD5A1D"
            assertEquals("A2FC9DB5A6A9FE2E3694A33CF32AAA9941FD5A1D", sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "A2FC9DB5A6A9FE2E" // truncated
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZFC9DB5A6A9FE2E3694A33CF32AAA9941FD5A1D"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = ""
            }
        } finally {
            sha1Opt.reset()
        }
    }

    @Test
    fun `original cert SHA-1 constant is well-formed and shares microGResourcePatch`() {
        assertTrue(isValidSha1Hex(CLAUDE_ORIGINAL_CERT_SHA1))
        assertEquals(CLAUDE_ORIGINAL_CERT_SHA1.lowercase(), CLAUDE_ORIGINAL_CERT_SHA1)
        assertTrue(microGResourcePatch in claudeMicroGSupportPatch.dependencies)
    }

    @Test
    fun `Firebase cert spoof patches enforce SHA-1 option validation`() {
        @Suppress("UNCHECKED_CAST")
        val claudeOpt = claudeSpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(CLAUDE_ORIGINAL_CERT_SHA1.uppercase(), claudeOpt.default)
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                claudeOpt.value = "not-a-sha1"
            }
        } finally {
            claudeOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val locketOpt = locketSpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertTrue(isValidSha1Hex(locketOpt.default))
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                locketOpt.value = "ZZ7A27D3D7364A044307F56E66230F973DCCD5B7"
            }
        } finally {
            locketOpt.reset()
        }
    }
}
