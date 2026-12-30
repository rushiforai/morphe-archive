import app.juankyyy.patches.waterminder.COMPATIBILITY_WATERMINDER
import app.juankyyy.patches.waterminder.removeLicenseCheckPatch
import app.juankyyy.patches.waterminder.unlockPremiumPatch
import app.juankyyy.patches.waterminder.updateCheckOffByDefaultPatch
import app.morphe.patcher.patch.ApkFileType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WaterminderMetadataTest {

    @Test
    fun `WaterMinder compatibility declares XAPK target`() {
        assertEquals("com.funnmedia.waterminder", COMPATIBILITY_WATERMINDER.packageName)
        assertEquals("WaterMinder", COMPATIBILITY_WATERMINDER.name)
        assertEquals(ApkFileType.XAPK, COMPATIBILITY_WATERMINDER.apkFileType)
        for (patch in listOf(unlockPremiumPatch, updateCheckOffByDefaultPatch)) {
            val targets = patch.compatibility.orEmpty().single().targets
            assertEquals(setOf("5.10.10", "5.12"), targets.map { it.version }.toSet(), patch.name)
        }
        val licenseTargets = removeLicenseCheckPatch.compatibility.orEmpty().single().targets
        assertEquals(listOf("5.10.10"), licenseTargets.map { it.version })
    }
}
