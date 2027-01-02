package me.toidicakhia.patches.chessdna

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.CHESSDNA_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CHESSDNA_COMPATIBILITY

class ChessDnaPatchesTest {

    private val allPatches: List<Patch> = listOf(
        chessDnaBypassPairIpPatch,
        chessDnaDisableAnalyticsPatch,
        chessDnaRemoveAdIdPermissionsPatch,
        chessDnaTrustUserCertificatesPatch,
    )

    @Test
    fun `compatibility targets Chess DNA 1_0_21 for XAPK and APKS bundles`() {
        listOf(CHESSDNA_COMPATIBILITY, CHESSDNA_APKS_COMPATIBILITY).forEach { compat ->
            assertEquals("Chess DNA", compat.name)
            assertEquals("com.base69a04516fd2be6e9fdd5fbde.app", compat.packageName)
            assertEquals(
                setOf("edb96b87a18f2f949266772e2375b34f2594c630470e209f0a465486d825962f"),
                compat.signatures,
            )
            val target = compat.targets.single()
            assertEquals("1.0.21", target.version)
            assertTrue(assertNotNull(target.versionCodes).values.all { it == 22 })
            assertEquals(24, target.minSdk)
        }
        assertEquals(ApkFileType.XAPK, CHESSDNA_COMPATIBILITY.apkFileType)
        assertEquals(ApkFileType.APKS, CHESSDNA_APKS_COMPATIBILITY.apkFileType)
    }

    @Test
    fun `chess DNA patches have unique names and target the package`() {
        assertEquals(
            listOf(
                "Bypass PairIP",
                "Disable analytics / telemetry",
                "Remove ad ID permissions",
                "Trust user certificates",
            ),
            allPatches.mapNotNull { it.name },
        )
        allPatches.forEach { patch ->
            assertNotNull(patch.description)
            val compat = assertNotNull(patch.compatibility)
            assertTrue(
                compat.all { it.packageName == "com.base69a04516fd2be6e9fdd5fbde.app" },
                "Expected ${patch.name} to target Chess DNA",
            )
        }
    }

    @Test
    fun `default-on patches match the published selection`() {
        assertTrue(chessDnaBypassPairIpPatch.default)
        assertTrue(chessDnaDisableAnalyticsPatch.default)
        assertTrue(chessDnaRemoveAdIdPermissionsPatch.default)
        assertFalse(chessDnaTrustUserCertificatesPatch.default)
    }

    @Test
    fun `privacy and analytics patches depend on the PairIP bypass`() {
        for (patch in allPatches) {
            if (patch === chessDnaBypassPairIpPatch) continue
            assertTrue(
                chessDnaBypassPairIpPatch in patch.dependencies,
                "Expected ${patch.name} to depend on chessDnaBypassPairIpPatch",
            )
        }
    }

    @Test
    fun `analytics metadata disables Firebase and Google Analytics collection`() {
        assertEquals("false", CHESSDNA_TELEMETRY_META_DATA["firebase_data_collection_default_enabled"])
        assertEquals("false", CHESSDNA_TELEMETRY_META_DATA["firebase_analytics_collection_enabled"])
        assertEquals("false", CHESSDNA_TELEMETRY_META_DATA["google_analytics_adid_collection_enabled"])
        assertEquals("false", CHESSDNA_TELEMETRY_META_DATA["google_analytics_ssaid_collection_enabled"])
        assertEquals("false", CHESSDNA_TELEMETRY_META_DATA["google_analytics_automatic_screen_reporting_enabled"])
        val description = chessDnaDisableAnalyticsPatch.description.orEmpty()
        assertTrue(description.contains("Firebase Analytics"))
        assertTrue(description.contains("FCM"))
        assertTrue(description.contains("OneSignal"))
    }

    @Test
    fun `analytics queue fingerprint points at the Firebase Analytics task queue`() {
        @Suppress("UNCHECKED_CAST")
        fun <T> Fingerprint.internalGetter(name: String): T =
            javaClass.getMethod(name).invoke(this) as T

        assertEquals(
            "Lcom/google/android/gms/internal/measurement/W3;",
            ChessDnaAnalyticsQueueFingerprint.internalGetter<String?>("getDefiningClass\$morphe_patcher"),
        )
        assertEquals(
            "a",
            ChessDnaAnalyticsQueueFingerprint.internalGetter<String?>("getName\$morphe_patcher"),
        )
        assertEquals(
            listOf("Lcom/google/android/gms/internal/measurement/T3;"),
            ChessDnaAnalyticsQueueFingerprint.internalGetter<List<String>?>("getParameters\$morphe_patcher"),
        )
        assertEquals(
            "V",
            ChessDnaAnalyticsQueueFingerprint.internalGetter<String?>("getReturnType\$morphe_patcher"),
        )
    }

    @Test
    fun `ad ID permissions cover the manifest entries present in Chess DNA`() {
        assertTrue("com.google.android.gms.permission.AD_ID" in CHESSDNA_AD_ID_PERMISSIONS)
        assertTrue("android.permission.ACCESS_ADSERVICES_AD_ID" in CHESSDNA_AD_ID_PERMISSIONS)
        assertTrue("android.permission.ACCESS_ADSERVICES_ATTRIBUTION" in CHESSDNA_AD_ID_PERMISSIONS)
        assertTrue(
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE" in
                CHESSDNA_AD_ID_PERMISSIONS,
        )
    }
}
