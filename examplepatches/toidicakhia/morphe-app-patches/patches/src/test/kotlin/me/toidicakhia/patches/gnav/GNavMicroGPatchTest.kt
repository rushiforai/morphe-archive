package me.toidicakhia.patches.gnav

import app.morphe.patcher.patch.*

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.system.gnavMicroGSupportPatch
import me.toidicakhia.patches.shared.gms.CERT_SHA1_HEX
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import me.toidicakhia.patches.shared.gms.microGResourcePatch

class GNavMicroGPatchTest {
    @Test
    fun `patch metadata targets G Navigation, is opt-in, and declares dependencies`() {
        assertEquals("MicroG-RE support", gnavMicroGSupportPatch.name)
        assertFalse(gnavMicroGSupportPatch.default)
        assertNotNull(gnavMicroGSupportPatch.description)
        assertTrue(gnavMicroGSupportPatch.description!!.contains("Morphe MicroG 8"))

        val compat = gnavMicroGSupportPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.gnavigation.mobile" })
        assertTrue(gnavBypassIntegrityPatch in gnavMicroGSupportPatch.dependencies)
        assertTrue(microGResourcePatch in gnavMicroGSupportPatch.dependencies)
    }

    @Test
    fun `patch options expose defaults and enforce validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = gnavMicroGSupportPatch.options["gmsCoreVendorGroupId"] as Option<String>
        assertEquals("app.revanced", vendorOpt.default)
        assertEquals("app.morphe", vendorOpt.values?.get("Morphe MicroG 8 (app.morphe)"))
        try {
            vendorOpt.value = "org.microg"
            assertEquals("org.microg", vendorOpt.value)
            vendorOpt.value = "app.morphe"
            assertEquals("app.morphe", vendorOpt.value)
            // Full GmsCore package names are accepted and normalized at read time.
            vendorOpt.value = "app.morphe.android.gms"
            assertEquals("app.morphe.android.gms", vendorOpt.value)
            vendorOpt.value = "app.revanced.android.gms"
            assertEquals("app.revanced.android.gms", vendorOpt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "not valid package!"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "com.google"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "com.google.fork"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                vendorOpt.value = "com.google.android.gms"
            }
        } finally {
            vendorOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val sha1Opt = gnavMicroGSupportPatch.options["spoofedSignatureSha1"] as Option<String>
        assertEquals(GNAV_ORIGINAL_CERT_SHA1, sha1Opt.default)
        assertEquals(40, sha1Opt.default!!.length)
        assertTrue(CERT_SHA1_HEX.matches(GNAV_ORIGINAL_CERT_SHA1))
        assertTrue(isValidSha1Hex(GNAV_ORIGINAL_CERT_SHA1))
        assertEquals(GNAV_ORIGINAL_CERT_SHA1.lowercase(), GNAV_ORIGINAL_CERT_SHA1)
        try {
            sha1Opt.value = GNAV_ORIGINAL_CERT_SHA1.uppercase()
            assertEquals(GNAV_ORIGINAL_CERT_SHA1.uppercase(), sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = GNAV_ORIGINAL_CERT_SHA1.take(16)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = "ZZ" + GNAV_ORIGINAL_CERT_SHA1.drop(2)
            }
            assertFailsWith<OptionException.ValueValidationException> {
                sha1Opt.value = ""
            }
        } finally {
            sha1Opt.reset()
        }
    }
}
