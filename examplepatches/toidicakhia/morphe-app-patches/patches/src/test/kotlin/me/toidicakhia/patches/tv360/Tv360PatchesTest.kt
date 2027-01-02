package me.toidicakhia.patches.tv360

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY

class Tv360PatchesTest {

    private val allPatches: List<Patch> = listOf(
        tv360PairIpBypassPatch,
        tv360RemoveAdsPatch,
        tv360BypassForcedUpdatesPatch,
        tv360DisablePlayStoreAutoUpdatesPatch,
        tv360DisableAnalyticsPatch,
        tv360SpoofFirebaseCertPatch,
        tv360FacebookLoginPatch,
        tv360MicroGSupportPatch,
        tv360RemoveAdIdPermissionsPatch,
        tv360RemoveUnnecessaryPermissionsPatch,
        tv360TrustUserCertificatesPatch,
        tv360KeepScreenAwakePatch,
    )

    @Test
    fun `all TV360 patches target TV360_COMPATIBILITY with unique names`() {
        assertEquals(12, allPatches.size)
        val names = allPatches.map { assertNotNull(it.name, "Missing patch name") }
        assertEquals(12, names.toSet().size, "Patch names must be unique: $names")

        for (patch in allPatches) {
            val compatibility = assertNotNull(patch.compatibility, "Missing compatibility on ${patch.name}")
            assertTrue(TV360_COMPATIBILITY in compatibility,
                "Expected TV360_COMPATIBILITY on ${patch.name}")
            assertTrue(compatibility.all { it.packageName == "com.viettel.tv360" })
        }
    }

    @Test
    fun `default patch selection matches the published defaults`() {
        assertTrue(tv360PairIpBypassPatch.default == true)
        assertTrue(tv360RemoveAdsPatch.default == true)
        assertTrue(tv360DisableAnalyticsPatch.default == true)
        assertTrue(tv360SpoofFirebaseCertPatch.default == true)
        assertTrue(tv360RemoveAdIdPermissionsPatch.default == true)
        assertTrue(tv360KeepScreenAwakePatch.default == true)
        assertTrue(tv360FacebookLoginPatch.default == true)
        assertFalse(tv360MicroGSupportPatch.default == true)
        assertFalse(tv360BypassForcedUpdatesPatch.default == true)
        assertFalse(tv360DisablePlayStoreAutoUpdatesPatch.default == true)
        assertFalse(tv360RemoveUnnecessaryPermissionsPatch.default == true)
        assertFalse(tv360TrustUserCertificatesPatch.default == true)
    }

    @Test
    fun `TV360 patches declare the PairIP bypass and shared manifest dependencies`() {
        for (patch in allPatches) {
            if (patch === tv360PairIpBypassPatch) continue
            assertTrue(tv360PairIpBypassPatch in patch.dependencies,
                "Expected ${patch.name} to depend on tv360PairIpBypassPatch")
        }
        assertTrue(tv360AnalyticsManifestPatch in tv360DisableAnalyticsPatch.dependencies)
    }

    @Test
    fun `analytics patch stubs the direct CleverTap getInstance entry point`() {
        @Suppress("UNCHECKED_CAST")
        fun <T> Fingerprint.internalGetter(name: String): T =
            javaClass.getMethod(name).invoke(this) as T

        assertEquals("Lyl0;",
            CleverTapDirectGetInstanceFingerprint.internalGetter<String?>("getDefiningClass\$morphe_patcher"))
        assertEquals("f",
            CleverTapDirectGetInstanceFingerprint.internalGetter<String?>("getName\$morphe_patcher"))
        assertEquals(listOf("Landroid/content/Context;"),
            CleverTapDirectGetInstanceFingerprint.internalGetter<List<String>?>("getParameters\$morphe_patcher"))
        assertEquals("Lyl0;",
            CleverTapDirectGetInstanceFingerprint.internalGetter<String?>("getReturnType\$morphe_patcher"))
    }

    @Test
    fun `Spoof Firebase signing certificate exposes the original SHA-1 option`() {
        @Suppress("UNCHECKED_CAST")
        val certOpt = tv360SpoofFirebaseCertPatch.options["originalCertSha1"] as Option<String>
        assertEquals(TV360_ORIGINAL_CERT_SHA1.uppercase(), certOpt.default)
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
