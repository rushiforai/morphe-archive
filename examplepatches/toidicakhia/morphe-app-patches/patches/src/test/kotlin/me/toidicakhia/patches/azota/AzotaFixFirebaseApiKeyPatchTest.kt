package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.*

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AzotaFixFirebaseApiKeyPatchTest {
    @Test
    fun `patch metadata targets Azota Student 9_7_3 and 9_7_2 and defaults to enabled`() {
        assertEquals("Fix Firebase API key", azotaFixFirebaseApiKeyPatch.name)
        assertTrue(azotaFixFirebaseApiKeyPatch.default)
        assertNotNull(azotaFixFirebaseApiKeyPatch.description)
        val compat = assertNotNull(azotaFixFirebaseApiKeyPatch.compatibility)
            .single { it.packageName == AzotaConstants.PACKAGE_NAME }
        assertTrue(compat.targets.any { it.version == "9.7.3" })
        assertTrue(compat.targets.any { it.version == "9.7.2" })
        assertTrue(azotaPairIpBypassPatch in azotaFixFirebaseApiKeyPatch.dependencies)
    }

    @Test
    fun `firebaseApiKey option defaults to the 9_7_2 key and validates key characters`() {
        @Suppress("UNCHECKED_CAST")
        val opt = assertNotNull(azotaFixFirebaseApiKeyPatch.options["firebaseApiKey"]) as Option<String>
        assertEquals(AzotaConstants.FIREBASE_PROJECT_API_KEY, opt.default)
        assertTrue(isValidFirebaseApiKey(AzotaConstants.FIREBASE_PROJECT_API_KEY))
        try {
            opt.value = "  ${AzotaConstants.FIREBASE_PROJECT_API_KEY}  "
            assertEquals(AzotaConstants.FIREBASE_PROJECT_API_KEY, opt.value?.trim())
            assertFailsWith<OptionException.ValueValidationException> { opt.value = "" }
            assertFailsWith<OptionException.ValueValidationException> { opt.value = "short-key" }
            assertFailsWith<OptionException.ValueValidationException> { opt.value = "AIza bad key with spaces 0000" }
            assertFailsWith<OptionException.ValueValidationException> { opt.value = "AIza\"quote\"_0000000000000000" }
            opt.value = "AIzaSyCustom_Test-Key_0123456789"
            assertEquals("AIzaSyCustom_Test-Key_0123456789", opt.value?.trim())
        } finally {
            opt.reset()
        }
    }

    @Test
    fun `placeholder constant matches the literal shipped in 9_7_3`() {
        assertEquals("***REMOVED***", AzotaConstants.REDACTED_FIREBASE_API_KEY)
        assertFalse(isValidFirebaseApiKey(AzotaConstants.REDACTED_FIREBASE_API_KEY))
    }
}
