package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class VtvgoAnalyticsPatchTest {

    @Test
    fun `patch metadata targets VTVGo and is enabled by default`() {
        assertEquals("Disable analytics / telemetry", vtvgoDisableAnalyticsPatch.name)
        assertTrue(vtvgoDisableAnalyticsPatch.default == true)
        assertNotNull(vtvgoDisableAnalyticsPatch.description)
        val compatibility = vtvgoDisableAnalyticsPatch.compatibility
        assertNotNull(compatibility)
        assertTrue(compatibility.any { it.packageName == "vn.vtv.vtvgo" })
        assertTrue(vtvgoAnalyticsManifestPatch in vtvgoDisableAnalyticsPatch.dependencies)
        assertTrue(vtvgoSentryDsnHexPatch in vtvgoDisableAnalyticsPatch.dependencies)
    }

    @Test
    fun `CCT upload fingerprint targets the obfuscated DataTransport uploader`() {
        @Suppress("UNCHECKED_CAST")
        fun <T> Fingerprint.internalGetter(name: String): T =
            javaClass.getMethod(name).invoke(this) as T

        assertEquals("Lvs0;",
            VtvgoCctUploadFingerprint.internalGetter<String?>("getDefiningClass\$morphe_patcher"))
        assertEquals("b",
            VtvgoCctUploadFingerprint.internalGetter<String?>("getName\$morphe_patcher"))
        assertEquals(listOf("Lnl;"),
            VtvgoCctUploadFingerprint.internalGetter<List<String>?>("getParameters\$morphe_patcher"))
        assertEquals("Lmb0;",
            VtvgoCctUploadFingerprint.internalGetter<String?>("getReturnType\$morphe_patcher"))
    }
}
