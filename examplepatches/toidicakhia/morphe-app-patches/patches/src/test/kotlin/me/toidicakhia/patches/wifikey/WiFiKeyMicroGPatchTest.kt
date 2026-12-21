package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import kotlin.test.*
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.gms.microGResourcePatch

class WiFiKeyMicroGPatchTest {

    @Test
    fun `microG patch metadata targets WiFi Master and is opt-in`() {
        assertEquals("MicroG-RE support", wifiKeyMicroGSupportPatch.name)
        assertFalse(wifiKeyMicroGSupportPatch.default)
        assertNotNull(wifiKeyMicroGSupportPatch.description)
        val compat = wifiKeyMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.halo.wifikey.wifilocating" })
    }

    @Test
    fun `microG patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = wifiKeyMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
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
        val sha1Opt = wifiKeyMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(WIFIMASTER_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        // Default is the lowercase form of the SHA-1 the Spoof Firebase
        // signing certificate patch reports (verified with apksigner
        // against the 5.6.7 base APK).
        assertEquals("0227113EC27989FCF07860430D8D7FB2ADB5E150", sha1Opt.default!!.uppercase())
        try {
            sha1Opt.value = "0227113EC27989FCF07860430D8D7FB2ADB5E150"
            assertEquals("0227113EC27989FCF07860430D8D7FB2ADB5E150", sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "0227113EC27989FC" // truncated
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZ27113EC27989FCF07860430D8D7FB2ADB5E150"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = ""
            }
        } finally {
            sha1Opt.reset()
        }
    }

    @Test
    fun `original cert SHA-1 constant is well-formed and matches the Firebase spoof default`() {
        assertTrue(isValidSha1Hex(WIFIMASTER_ORIGINAL_CERT_SHA1))
        assertEquals(WIFIMASTER_ORIGINAL_CERT_SHA1.lowercase(), WIFIMASTER_ORIGINAL_CERT_SHA1)
        assertTrue(microGResourcePatch in wifiKeyMicroGSupportPatch.dependencies)
        assertTrue(wifiKeySignatureCheckPatch in wifiKeyMicroGSupportPatch.dependencies)

        @Suppress("UNCHECKED_CAST")
        val certOpt = wifiKeySpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(WIFIMASTER_ORIGINAL_CERT_SHA1.uppercase(), certOpt.default)
        assertTrue(wifiKeySignatureCheckPatch in wifiKeySpoofFirebaseCertPatch.dependencies)
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                certOpt.value = "0227113EC27989FC" // truncated
            }
            assertFailsWith<OptionException.ValueValidationException> {
                certOpt.value = "ZZ27113EC27989FCF07860430D8D7FB2ADB5E150" // non-hex
            }
            assertFailsWith<OptionException.ValueValidationException> {
                certOpt.value = ""
            }
        } finally {
            certOpt.reset()
        }
    }

    @Test
    fun `spoof Firebase cert patch metadata targets WiFi Master and is on by default`() {
        assertEquals("Spoof Firebase signing certificate", wifiKeySpoofFirebaseCertPatch.name)
        assertTrue(wifiKeySpoofFirebaseCertPatch.default)
        assertNotNull(wifiKeySpoofFirebaseCertPatch.description)
        val compat = wifiKeySpoofFirebaseCertPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.halo.wifikey.wifilocating" })
    }
}
