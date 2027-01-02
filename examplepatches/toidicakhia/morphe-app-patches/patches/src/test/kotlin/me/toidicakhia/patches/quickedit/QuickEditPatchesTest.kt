package me.toidicakhia.patches.quickedit

import app.morphe.patcher.patch.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.QUICKEDIT_COMPATIBILITY

class QuickEditPatchesTest {

    private val defaultOnPatches: List<Patch> = listOf(
        quickEditDisableAnalyticsPatch,
        quickEditDisableRatePromptPatch,
        quickEditRemoveAdsPatch,
        quickEditUnlockProPatch,
    )

    private val allPatches: List<Patch> = defaultOnPatches + quickEditTrustUserCertificatesPatch

    @Test
    fun `compatibility targets QuickEdit 1_12_14`() {
        val compat = QUICKEDIT_COMPATIBILITY
        assertEquals("QuickEdit Text Editor", compat.name)
        assertEquals("com.rhmsoft.edit", compat.packageName)
        assertEquals(ApkFileType.XAPK, compat.apkFileType)
        assertEquals(listOf("1.12.14"), compat.targets.map { it.version })
    }

    @Test
    fun `quickedit patches target the app with expected defaults`() {
        val names = allPatches.mapNotNull { it.name }
        assertEquals(
            listOf(
                "Disable analytics / telemetry",
                "Disable rate prompt",
                "Remove ads",
                "Unlock Pro",
                "Trust user certificates",
            ),
            names,
        )
        allPatches.forEach { patch ->
            assertNotNull(patch.description)
            val compat = patch.compatibility
            assertNotNull(compat)
            assertTrue(
                compat.any { it.packageName == "com.rhmsoft.edit" },
                "Expected ${patch.name} to target QuickEdit",
            )
        }
        defaultOnPatches.forEach { patch ->
            assertTrue(patch.default, "Expected ${patch.name} to be on by default")
        }
        assertFalse(quickEditTrustUserCertificatesPatch.default)
    }

    @Test
    fun `metadata patches describe the removed components`() {
        val analytics = quickEditDisableAnalyticsPatch.description.orEmpty()
        assertTrue(analytics.contains("Firebase"))
        assertTrue(analytics.contains("Crashlytics"))
        assertTrue(analytics.contains("Sessions"))

        val ads = quickEditRemoveAdsPatch.description.orEmpty()
        assertTrue(ads.contains("Google Mobile Ads"))
        assertTrue(ads.contains("Audience Network"))
        assertFalse(quickEditUnlockProPatch.description.orEmpty().isBlank())
        assertFalse(quickEditDisableRatePromptPatch.description.orEmpty().isBlank())
    }
}
