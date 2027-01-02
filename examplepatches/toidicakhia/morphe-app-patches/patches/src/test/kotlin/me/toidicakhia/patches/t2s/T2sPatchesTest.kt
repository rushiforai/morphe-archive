package me.toidicakhia.patches.t2s

import app.morphe.patcher.patch.*

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY

class T2sPatchesTest {

    private val allPatches: List<Patch> = listOf(
        t2sUnlockProPatch,
        t2sRemoveAdsPatch,
        t2sDisableAnalyticsPatch,
        t2sSpoofFirebaseCertPatch,
        t2sDisableInAppUpdateCheckPatch,
        t2sDisablePlayStoreAutoUpdatesPatch,
        t2sRemoveAdIdPermissionsPatch,
        t2sRemoveLegacyStoragePermissionsPatch,
        t2sTrustUserCertificatesPatch,
        t2sSearchRulesPatch,
        t2sRuleNumbersPatch,
        t2sFixRuleConflictsPatch,
        t2sFixSpeechEngineInitLoopPatch,
        t2sCloneAppPatch,
    )

    @Test
    fun `compatibility targets T2S 13_2_5 APK`() {
        val compat = T2S_COMPATIBILITY

        assertEquals("T2S: Text to Voice/Read Aloud", compat.name)
        assertEquals("hesoft.T2S", compat.packageName)
        assertEquals(ApkFileType.APK, compat.apkFileType)
        assertEquals(0x35AE6A, compat.appIconColor)
        assertEquals(
            setOf("41f8d92862b86dfa22950f77de5dfe95692ff48186b4956786d434a8169f655d"),
            compat.signatures,
        )
        assertEquals(listOf("13.2.5"), compat.targets.map { it.version })
        assertTrue(assertNotNull(compat.targets.single().versionCodes).values.contains(1326))
        assertEquals(23, compat.targets.single().minSdk)
    }

    @Test
    fun `patch metadata and defaults are aligned with the suite`() {
        assertEquals("Unlock Pro", t2sUnlockProPatch.name)
        assertEquals("Remove ads", t2sRemoveAdsPatch.name)
        assertEquals("Disable analytics / telemetry", t2sDisableAnalyticsPatch.name)
        assertEquals("Spoof Firebase signing certificate", t2sSpoofFirebaseCertPatch.name)
        assertEquals("Disable in-app update check", t2sDisableInAppUpdateCheckPatch.name)
        assertEquals("Disable Play Store auto-updates", t2sDisablePlayStoreAutoUpdatesPatch.name)
        assertEquals("Remove ad ID permissions", t2sRemoveAdIdPermissionsPatch.name)
        assertEquals("Remove legacy storage permissions", t2sRemoveLegacyStoragePermissionsPatch.name)
        assertEquals("Trust user certificates", t2sTrustUserCertificatesPatch.name)
        assertEquals("Search rules", t2sSearchRulesPatch.name)
        assertEquals("Number rules", t2sRuleNumbersPatch.name)
        assertEquals("Fix text rule conflicts", t2sFixRuleConflictsPatch.name)
        assertEquals("Fix speech engine initialization loop", t2sFixSpeechEngineInitLoopPatch.name)
        assertEquals("Clone app", t2sCloneAppPatch.name)

        assertTrue(t2sUnlockProPatch.default)
        assertTrue(t2sRemoveAdsPatch.default)
        assertTrue(t2sDisableAnalyticsPatch.default)
        assertTrue(t2sSpoofFirebaseCertPatch.default)
        assertTrue(t2sDisableInAppUpdateCheckPatch.default)
        assertFalse(t2sDisablePlayStoreAutoUpdatesPatch.default)
        assertTrue(t2sRemoveAdIdPermissionsPatch.default)
        assertFalse(t2sRemoveLegacyStoragePermissionsPatch.default)
        assertFalse(t2sTrustUserCertificatesPatch.default)
        assertTrue(t2sSearchRulesPatch.default)
        assertTrue(t2sRuleNumbersPatch.default)
        assertTrue(t2sFixRuleConflictsPatch.default)
        assertTrue(t2sFixSpeechEngineInitLoopPatch.default)
        assertFalse(t2sCloneAppPatch.default)

        assertTrue(t2sAnalyticsManifestPatch in t2sDisableAnalyticsPatch.dependencies)
        assertEquals(
            setOf("hesoft.T2S"),
            t2sDisablePlayStoreAutoUpdatesPatch.compatibility?.map { it.packageName }?.toSet(),
        )
        assertEquals(1, t2sDisablePlayStoreAutoUpdatesPatch.dependencies.size)
    }

    @Test
    fun `Firebase certificate option defaults to the original HESOFT signing SHA-1`() {
        assertEquals("2d93aeacfb5350f1cd27be724ab1e23cf03d9a90", T2S_ORIGINAL_CERT_SHA1)
        assertEquals(40, T2S_ORIGINAL_CERT_SHA1.length)

        @Suppress("UNCHECKED_CAST")
        val certOpt = t2sSpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(T2S_ORIGINAL_CERT_SHA1.uppercase(), certOpt.default)
        assertEquals(t2sSpoofFirebaseCertPatch.options["originalCertSha1"].key, certOpt.key)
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
        val names = allPatches.map { assertNotNull(it.name, "Missing patch name") }
        assertEquals(allPatches.size, names.toSet().size, "Patch names must be unique: $names")

        allPatches.forEach { patch ->
            assertTrue(
                patch.compatibility.orEmpty().any { it.packageName == "hesoft.T2S" },
                "${patch.name} does not target hesoft.T2S",
            )
        }
    }
}
