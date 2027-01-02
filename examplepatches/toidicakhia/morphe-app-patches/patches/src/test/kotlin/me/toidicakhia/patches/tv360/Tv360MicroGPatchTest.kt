package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import kotlin.test.*
import me.toidicakhia.patches.shared.gms.CERT_SHA1_HEX
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.gms.microGResourcePatch

class Tv360MicroGPatchTest {

    @Test
    fun `patch metadata targets TV360 and is opt-in`() {
        assertEquals("MicroG-RE support", tv360MicroGSupportPatch.name)
        assertFalse(tv360MicroGSupportPatch.default)
        assertNotNull(tv360MicroGSupportPatch.description)
        val compat = assertNotNull(tv360MicroGSupportPatch.compatibility)
        assertTrue(compat.any { it.packageName == "com.viettel.tv360" })
        assertTrue(tv360PairIpBypassPatch in tv360MicroGSupportPatch.dependencies)
        assertTrue(microGResourcePatch in tv360MicroGSupportPatch.dependencies)
    }

    @Test
    fun `patch availability follows MicroG conventions`() {
        val availability = assertNotNull(tv360MicroGSupportPatch.availability)
        assertEquals(
            PatchAvailability.UNAVAILABLE,
            availability.resolve(InstallerType.MOUNT, ApkArchitecture.ARM64_V8A),
        )
        assertEquals(
            PatchAvailability.DISABLED,
            availability.resolve(InstallerType.STANDARD, ApkArchitecture.ARM64_V8A),
        )
        assertEquals(
            PatchAvailability.DISABLED,
            availability.resolve(InstallerType.SHIZUKU, ApkArchitecture.ARM64_V8A),
        )
    }

    @Test
    fun `options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = assertNotNull(tv360MicroGSupportPatch.options["gmsCoreVendorGroupId"]) as Option<String>
        assertEquals("app.morphe", vendorOpt.default)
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
        val sha1Opt = assertNotNull(tv360MicroGSupportPatch.options["spoofedSignatureSha1"]) as Option<String>
        assertEquals(TV360_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        assertTrue(CERT_SHA1_HEX.matches(TV360_ORIGINAL_CERT_SHA1))
        assertEquals(TV360_ORIGINAL_CERT_SHA1.lowercase(), TV360_ORIGINAL_CERT_SHA1)
        try {
            sha1Opt.value = TV360_ORIGINAL_CERT_SHA1.uppercase()
            assertEquals(TV360_ORIGINAL_CERT_SHA1.uppercase(), sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = TV360_ORIGINAL_CERT_SHA1.take(16)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZ" + TV360_ORIGINAL_CERT_SHA1.drop(2)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = ""
            }
        } finally {
            sha1Opt.reset()
        }
    }

    @Test
    fun `MicroG certificate default stays in sync with Firebase certificate patch`() {
        @Suppress("UNCHECKED_CAST")
        val firebaseCertOpt = assertNotNull(tv360SpoofFirebaseCertPatch.options["originalCertSha1"]) as Option<String>
        assertEquals(TV360_ORIGINAL_CERT_SHA1.uppercase(), firebaseCertOpt.default)
        assertTrue(isValidSha1Hex(TV360_ORIGINAL_CERT_SHA1))
        assertFalse(isValidSha1Hex("bad-sha1"))
    }
}
