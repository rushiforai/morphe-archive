package app.template.patches.pdb

import app.morphe.patcher.patch.ApkFileType
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdbTargetsTest {
    @Test
    fun `compatibility pins only the analyzed Pdb 2_145_0 APKS target`() {
        assertEquals("Pdb", PDB_COMPATIBILITY.name)
        assertEquals("pdb.app", PDB_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, PDB_COMPATIBILITY.apkFileType)
        assertEquals(
            setOf("1343aefb759cd892c9c84523d34544cae6881e6c01d2f7b162837b43c73723df"),
            PDB_COMPATIBILITY.signatures,
        )
        val targets = PDB_COMPATIBILITY.targets
        assertEquals(1, targets.size)
        val target = targets.single()
        assertEquals("2.145.0", target.version)
        assertTrue(target.versionCodes.orEmpty().containsValue(2800))
        assertEquals(29, target.minSdk)
        assertFalse(targets.any { it.version == "2.144.0" || it.version == "2.143.0" || it.version == "2.135.1" })
    }

    @Test
    fun `stable anchor tokens match the 2_145_0 audit`() {
        assertEquals("mockIsProUser", PdbAnchors.MOCK_PRO_PREF)
        assertEquals("ProStatus(isPro=", PdbAnchors.PRO_STATUS_TO_STRING)
        assertEquals("getBinding()Lpdb/app/user/databinding/FragmentAppSettingBinding;", PdbAnchors.SETTINGS_BINDING)
        assertEquals("visitPopupDate", PdbAnchors.VISITOR_POPUP_DATE)
        assertEquals("visitPopupCount", PdbAnchors.VISITOR_POPUP_COUNT)
        assertEquals("irlTotalLiked", PdbAnchors.SOUL_LIKE_COUNTER)
        assertEquals("vote", PdbAnchors.SOUL_LIKE_VOTE)
        assertEquals("mmkv_1_3_14_", PdbAnchors.MMKV_COPY_PREFIX)
        assertEquals("https://metrics.personality-database.com/metrics/ab", PdbAnchors.METRICS_AB_URL)
        assertEquals(
            "https://metrics.personality-database.com/metrics/user_events/batch/v2",
            PdbAnchors.METRICS_EVENTS_URL,
        )
        assertEquals("LocalSecurityManager", PdbAnchors.LOCAL_SECURITY_MANAGER)
        assertEquals("morphe_settings_entry", PdbAnchors.SETTINGS_ENTRY_ID)
        assertEquals("Morphe settings", PdbAnchors.SETTINGS_ENTRY_LABEL)
        assertEquals("Lpdb/app/App;", PdbAnchors.APP_CLASS)
        assertEquals("app.template.extension.pdb.PdbSettingsActivity", PdbAnchors.SETTINGS_ACTIVITY)
    }
}
