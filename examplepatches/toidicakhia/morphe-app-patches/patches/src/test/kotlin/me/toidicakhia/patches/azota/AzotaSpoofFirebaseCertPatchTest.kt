package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.gms.microGResourcePatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AzotaSpoofFirebaseCertPatchTest {
    @Test
    fun `patch metadata targets Azota Student 9_7_3 and 9_7_2 and defaults to enabled without MicroG resource dependency`() {
        assertEquals("Spoof Firebase signing certificate", azotaSpoofFirebaseCertPatch.name)
        assertTrue(azotaSpoofFirebaseCertPatch.default)
        assertNotNull(azotaSpoofFirebaseCertPatch.description)
        val compat = assertNotNull(azotaSpoofFirebaseCertPatch.compatibility)
            .single { it.packageName == AzotaConstants.PACKAGE_NAME }
        assertTrue(compat.targets.any { it.version == "9.7.3" })
        assertTrue(compat.targets.any { it.version == "9.7.2" })
        assertTrue(azotaPairIpBypassPatch in azotaSpoofFirebaseCertPatch.dependencies)
        assertFalse(microGResourcePatch in azotaSpoofFirebaseCertPatch.dependencies)
    }

    @Test
    fun `originalCertSha1 option defaults to uppercase SHA-1 and validates 40-char hex`() {
        @Suppress("UNCHECKED_CAST")
        val opt = assertNotNull(azotaSpoofFirebaseCertPatch.options["originalCertSha1"]) as Option<String>
        assertEquals(AzotaConstants.ORIGINAL_CERT_SHA1.uppercase(), opt.default)
        try {
            opt.value = "  ${AzotaConstants.ORIGINAL_CERT_SHA1}  "
            assertEquals(AzotaConstants.ORIGINAL_CERT_SHA1, opt.value?.trim())
            assertFailsWith<OptionException.ValueValidationException> { opt.value = "" }
            assertFailsWith<OptionException.ValueValidationException> { opt.value = "4dd44e75" }
            assertFailsWith<OptionException.ValueValidationException> {
                opt.value = "zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz"
            }
        } finally {
            opt.reset()
        }
    }
}
