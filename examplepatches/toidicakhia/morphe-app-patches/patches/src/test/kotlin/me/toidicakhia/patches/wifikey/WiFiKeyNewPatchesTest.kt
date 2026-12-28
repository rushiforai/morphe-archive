package me.toidicakhia.patches.wifikey

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WiFiKeyNewPatchesTest {

    private val privacyAndUxPatches = listOf(
        wifiKeyDisableUpdateCheckPatch,
        wifiKeySkipReviewPromptsPatch,
        wifiKeySkipRegionCheckPatch,
        wifiKeySkipHotSplashPatch,
        wifiKeySpoofDeviceIdentifiersPatch,
        wifiKeyBlockAppListUploadPatch,
        wifiKeyFollowSystemDarkModePatch,
        wifiKeyHideRootStatusPatch,
        wifiKeyDisablePushNotificationsPatch,
        wifiKeyDisableDaemonPatch,
        wifiKeyBlockKeySharePatch,
        wifiKeyDisableAdSdkComponentsPatch,
        wifiKeyHardenExportedComponentsPatch,
        wifiKeySavePasswordToSystemPatch,
    )

    @Test
    fun `new WiFi Master patches target the app and depend on the signature check`() {
        privacyAndUxPatches.forEach { patch ->
            assertNotNull(patch.name)
            assertNotNull(patch.description)
            val compat = patch.compatibility
            assertNotNull(compat)
            assertTrue(compat.any { it.packageName == "com.halo.wifikey.wifilocating" },
                "Expected ${patch.name} to target WiFi Master")
            assertTrue(wifiKeySignatureCheckPatch in patch.dependencies,
                "Expected ${patch.name} to depend on wifiKeySignatureCheckPatch")
        }
    }

    @Test
    fun `conditional UI patches keep their expected defaults`() {
        listOf(
            wifiKeyDisableUpdateCheckPatch,
            wifiKeySkipReviewPromptsPatch,
            wifiKeySkipRegionCheckPatch,
            wifiKeySkipHotSplashPatch,
            wifiKeySpoofDeviceIdentifiersPatch,
            wifiKeyBlockAppListUploadPatch,
            wifiKeyHideRootStatusPatch,
            wifiKeyDisablePushNotificationsPatch,
            wifiKeyDisableDaemonPatch,
            wifiKeyBlockKeySharePatch,
            wifiKeyDisableAdSdkComponentsPatch,
            wifiKeyHardenExportedComponentsPatch,
            wifiKeySavePasswordToSystemPatch,
        ).forEach { patch ->
            assertTrue(patch.default, "Expected ${patch.name} to be on by default")
        }
        assertFalse(wifiKeyFollowSystemDarkModePatch.default,
            "Dark mode change is visual/opt-in so it stays off by default")
    }

    @Test
    fun `new patch names are distinct and descriptive`() {
        val names = privacyAndUxPatches.map { it.name }
        assertEquals(names.distinct(), names)
        assertTrue(names.contains("Spoof device identifiers"))
        assertTrue(names.contains("Block installed-app list upload"))
        assertTrue(names.contains("Block Wi-Fi password upload"))
        assertTrue(names.contains("Disable ad SDK components"))
        assertTrue(names.contains("Harden exported components"))
        assertTrue(names.contains("Follow system dark mode"))
        assertTrue(names.contains("Disable background daemon"))
        assertTrue(names.contains("Save Wi-Fi passwords to system settings"))
    }
}
