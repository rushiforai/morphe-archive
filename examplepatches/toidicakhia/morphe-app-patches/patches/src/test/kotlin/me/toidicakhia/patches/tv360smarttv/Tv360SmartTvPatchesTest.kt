package me.toidicakhia.patches.tv360smarttv

import app.morphe.patcher.patch.*

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.TV360_SMARTTV_COMPATIBILITY

class Tv360SmartTvPatchesTest {

    private val allPatches: List<Patch> = listOf(
        tv360SmartTvRemoveAdsPatch,
        tv360SmartTvDisableAnalyticsPatch,
        tv360SmartTvSpoofFirebaseCertPatch,
        tv360SmartTvBypassForcedUpdatesPatch,
        tv360SmartTvDisablePlayStoreAutoUpdatesPatch,
        tv360SmartTvRemoveAdIdPermissionsPatch,
        tv360SmartTvRemoveLegacyStoragePermissionsPatch,
        tv360SmartTvTrustUserCertificatesPatch,
    )

    @Test
    fun `compatibility targets TV360 SmartTV 6_5 APKM bundles`() {
        val compat = TV360_SMARTTV_COMPATIBILITY

        assertEquals("TV360 SmartTV", compat.name)
        assertEquals("com.viettel.tv360.tv", compat.packageName)
        assertEquals(ApkFileType.APKM, compat.apkFileType)
        assertEquals(FormFactor.TV, compat.formFactor)
        assertEquals(0xEC2C28, compat.appIconColor)
        assertEquals(
            setOf("7bba67a2808917665408a339cd2f06c00194a5f3f4164208959737c93e5d764e"),
            compat.signatures,
        )
        assertEquals(listOf("6.5"), compat.targets.map { it.version })
        assertTrue(assertNotNull(compat.targets.single().versionCodes).values.contains(653))
        assertEquals(23, compat.targets.single().minSdk)
    }

    @Test
    fun `all TV360 SmartTV patches target TV360_SMARTTV_COMPATIBILITY with unique names`() {
        assertEquals(8, allPatches.size)
        val names = allPatches.map { assertNotNull(it.name, "Missing patch name") }
        assertEquals(8, names.toSet().size, "Patch names must be unique: $names")

        for (patch in allPatches) {
            val compatibility = assertNotNull(patch.compatibility, "Missing compatibility on ${patch.name}")
            assertTrue(TV360_SMARTTV_COMPATIBILITY in compatibility,
                "Expected TV360_SMARTTV_COMPATIBILITY on ${patch.name}")
            assertTrue(compatibility.all { it.packageName == "com.viettel.tv360.tv" })
        }
    }

    @Test
    fun `default patch selection matches the published defaults`() {
        assertTrue(tv360SmartTvRemoveAdsPatch.default == true)
        assertTrue(tv360SmartTvDisableAnalyticsPatch.default == true)
        assertTrue(tv360SmartTvSpoofFirebaseCertPatch.default == true)
        assertTrue(tv360SmartTvRemoveAdIdPermissionsPatch.default == true)
        assertFalse(tv360SmartTvBypassForcedUpdatesPatch.default == true)
        assertFalse(tv360SmartTvDisablePlayStoreAutoUpdatesPatch.default == true)
        assertFalse(tv360SmartTvRemoveLegacyStoragePermissionsPatch.default == true)
        assertFalse(tv360SmartTvTrustUserCertificatesPatch.default == true)
    }

    @Test
    fun `patch names and dependencies are aligned with the suite`() {
        assertEquals("Remove ads", tv360SmartTvRemoveAdsPatch.name)
        assertEquals("Disable analytics / telemetry", tv360SmartTvDisableAnalyticsPatch.name)
        assertEquals("Spoof Firebase signing certificate", tv360SmartTvSpoofFirebaseCertPatch.name)
        assertEquals("Bypass forced updates", tv360SmartTvBypassForcedUpdatesPatch.name)
        assertEquals("Disable Play Store auto-updates", tv360SmartTvDisablePlayStoreAutoUpdatesPatch.name)
        assertEquals("Remove ad ID permissions", tv360SmartTvRemoveAdIdPermissionsPatch.name)
        assertEquals("Remove legacy storage permissions", tv360SmartTvRemoveLegacyStoragePermissionsPatch.name)
        assertEquals("Trust user certificates", tv360SmartTvTrustUserCertificatesPatch.name)

        assertTrue(tv360SmartTvAnalyticsManifestPatch in tv360SmartTvDisableAnalyticsPatch.dependencies)
        assertEquals(1, tv360SmartTvDisablePlayStoreAutoUpdatesPatch.dependencies.size)
        assertEquals(
            setOf("com.viettel.tv360.tv"),
            tv360SmartTvDisablePlayStoreAutoUpdatesPatch.compatibility?.map { it.packageName }?.toSet(),
        )
    }

    @Test
    fun `Spoof Firebase signing certificate exposes the original SHA-1 option`() {
        assertEquals("af4428b83277da55a5183541cea64029f3d704ff", TV360_SMARTTV_ORIGINAL_CERT_SHA1)
        assertEquals(40, TV360_SMARTTV_ORIGINAL_CERT_SHA1.length)

        @Suppress("UNCHECKED_CAST")
        val certOpt = tv360SmartTvSpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(TV360_SMARTTV_ORIGINAL_CERT_SHA1.uppercase(), certOpt.default)
        assertEquals(40, certOpt.default!!.length)
        try {
            assertFailsWith<OptionException.ValueValidationException> {
                certOpt.value = "not-a-sha1"
            }
        } finally {
            certOpt.reset()
        }
    }
}
