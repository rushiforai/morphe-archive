package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import me.toidicakhia.patches.shared.Constants.VTVGOTV_COMPATIBILITY
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

class VtvgotvPatchesTest {
    @Test
    fun `compatibility targets VTV Go for Smart TV 13_01_01 APKM bundles`() {
        val compat = VTVGOTV_COMPATIBILITY

        assertEquals("VTV Go for Smart TV", compat.name)
        assertEquals("vn.vtv.vtvgotv", compat.packageName)
        assertEquals(ApkFileType.APKM, compat.apkFileType)
        assertEquals(FormFactor.TV, compat.formFactor)
        assertEquals(0xF42020, compat.appIconColor)
        assertEquals(
            setOf("651a068b47d26e1a79ba6fcdae64eab8b512bde27d1ca60e20686cf06c94f227"),
            compat.signatures,
        )
        assertEquals(listOf("13.01.01"), compat.targets.map { it.version })
        assertTrue(assertNotNull(compat.targets.single().versionCodes).values.contains(270101))
        assertEquals(23, compat.targets.single().minSdk)
    }

    @Test
    fun `patch metadata and defaults are aligned with the suite`() {
        assertEquals("Remove video ads", vtvgotvRemoveVideoAdsPatch.name)
        assertEquals("Block product ad banners", vtvgotvBlockProductAdsPatch.name)
        assertEquals("Disable analytics / telemetry", vtvgotvDisableAnalyticsPatch.name)
        assertEquals("Bypass forced updates", vtvgotvBypassForcedUpdatesPatch.name)
        assertEquals("Disable Play Store auto-updates", vtvgotvDisablePlayStoreAutoUpdatesPatch.name)
        assertEquals("Remove ad ID permissions", vtvgotvRemoveAdIdPermissionsPatch.name)
        assertEquals("Trust user certificates", vtvgotvTrustUserCertificatesPatch.name)
        assertEquals("Unlock 1080p quality", vtvgotvUnlock1080pPatch.name)
        assertEquals("Bypass client-side plan checks", vtvgotvBypassPlanChecksPatch.name)
        assertEquals("Spoof Firebase signing certificate", vtvgotvSpoofFirebaseCertPatch.name)

        assertTrue(vtvgotvRemoveVideoAdsPatch.default)
        assertTrue(vtvgotvBlockProductAdsPatch.default)
        assertTrue(vtvgotvDisableAnalyticsPatch.default)
        assertFalse(vtvgotvBypassForcedUpdatesPatch.default)
        assertFalse(vtvgotvDisablePlayStoreAutoUpdatesPatch.default)
        assertTrue(vtvgotvRemoveAdIdPermissionsPatch.default)
        assertFalse(vtvgotvTrustUserCertificatesPatch.default)
        assertTrue(vtvgotvUnlock1080pPatch.default)
        assertFalse(vtvgotvBypassPlanChecksPatch.default)
        assertTrue(vtvgotvSpoofFirebaseCertPatch.default)

        assertTrue(vtvgotvAnalyticsManifestPatch in vtvgotvDisableAnalyticsPatch.dependencies)
        assertEquals(
            setOf("vn.vtv.vtvgotv"),
            vtvgotvDisablePlayStoreAutoUpdatesPatch.compatibility?.map { it.packageName }?.toSet(),
        )
        assertEquals(1, vtvgotvDisablePlayStoreAutoUpdatesPatch.dependencies.size)
    }

    @Test
    fun `analytics patch gates Crashlytics, Sessions and analytics collection off`() {
        @Suppress("UNCHECKED_CAST")
        fun <T> Fingerprint.internalGetter(name: String): T =
            javaClass.getMethod(name).invoke(this) as T

        assertEquals(
            "Lpi8;",
            CrashlyticsStartupEnableFingerprint.internalGetter<String?>("getDefiningClass\$morphe_patcher"),
        )
        assertEquals(
            "c",
            CrashlyticsStartupEnableFingerprint.internalGetter<String?>("getName\$morphe_patcher"),
        )
        assertEquals(
            emptyList<String>(),
            CrashlyticsStartupEnableFingerprint.internalGetter<List<String>?>("getParameters\$morphe_patcher"),
        )
        assertEquals(
            "Ljava/lang/Object;",
            CrashlyticsStartupEnableFingerprint.internalGetter<String?>("getReturnType\$morphe_patcher"),
        )

        assertEquals(
            "Lac1;",
            FirebaseAnalyticsEnableFingerprint.internalGetter<String?>("getDefiningClass\$morphe_patcher"),
        )
        assertEquals(
            "l",
            FirebaseAnalyticsEnableFingerprint.internalGetter<String?>("getName\$morphe_patcher"),
        )
        assertEquals(
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            FirebaseAnalyticsEnableFingerprint.internalGetter<List<String>?>("getParameters\$morphe_patcher"),
        )
        assertEquals(
            "Ljava/lang/Object;",
            FirebaseAnalyticsEnableFingerprint.internalGetter<String?>("getReturnType\$morphe_patcher"),
        )
    }

    @Test
    fun `Firebase certificate option defaults to the original VTV signing SHA-1`() {
        assertEquals("4a659e758c7170c3a2252f21fac6362dfa353ff5", VTVGOTV_ORIGINAL_CERT_SHA1)
        assertEquals(40, VTVGOTV_ORIGINAL_CERT_SHA1.length)

        @Suppress("UNCHECKED_CAST")
        val certOpt = vtvgotvSpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(VTVGOTV_ORIGINAL_CERT_SHA1.uppercase(), certOpt.default)
        assertEquals(vtvgotvSpoofFirebaseCertPatch.options["originalCertSha1"].key, certOpt.key)
        assertNotNull(certOpt.description)
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                certOpt.value = "bad-sha1"
            }
            assertFailsWith<OptionException.ValueValidationException> {
                certOpt.value = ""
            }
        } finally {
            certOpt.reset()
        }
    }

    @Test
    fun `compatibility object is shared by every app patch`() {
        val compatibilities = listOf(
            vtvgotvRemoveVideoAdsPatch,
            vtvgotvBlockProductAdsPatch,
            vtvgotvDisableAnalyticsPatch,
            vtvgotvBypassForcedUpdatesPatch,
            vtvgotvDisablePlayStoreAutoUpdatesPatch,
            vtvgotvRemoveAdIdPermissionsPatch,
            vtvgotvTrustUserCertificatesPatch,
            vtvgotvUnlock1080pPatch,
            vtvgotvBypassPlanChecksPatch,
            vtvgotvSpoofFirebaseCertPatch,
        )
        compatibilities.forEach { patch ->
            assertTrue(
                patch.compatibility.orEmpty().any { it.packageName == "vn.vtv.vtvgotv" },
                "${patch.name} does not target vn.vtv.vtvgotv",
            )
        }
        assertSame(VTVGOTV_COMPATIBILITY, vtvgotvUnlock1080pPatch.compatibility?.single())
    }
}
