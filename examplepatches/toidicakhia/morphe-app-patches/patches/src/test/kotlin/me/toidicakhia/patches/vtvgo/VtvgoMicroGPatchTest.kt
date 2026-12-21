package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import kotlin.test.*
import me.toidicakhia.patches.shared.gms.microGResourcePatch

class VtvgoMicroGPatchTest {

    @Test
    fun `patch metadata targets VTVGo and is opt-in`() {
        assertEquals("MicroG-RE support", vtvgoMicroGSupportPatch.name)
        assertFalse(vtvgoMicroGSupportPatch.default)
        assertNotNull(vtvgoMicroGSupportPatch.description)
        val compat = vtvgoMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "vn.vtv.vtvgo" })
    }

    @Test
    fun `patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = vtvgoMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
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
        val sha1Opt = vtvgoMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(VTVGO_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        try {
            sha1Opt.value = "4A659E758C7170C3A2252F21FAC6362DFA353FF5"
            assertEquals("4A659E758C7170C3A2252F21FAC6362DFA353FF5", sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "4A659E758C7170C3" // truncated
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZ659E758C7170C3A2252F21FAC6362DFA353FF5"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = ""
            }
        } finally {
            sha1Opt.reset()
        }
    }

    @Test
    fun `shares microGResourcePatch and Firebase cert SHA-1 validator`() {
        assertTrue(microGResourcePatch in vtvgoMicroGSupportPatch.dependencies)
        @Suppress("UNCHECKED_CAST")
        val certOpt = vtvgoSpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(VTVGO_ORIGINAL_CERT_SHA1.uppercase(), certOpt.default)
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                certOpt.value = "bad-sha1"
            }
        } finally {
            certOpt.reset()
        }
    }
}
