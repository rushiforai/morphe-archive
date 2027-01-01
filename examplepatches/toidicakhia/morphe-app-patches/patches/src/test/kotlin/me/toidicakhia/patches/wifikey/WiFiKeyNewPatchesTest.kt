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

    @Test
    fun `daemon patch also cleans up legacy jobs and periodic sync`() {
        assertTrue(CANCEL_ALL_JOBS_SMALI.contains("Landroid/app/job/JobScheduler;->cancelAll()V"),
            "Every process start must cancel jobs persisted by an earlier installation")
        assertTrue(REMOVE_SYNC_SMALI.contains("Landroid/content/ContentResolver;->removePeriodicSync"),
            "Existing periodic sync must be removed after an upgrade")
        assertTrue(REMOVE_SYNC_SMALI.contains("Landroid/content/ContentResolver;->setSyncAutomatically"),
            "Existing sync must be disabled after an upgrade")
        assertTrue(REMOVE_SYNC_SMALI.contains("const/4 v0, 0x0"))
    }

    @Test
    fun `dark mode extension exposes Compose hooks and view recolouring`() {
        val file = listOf(
            java.io.File("../extensions/extension/src/main/java/me/toidicakhia/extension/wifikey/WiFiKeyDarkMode.java"),
            java.io.File("extensions/extension/src/main/java/me/toidicakhia/extension/wifikey/WiFiKeyDarkMode.java"),
        ).firstOrNull { it.isFile }
        assertNotNull(file, "Missing WiFiKeyDarkMode.java extension")
        val source = file.readText()
        listOf(
            "public static void install(Context context)",
            "public static Object colorScheme(Object light)",
            "public static Object extendedColors(Object light)",
            "mapToneColor",
            "mapBackgroundColor",
            "mapForegroundColor",
        ).forEach { needle ->
            assertTrue(source.contains(needle), "WiFiKeyDarkMode.java is missing $needle")
        }
    }

    @Test
    fun `signature bypass patch restores native request crypto certificate`() {
        val description = wifiKeySignatureCheckPatch.description.orEmpty()
        assertTrue(description.contains("native request crypto"),
            "Signature check patch description must mention native request crypto")
        val shim = listOf(
            java.io.File("src/main/resources/wifikey/signature_shim.bin"),
            java.io.File("patches/src/main/resources/wifikey/signature_shim.bin"),
        ).firstOrNull { it.isFile }
        assertNotNull(shim, "Missing bundled signature shim resource")
        java.util.zip.ZipFile(shim).use { zip ->
            assertNotNull(zip.getEntry("AndroidManifest.xml"), "Shim must contain AndroidManifest.xml")
            assertNotNull(zip.getEntry("META-INF/BNDLTOOL.RSA"), "Shim must contain the original certificate block")
        }
    }

    @Test
    fun `ad SDK patch fails wkadstrategy ad requests instead of crashing`() {
        assertTrue(FAIL_AD_REQUEST_SMALI.contains("AdLoadError"))
        assertTrue(FAIL_AD_REQUEST_SMALI.contains("invoke-interface {p4, v2}"))
        assertTrue(wifiKeyDisableAdSdkComponentsPatch.description!!.contains("fail fast"))
    }
}
