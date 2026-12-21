package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.OptionException
import app.morphe.patcher.patch.PatchAvailability
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.gms.microGResourcePatch

class AzotaMicroGPatchTest {
    @Test
    fun `patch metadata, dependencies, and availability match MicroG-RE conventions`() {
        assertEquals("MicroG-RE support", azotaMicroGSupportPatch.name)
        assertFalse(azotaMicroGSupportPatch.default)
        assertNotNull(azotaMicroGSupportPatch.description)

        val compat = assertNotNull(azotaMicroGSupportPatch.compatibility)
            .single { it.packageName == AzotaConstants.PACKAGE_NAME }
        assertTrue(compat.targets.any { it.version == "9.7.2" })

        assertTrue(azotaPairIpBypassPatch in azotaMicroGSupportPatch.dependencies)
        assertTrue(microGResourcePatch in azotaMicroGSupportPatch.dependencies)
        assertFalse(azotaSpoofFirebaseCertPatch in azotaMicroGSupportPatch.dependencies)

        val availability = assertNotNull(azotaMicroGSupportPatch.availability)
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
    fun `options expose defaults and enforce vendor group ID and SHA-1 validators`() {
        @Suppress("UNCHECKED_CAST")
        val vendorOpt = assertNotNull(azotaMicroGSupportPatch.options["gmsCoreVendorGroupId"]) as Option<String>
        assertEquals("app.revanced", vendorOpt.default)
        try {
            vendorOpt.value = "org.microg"
            assertEquals("org.microg", vendorOpt.value)
            assertFailsWith<OptionException.ValueValidationException> { vendorOpt.value = "com.google" }
            assertFailsWith<OptionException.ValueValidationException> { vendorOpt.value = "com.google.android" }
            assertFailsWith<OptionException.ValueValidationException> { vendorOpt.value = "" }
        } finally {
            vendorOpt.reset()
        }

        @Suppress("UNCHECKED_CAST")
        val sha1Opt = assertNotNull(azotaMicroGSupportPatch.options["spoofedSignatureSha1"]) as Option<String>
        assertEquals(AzotaConstants.ORIGINAL_CERT_SHA1, sha1Opt.default)
        try {
            sha1Opt.value = AzotaConstants.ORIGINAL_CERT_SHA1.uppercase()
            assertEquals(AzotaConstants.ORIGINAL_CERT_SHA1.uppercase(), sha1Opt.value)
            assertFailsWith<OptionException.ValueValidationException> { sha1Opt.value = "4dd44e75" }
            assertFailsWith<OptionException.ValueValidationException> { sha1Opt.value = "z".repeat(40) }
        } finally {
            sha1Opt.reset()
        }
    }
}
