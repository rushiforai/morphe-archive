package app.ckzorigins.patches.compat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What would have caught a patch that left the Play expansion downloader in place.
 *
 * The Java library under `com.google.android.vending.expansion` is that OBB downloader:
 * 66 classes, launcher `DownloaderActivity`, `GDownloaderService`, `AlarmReceiver`.
 * After [bundleObbPatch] the OBB is inside the APK, so 65 of those classes are deleted
 * and the launcher is `UnityLauncherActivity`. `Helpers` stays because UnityLauncher
 * still reads `OBB_ENABLED`. `Helpers.Log` is noped DEX-wide because Play LVL still
 * calls it, then deleted with the other 65 expansion classes. Helpers methods other
 * than `GetProperty` and `doesFileExist` are stubbed so they no longer name `Constants`.
 */
class ExpansionDownloaderEval {
    @Test
    fun `the OBB copy is what kills the expansion downloader`() {
        assertNull(bundleObbPatch.name)
        assertEquals(65, EMPTIED_EXPANSION_CLASSES)
        assertEquals(1, KEPT_EXPANSION_TYPES.size)
        assertEquals(
            setOf("Lcom/google/android/vending/expansion/downloader/Helpers;"),
            KEPT_EXPANSION_TYPES,
        )
        assertFalse(HELPERS_LOG in KEPT_EXPANSION_TYPES)
        assertEquals(
            "com.glu.plugins.AUnityInstaller.UnityLauncherActivity",
            ExpansionDownloaderManifest.UNITY_LAUNCHER,
        )
    }

    /**
     * Play LVL still names Helpers$Log after the expansion stubs.
     * [nopAllReferencesTo] clears those invokes before the class is deleted.
     */
    @Test
    fun `Helpers Log is noped DEX-wide because Play LVL still names it`() {
        assertEquals(8, HELPERS_LOG_LVL_REFERRERS.size)
        assertEquals(8, HELPERS_LOG_LVL_REFERRERS.toSet().size)
        assertTrue(HELPERS_LOG_LVL_REFERRERS.all { it.startsWith("Lcom/google/android/vending/licensing/") })
        assertTrue("Lcom/google/android/vending/licensing/LicenseChecker;" in HELPERS_LOG_LVL_REFERRERS)
        assertFalse(HELPERS_LOG in KEPT_EXPANSION_TYPES)
    }

    /**
     * Stubbing `Helpers.doesFileExist` removes `File.exists` and the size-skip
     * fingerprint misses. The method stays; the skip runs in bundleObb.
     */
    @Test
    fun `Helpers doesFileExist is kept and the size skip runs in bundleObb`() {
        assertTrue("doesFileExist" in HELPERS_KEEP_METHODS)
        assertTrue("GetProperty" in HELPERS_KEEP_METHODS)
        assertFalse("generateSaveFileName" in HELPERS_KEEP_METHODS)
        assertEquals(15, HELPERS_STUBBED_METHODS)
    }
}
